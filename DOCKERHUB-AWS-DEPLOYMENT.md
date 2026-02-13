# Docker Hub and AWS EC2 Deployment Guide

This guide walks you through pushing Docker images to Docker Hub and deploying to AWS EC2 with auto-deployment.

## Architecture Overview

```
Local Development → Docker Hub → AWS EC2
     (Build)        (Registry)   (Production)

GitHub → Jenkins → Build Images → Push to Docker Hub → Deploy to EC2
         (CI/CD)                  (Automated)           (Automated)
```

## Part 1: Docker Hub Setup

### Step 1: Create Docker Hub Account

1. Go to https://hub.docker.com/signup
2. Create a free account
3. Verify your email
4. Login at https://hub.docker.com

**Free tier includes:**
- 1 private repository
- Unlimited public repositories
- Unlimited image pulls

### Step 2: Create Repositories (Optional)

Docker Hub can auto-create repositories, but you can pre-create them:

1. Click **Repositories** → **Create Repository**
2. Create 5 repositories:
   - `practice-eureka-server`
   - `practice-api-gateway`
   - `practice-user-service`
   - `practice-bio-service`
   - `practice-angular-app`
3. Set visibility: **Public** (free) or **Private** (1 free)

### Step 3: Login to Docker Hub Locally

Open PowerShell/Terminal:

```bash
docker login
```

Enter your Docker Hub username and password.

**Expected output:**
```
Login Succeeded
```

**Alternative (for automation):**
```bash
# Using password from stdin (more secure)
echo "YOUR_PASSWORD" | docker login -u YOUR_USERNAME --password-stdin
```

### Step 4: Tag and Push Images

Replace `YOUR_USERNAME` with your Docker Hub username:

```bash
# Set your username (makes commands easier)
$DOCKER_USERNAME = "your-dockerhub-username"

# Tag all images
docker tag database-eureka-server ${DOCKER_USERNAME}/practice-eureka-server:latest
docker tag database-api-gateway ${DOCKER_USERNAME}/practice-api-gateway:latest
docker tag database-user-service ${DOCKER_USERNAME}/practice-user-service:latest
docker tag database-bio-service ${DOCKER_USERNAME}/practice-bio-service:latest
docker tag database-angular-app ${DOCKER_USERNAME}/practice-angular-app:latest

# Push all images to Docker Hub
docker push ${DOCKER_USERNAME}/practice-eureka-server:latest
docker push ${DOCKER_USERNAME}/practice-api-gateway:latest
docker push ${DOCKER_USERNAME}/practice-user-service:latest
docker push ${DOCKER_USERNAME}/practice-bio-service:latest
docker push ${DOCKER_USERNAME}/practice-angular-app:latest
```

**This will take 5-10 minutes** depending on your internet upload speed.

### Step 5: Verify Images on Docker Hub

1. Go to https://hub.docker.com/repositories
2. You should see all 5 repositories with `latest` tag
3. Each repository shows size, last pushed date, and pull count

**Your images are now publicly accessible!**

Anyone can pull them:
```bash
docker pull your-username/practice-user-service:latest
```

## Part 2: AWS EC2 Setup

### Prerequisites

- AWS account (free tier eligible)
- AWS CLI installed (optional but helpful)
- SSH key pair

### Step 1: Launch EC2 Instance

#### Via AWS Console

1. Go to **EC2 Dashboard** → **Launch Instance**
2. **Name:** `microservices-practice`
3. **AMI:** Amazon Linux 2023 (free tier eligible)
4. **Instance type:** `t2.medium` (2 vCPU, 4GB RAM) - **t2.micro won't be enough for all services**
5. **Key pair:** Create new or select existing
6. **Network settings:**
   - Allow SSH (port 22)
   - Allow HTTP (port 80)
   - Allow Custom TCP (port 8080) - API Gateway
   - Allow Custom TCP (port 5601) - Kibana
   - Allow Custom TCP (port 8761) - Eureka
7. **Storage:** 20 GB gp3 (free tier: 30GB)
8. Click **Launch Instance**

#### Security Group Configuration

Add inbound rules:

| Type | Protocol | Port Range | Source | Description |
|------|----------|------------|--------|-------------|
| SSH | TCP | 22 | Your IP | SSH access |
| HTTP | TCP | 80 | 0.0.0.0/0 | Angular (via Nginx) |
| Custom TCP | TCP | 4200 | 0.0.0.0/0 | Angular (dev) |
| Custom TCP | TCP | 5601 | 0.0.0.0/0 | Kibana |
| Custom TCP | TCP | 8080 | 0.0.0.0/0 | API Gateway |
| Custom TCP | TCP | 8761 | 0.0.0.0/0 | Eureka Dashboard |
| Custom TCP | TCP | 9200 | 0.0.0.0/0 | Elasticsearch (optional) |

### Step 2: Connect to EC2 Instance

#### Using SSH (Windows PowerShell)

```bash
ssh -i "your-key.pem" ec2-user@your-ec2-public-ip
```

#### Using EC2 Instance Connect (Browser)

1. Select your instance
2. Click **Connect** → **EC2 Instance Connect**
3. Click **Connect**

### Step 3: Install Docker on EC2

```bash
# Update packages
sudo yum update -y

# Install Docker
sudo yum install docker -y

# Start Docker service
sudo systemctl start docker
sudo systemctl enable docker

# Add ec2-user to docker group (avoid sudo)
sudo usermod -aG docker ec2-user

# Log out and back in for group changes
exit
# SSH back in

# Verify Docker installation
docker --version
```

### Step 4: Install Docker Compose on EC2

```bash
# Download Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose

# Make it executable
sudo chmod +x /usr/local/bin/docker-compose

# Create symlink
sudo ln -s /usr/local/bin/docker-compose /usr/bin/docker-compose

# Verify installation
docker-compose --version
```

### Step 5: Create docker-compose.yml on EC2

Create a production docker-compose file:

```bash
# Create project directory
mkdir -p ~/microservices/database/logstash
cd ~/microservices
```

**Create docker-compose.yml:**

```bash
cat > database/docker-compose.yml << 'EOF'
version: "3.8"

services:
  # Database
  mongo:
    image: mongo:6.0
    container_name: practice-mongo
    restart: unless-stopped
    volumes:
      - mongo-data:/data/db
    environment:
      MONGO_INITDB_ROOT_USERNAME: root
      MONGO_INITDB_ROOT_PASSWORD: example
    networks:
      - practice-network

  # ELK Stack
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.11.0
    container_name: practice-elasticsearch
    restart: unless-stopped
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
      - "ES_JAVA_OPTS=-Xmx512m -Xms512m"
    volumes:
      - elasticsearch-data:/usr/share/elasticsearch/data
    networks:
      - practice-network

  logstash:
    image: docker.elastic.co/logstash/logstash:8.11.0
    container_name: practice-logstash
    restart: unless-stopped
    volumes:
      - ./logstash/logstash.conf:/usr/share/logstash/pipeline/logstash.conf:ro
      - logstash-data:/usr/share/logstash/data
    environment:
      LS_JAVA_OPTS: "-Xmx256m -Xms256m"
    depends_on:
      - elasticsearch
    networks:
      - practice-network

  kibana:
    image: docker.elastic.co/kibana/kibana:8.11.0
    container_name: practice-kibana
    restart: unless-stopped
    environment:
      - ELASTICSEARCH_HOSTS=http://elasticsearch:9200
    ports:
      - "5601:5601"
    depends_on:
      - elasticsearch
    networks:
      - practice-network

  # Service Discovery
  eureka-server:
    image: YOUR_USERNAME/practice-eureka-server:latest
    container_name: practice-eureka-server
    restart: unless-stopped
    ports:
      - "8761:8761"
    networks:
      - practice-network

  # Microservices
  user-service:
    image: YOUR_USERNAME/practice-user-service:latest
    container_name: practice-user-service
    restart: unless-stopped
    environment:
      SPRING_DATA_MONGODB_URI: "mongodb://root:example@mongo:27017/users?authSource=admin"
      EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: "http://eureka-server:8761/eureka/"
      LOGSTASH_HOST: "logstash"
      LOGSTASH_PORT: "5000"
    depends_on:
      - mongo
      - eureka-server
      - logstash
    networks:
      - practice-network

  bio-service:
    image: YOUR_USERNAME/practice-bio-service:latest
    container_name: practice-bio-service
    restart: unless-stopped
    environment:
      SPRING_DATA_MONGODB_URI: "mongodb://root:example@mongo:27017/bios?authSource=admin"
      EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: "http://eureka-server:8761/eureka/"
      LOGSTASH_HOST: "logstash"
      LOGSTASH_PORT: "5000"
    depends_on:
      - mongo
      - eureka-server
      - logstash
    networks:
      - practice-network

  # API Gateway
  api-gateway:
    image: YOUR_USERNAME/practice-api-gateway:latest
    container_name: practice-api-gateway
    restart: unless-stopped
    ports:
      - "8080:8080"
    environment:
      EUREKA_CLIENT_SERVICEURL_DEFAULTZONE: "http://eureka-server:8761/eureka/"
      LOGSTASH_HOST: "logstash"
      LOGSTASH_PORT: "5000"
    depends_on:
      - eureka-server
      - user-service
      - bio-service
      - logstash
    networks:
      - practice-network

  # Frontend
  angular-app:
    image: YOUR_USERNAME/practice-angular-app:latest
    container_name: practice-angular-app
    restart: unless-stopped
    ports:
      - "4200:80"
    depends_on:
      - api-gateway
    networks:
      - practice-network

volumes:
  mongo-data:
    name: practice-mongo-data
  elasticsearch-data:
    name: practice-elasticsearch-data
  logstash-data:
    name: practice-logstash-data

networks:
  practice-network:
    name: practice-network
    driver: bridge
EOF
```

**Replace `YOUR_USERNAME` with your Docker Hub username:**

```bash
sed -i 's/YOUR_USERNAME/your-dockerhub-username/g' database/docker-compose.yml
```

**Create logstash.conf:**

```bash
cat > database/logstash/logstash.conf << 'EOF'
input {
  tcp {
    port => 5000
    codec => json_lines
  }
}

filter {
  if ![timestamp] {
    mutate {
      add_field => { "timestamp" => "%{@timestamp}" }
    }
  }

  if [level] {
    mutate {
      uppercase => [ "level" ]
    }
  }

  if [service_name] {
    mutate {
      add_tag => [ "%{service_name}" ]
    }
  }

  if ![environment] {
    mutate {
      add_field => { "environment" => "production" }
    }
  }
}

output {
  elasticsearch {
    hosts => ["elasticsearch:9200"]
    index => "microservices-logs-%{service_name}-%{+YYYY.MM.dd}"
    document_type => "_doc"
  }

  file {
    path => "/usr/share/logstash/data/logs-%{service_name}-%{+YYYY-MM-dd}.log"
    codec => json_lines
  }
}
EOF
```

### Step 6: Start Services on EC2

```bash
cd ~/microservices/database

# Pull all images from Docker Hub
docker-compose pull

# Start all services
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f
```

### Step 7: Access Your Application

Get your EC2 public IP from AWS Console, then access:

- **Angular Frontend:** http://YOUR_EC2_IP:4200
- **API Gateway:** http://YOUR_EC2_IP:8080
- **Eureka Dashboard:** http://YOUR_EC2_IP:8761
- **Kibana:** http://YOUR_EC2_IP:5601

## Part 3: Auto-Deployment with Jenkins

### Option A: Jenkins Triggers EC2 Deployment

Update your Jenkinsfile to deploy to EC2 after pushing to Docker Hub:

```groovy
stage('Deploy to EC2') {
    when {
        branch 'main'
    }
    steps {
        echo 'Deploying to EC2...'
        sshagent(['ec2-ssh-credentials']) {
            sh '''
                ssh -o StrictHostKeyChecking=no ec2-user@YOUR_EC2_IP << 'ENDSSH'
                cd ~/microservices/database
                docker-compose pull
                docker-compose up -d
                docker-compose ps
ENDSSH
            '''
        }
    }
}
```

**Setup in Jenkins:**
1. Install **SSH Agent Plugin**
2. Add EC2 SSH key to Jenkins credentials (ID: `ec2-ssh-credentials`)
3. Update Jenkinsfile with your EC2 IP

### Option B: GitHub Actions (Alternative to Jenkins)

Create `.github/workflows/deploy.yml`:

```yaml
name: Deploy to EC2

on:
  push:
    branches: [ main ]

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - name: Deploy to EC2
        uses: appleboy/ssh-action@master
        with:
          host: ${{ secrets.EC2_HOST }}
          username: ec2-user
          key: ${{ secrets.EC2_SSH_KEY }}
          script: |
            cd ~/microservices/database
            docker-compose pull
            docker-compose up -d
```

### Option C: AWS CodeDeploy (Most Advanced)

For production-grade deployment with rollback capabilities.

## Part 4: Production Optimizations

### 1. Use Environment Variables

Store secrets in AWS Parameter Store or Secrets Manager instead of hardcoding.

### 2. Set Up HTTPS

Use AWS Certificate Manager + Application Load Balancer for SSL.

### 3. Use AWS ECR Instead of Docker Hub

**Pros:**
- Better AWS integration
- Faster pulls from EC2
- More secure (private by default)

**Setup:**
```bash
# Create ECR repositories
aws ecr create-repository --repository-name practice-user-service

# Login to ECR
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com

# Tag and push
docker tag database-user-service:latest YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com/practice-user-service:latest
docker push YOUR_ACCOUNT_ID.dkr.ecr.us-east-1.amazonaws.com/practice-user-service:latest
```

### 4. Use AWS ECS Instead of EC2

**Pros:**
- Fully managed container orchestration
- Auto-scaling
- Better monitoring
- No server management

### 5. Monitoring

Set up CloudWatch for logs and metrics:
- EC2 instance metrics
- Container logs
- Application logs

## Troubleshooting

### Images Won't Pull from Docker Hub

```bash
# Check Docker Hub login
docker login

# Manually pull to test
docker pull your-username/practice-user-service:latest
```

### Services Won't Start on EC2

```bash
# Check logs
docker-compose logs service-name

# Check resources
free -h
df -h

# Restart service
docker-compose restart service-name
```

### Can't Access Application from Browser

1. Check security group allows port 4200, 8080, 8761, 5601
2. Check services are running: `docker-compose ps`
3. Check EC2 public IP hasn't changed

### Out of Memory on EC2

```bash
# Check memory usage
docker stats

# Reduce Elasticsearch heap
# Edit docker-compose.yml:
ES_JAVA_OPTS: "-Xmx256m -Xms256m"

# Restart
docker-compose restart elasticsearch
```

## Cost Estimation

**AWS Free Tier (12 months):**
- t2.micro: Free (but not enough resources)
- t2.medium: ~$30/month (recommended)
- Storage (20GB): Free
- Data transfer: 15GB free/month

**Docker Hub Free Tier:**
- Unlimited public repositories: Free
- Unlimited pulls: Free

**Total estimated cost: $30/month for EC2**

## Next Steps

1. ✅ Push images to Docker Hub
2. ✅ Launch EC2 instance
3. ✅ Deploy application
4. Set up domain name (Route 53)
5. Configure HTTPS (Certificate Manager + ALB)
6. Set up monitoring (CloudWatch)
7. Implement auto-deployment from Jenkins
8. Consider migrating to ECS for production

## Resources

- [Docker Hub Documentation](https://docs.docker.com/docker-hub/)
- [AWS EC2 User Guide](https://docs.aws.amazon.com/ec2/)
- [AWS ECS Documentation](https://docs.aws.amazon.com/ecs/)
- [Docker Compose on EC2](https://docs.docker.com/cloud/ecs-integration/)
