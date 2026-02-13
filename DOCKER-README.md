# Docker Deployment Guide

This guide explains how to build and run the entire microservices application using Docker and Docker Compose.

## Architecture Overview

The application consists of the following services:

```
┌─────────────────┐
│  Angular App    │ :4200 (mapped to :80 in container)
│  (Nginx)        │
└────────┬────────┘
         │
         ↓
┌─────────────────┐
│  API Gateway    │ :8080
└────────┬────────┘
         │
         ↓
┌─────────────────┐
│ Eureka Server   │ :8761
│ (Discovery)     │
└────────┬────────┘
         │
    ┌────┴────┐
    ↓         ↓
┌─────────┐ ┌─────────┐
│  User   │ │   Bio   │
│ Service │ │ Service │
│  :8081  │ │  :8082  │
└────┬────┘ └────┬────┘
     │           │
     └─────┬─────┘
           ↓
    ┌──────────────┐
    │   MongoDB    │ :27017
    └──────────────┘

    ┌──────────────────────────────┐
    │       ELK Stack              │
    │  ┌──────────────────────┐    │
    │  │  Elasticsearch       │    │
    │  │  :9200, :9300        │    │
    │  └──────────────────────┘    │
    │  ┌──────────────────────┐    │
    │  │  Logstash            │    │
    │  │  :5000, :9600        │    │
    │  └──────────────────────┘    │
    │  ┌──────────────────────┐    │
    │  │  Kibana              │    │
    │  │  :5601               │    │
    │  └──────────────────────┘    │
    └──────────────────────────────┘

    ┌──────────────┐
    │Mongo Express │ :8091
    └──────────────┘
```

## Prerequisites

- Docker (version 20.10+)
- Docker Compose (version 2.0+)
- At least 6GB of available RAM (ELK stack requires additional memory)
- Ports 4200, 5000, 5601, 8080, 8081, 8082, 8091, 8761, 9200, 9300, 9600, 27017 available

## Quick Start

### 1. Build and Start All Services

From the project root directory:

```bash
cd database
docker compose up --build
```

This will:
1. Build Docker images for all 5 Spring Boot/Angular services
2. Pull MongoDB, Mongo Express, and Logstash images
3. Create a custom bridge network (`practice-network`)
4. Start all services with proper dependencies and health checks

**Expected startup time:** 5-10 minutes (first build)

### 2. Monitor Startup Progress

Watch the logs to see services starting up:

```bash
docker compose logs -f
```

Services start in this order:
1. MongoDB (10-15 seconds)
2. Logstash (30-45 seconds)
3. Eureka Server (60-90 seconds)
4. User Service & Bio Service (60-90 seconds each)
5. API Gateway (60-90 seconds)
6. Angular App (10-20 seconds)

### 3. Verify All Services Are Running

```bash
docker compose ps
```

All services should show `STATUS: Up (healthy)`.

### 4. Access the Application

- **Angular Frontend:** http://localhost:4200
- **API Gateway:** http://localhost:8080
- **Eureka Dashboard:** http://localhost:8761
- **Kibana (Log Visualization):** http://localhost:5601
- **Elasticsearch:** http://localhost:9200
- **Mongo Express:** http://localhost:8091
- **Logstash Monitoring:** http://localhost:9600

## Service Details

### Eureka Server (Service Discovery)
- **Port:** 8761
- **Health Check:** `/actuator/health`
- **Purpose:** Service registry for microservices discovery

### API Gateway
- **Port:** 8080
- **Health Check:** `/actuator/health`
- **Routes:**
  - `/api/users/**` → User Service
  - `/api/auth/**` → User Service
  - `/api/bios/**` → Bio Service
- **CORS:** Allows requests from `http://localhost:4200`

### User Service
- **Port:** 8081
- **Health Check:** `/actuator/health`
- **Database:** MongoDB (`users` database)
- **Endpoints:**
  - `POST /api/users` - Register user
  - `POST /api/auth/login` - Login
  - `GET /api/users/{id}` - Get user details

### Bio Service
- **Port:** 8082
- **Health Check:** `/actuator/health`
- **Database:** MongoDB (`bios` database)
- **Endpoints:**
  - `POST /api/bios` - Create/update bio
  - `GET /api/bios/user/{userId}` - Get bio by user ID

### Angular App
- **Port:** 4200 (mapped from container port 80)
- **Health Check:** Root path `/`
- **Built with:** Nginx serving static files
- **Features:** Login, Registration, Bio Management

### MongoDB
- **Port:** 27017
- **Credentials:** root / example
- **Databases:** users, bios

### Mongo Express
- **Port:** 8091
- **Purpose:** Web-based MongoDB admin interface

### Elasticsearch
- **Ports:** 9200 (HTTP), 9300 (Transport)
- **Purpose:** Search and analytics engine for storing and indexing logs
- **Index Pattern:** `microservices-logs-{service}-{date}`
- **Data Location:** `/usr/share/elasticsearch/data/` (persisted volume)

### Logstash
- **Ports:** 5000 (TCP input), 9600 (monitoring API)
- **Purpose:** Collects logs from Spring Boot services and forwards to Elasticsearch
- **Logs Location:** `/usr/share/logstash/data/` (inside container)

### Kibana
- **Port:** 5601
- **Purpose:** Web UI for searching, visualizing, and analyzing logs in Elasticsearch
- **Access:** http://localhost:5601
- **Documentation:** See [ELK-README.md](ELK-README.md) for usage guide

## Docker Commands

### Start Services (Detached Mode)
```bash
docker compose up -d
```

### Stop All Services
```bash
docker compose down
```

### Stop and Remove All Data (Volumes)
```bash
docker compose down -v
```

### Rebuild a Specific Service
```bash
docker compose build <service-name>
docker compose up -d <service-name>
```

Example:
```bash
docker compose build user-service
docker compose up -d user-service
```

### View Logs for a Specific Service
```bash
docker compose logs -f <service-name>
```

Example:
```bash
docker compose logs -f api-gateway
```

### Restart a Service
```bash
docker compose restart <service-name>
```

### Check Service Health
```bash
docker compose ps
```

### Execute Command in Running Container
```bash
docker compose exec <service-name> <command>
```

Example:
```bash
docker compose exec mongo mongosh
```

## Troubleshooting

### Services Not Starting

**Check logs:**
```bash
docker compose logs <service-name>
```

**Common issues:**
- Port conflicts: Ensure ports 4200, 8080-8082, 8091, 8761, 27017, 5000, 9600 are available
- Insufficient memory: Ensure Docker has at least 4GB RAM allocated
- Build failures: Check Dockerfile syntax and dependencies

### Health Check Failing

**Check actuator endpoint directly:**
```bash
curl http://localhost:<port>/actuator/health
```

**Increase start period in docker-compose.yml if services need more time to initialize**

### Service Can't Connect to Eureka

**Verify Eureka is healthy:**
```bash
docker compose logs eureka-server
curl http://localhost:8761
```

**Check network connectivity:**
```bash
docker compose exec <service-name> wget -O- http://eureka-server:8761/eureka/apps
```

### MongoDB Connection Issues

**Check MongoDB is running:**
```bash
docker compose logs mongo
```

**Verify connection string:**
```bash
docker compose exec user-service env | grep MONGO
```

### Angular App Shows Blank Page

**Check API Gateway is accessible:**
```bash
curl http://localhost:8080/actuator/health
```

**Check browser console for CORS errors**

**Verify environment.ts uses correct API URL:**
```typescript
apiUrl: 'http://localhost:8080'
```

### Logstash Not Receiving Logs

**Check Logstash health:**
```bash
curl http://localhost:9600
docker compose logs logstash
```

**Verify logback-spring.xml configuration in Spring Boot services**

## Performance Optimization

### Resource Limits

Add resource limits to docker-compose.yml:

```yaml
services:
  user-service:
    deploy:
      resources:
        limits:
          cpus: '1.0'
          memory: 512M
        reservations:
          cpus: '0.5'
          memory: 256M
```

### Build Cache

To speed up rebuilds, Docker caches layers. The Dockerfiles are optimized with:
1. Dependency download as separate layer (cached if pom.xml/package.json unchanged)
2. Source code copy and build as final layer

### Prune Unused Resources

```bash
# Remove unused images
docker image prune -a

# Remove unused volumes
docker volume prune

# Remove everything unused
docker system prune -a --volumes
```

## Production Considerations

### Security

1. **Change default MongoDB credentials:**
   ```yaml
   environment:
     MONGO_INITDB_ROOT_USERNAME: <secure-username>
     MONGO_INITDB_ROOT_PASSWORD: <secure-password>
   ```

2. **Use secrets instead of environment variables:**
   ```yaml
   secrets:
     mongo_password:
       file: ./secrets/mongo_password.txt
   ```

3. **Enable HTTPS:**
   - Configure SSL certificates in Nginx (Angular)
   - Enable HTTPS in Spring Boot services
   - Update CORS configuration

### Scaling

Scale specific services:
```bash
docker compose up -d --scale user-service=3 --scale bio-service=2
```

**Note:** Ensure load balancing is configured (e.g., add Nginx reverse proxy)

### Monitoring

Add Prometheus and Grafana:
```yaml
  prometheus:
    image: prom/prometheus:latest
    volumes:
      - ./prometheus.yml:/etc/prometheus/prometheus.yml
    ports:
      - "9090:9090"

  grafana:
    image: grafana/grafana:latest
    ports:
      - "3000:3000"
```

### Logging

Complete ELK stack by adding Elasticsearch and Kibana:
```yaml
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.11.0
    environment:
      - discovery.type=single-node
    ports:
      - "9200:9200"

  kibana:
    image: docker.elastic.co/kibana/kibana:8.11.0
    ports:
      - "5601:5601"
    depends_on:
      - elasticsearch
```

## Testing the Dockerized Application

### 1. Import Postman Collection

Import these files into Postman:
- `Microservices-API.postman_collection.json`
- `Microservices-Local.postman_environment.json`

### 2. Run Full Test Flow

1. **Register User:** POST http://localhost:8080/api/users
2. **Login:** POST http://localhost:8080/api/auth/login
3. **Get User:** GET http://localhost:8080/api/users/{userId}
4. **Create Bio:** POST http://localhost:8080/api/bios
5. **Get Bio:** GET http://localhost:8080/api/bios/user/{userId}

### 3. Load Testing with JMeter

```bash
jmeter -n -t Microservices-LoadTest.jmx -l results.jtl -e -o report/
```

## Cleanup

### Stop and Remove Everything

```bash
docker compose down -v
docker system prune -a --volumes -f
```

This removes:
- All containers
- All networks
- All volumes (MongoDB data, Logstash data)
- All unused images

## Next Steps

- [ ] Push images to Docker Hub or private registry
- [ ] Set up CI/CD pipeline (Jenkins, GitHub Actions)
- [ ] Deploy to AWS ECS, Kubernetes, or EC2
- [ ] Configure SSL/TLS certificates
- [ ] Set up centralized monitoring (Prometheus + Grafana)
- [ ] Complete ELK stack (add Elasticsearch + Kibana)
- [ ] Implement distributed tracing (Zipkin or Jaeger)

## Support

For issues or questions:
- Check service logs: `docker compose logs <service-name>`
- Verify health: `docker compose ps`
- Review [POSTMAN-README.md](POSTMAN-README.md) for API testing
- Consult project documentation in respective service directories
