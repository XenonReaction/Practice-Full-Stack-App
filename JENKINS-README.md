# Jenkins CI/CD Pipeline Guide

This guide explains how to set up and use the Jenkins CI/CD pipeline for the microservices application.

## Pipeline Overview

The Jenkins pipeline automates:
1. **Code Checkout** - Clones the repository
2. **Backend Testing** - Runs JUnit5 + Mockito tests for User Service and Bio Service
3. **Frontend Testing** - Runs Karma + Jasmine tests for Angular app
4. **Docker Build** - Builds Docker images for all 5 services
5. **Docker Push** - Pushes images to Docker Hub (main branch only)
6. **Deployment** - Deploys to development environment (develop branch only)

## Prerequisites

- Jenkins 2.400+ installed
- Docker installed on Jenkins agent
- Maven 3.9+ installed
- Node.js 20+ and npm installed
- Git installed
- Docker Hub account

## Jenkins Setup

### 1. Install Jenkins

#### Option A: Docker (Recommended for Testing)

```bash
docker run -d -p 8080:8080 -p 50000:50000 \
  -v jenkins_home:/var/jenkins_home \
  -v /var/run/docker.sock:/var/run/docker.sock \
  --name jenkins \
  jenkins/jenkins:lts
```

Get the initial admin password:
```bash
docker exec jenkins cat /var/jenkins_home/secrets/initialAdminPassword
```

#### Option B: Native Installation (Windows)

1. Download Jenkins from https://www.jenkins.io/download/
2. Run the installer
3. Open http://localhost:8080
4. Follow setup wizard

### 2. Install Required Plugins

Navigate to **Manage Jenkins > Plugins > Available** and install:

- **Pipeline** (should be installed by default)
- **Git** (should be installed by default)
- **Docker Pipeline**
- **Email Extension Plugin** (for notifications)
- **JUnit Plugin** (for test reports)
- **Maven Integration Plugin**

### 3. Configure Global Tools

Navigate to **Manage Jenkins > Tools**:

#### Maven
- Name: `Maven 3.9`
- Install automatically: ✅
- Version: `3.9.9`

#### JDK
- Name: `JDK 21`
- Install automatically: ✅
- Version: `Eclipse Temurin 21`

#### Node.js
- Name: `NodeJS 20`
- Install automatically: ✅
- Version: `20.x`

### 4. Configure Docker Hub Credentials

Navigate to **Manage Jenkins > Credentials > System > Global credentials**:

1. Click **Add Credentials**
2. Kind: **Username with password**
3. Username: Your Docker Hub username
4. Password: Your Docker Hub password (or access token)
5. ID: `docker-hub-credentials`
6. Description: `Docker Hub Credentials`
7. Click **Create**

### 5. Update Jenkinsfile with Your Docker Hub Username

Edit the `Jenkinsfile` and replace `your-dockerhub-username` with your actual Docker Hub username:

```groovy
environment {
    DOCKER_HUB_USERNAME = 'YOUR_DOCKERHUB_USERNAME'  // Change this
}
```

## Creating the Jenkins Pipeline Job

### 1. Create Pipeline Job

1. Click **New Item**
2. Enter name: `Microservices-Pipeline`
3. Select **Pipeline**
4. Click **OK**

### 2. Configure Pipeline

#### General Section
- Description: `CI/CD pipeline for microservices application`
- ✅ GitHub project (optional): `https://github.com/your-repo`

#### Build Triggers (Optional)
- ✅ **GitHub hook trigger for GITScm polling** (if using GitHub webhooks)
- ✅ **Poll SCM**: `H/5 * * * *` (poll every 5 minutes)

#### Pipeline Section
- Definition: **Pipeline script from SCM**
- SCM: **Git**
- Repository URL: Your repository URL
  - If local: `file:///E:/Documents/Ben/Work/Revature/Projects/Project 2 - MicroServices/PracticeProject`
  - If GitHub: `https://github.com/your-username/your-repo.git`
- Branch Specifier: `*/master` or `*/main`
- Script Path: `Jenkinsfile`

### 3. Save and Build

Click **Save**, then click **Build Now**

## Pipeline Stages Explained

### Stage 1: Checkout
```groovy
stage('Checkout') {
    steps {
        checkout scm
    }
}
```
Clones the repository and checks out the specified branch.

### Stage 2: Backend Tests (Parallel)
```groovy
stage('Backend Tests') {
    parallel {
        stage('Test User Service') { ... }
        stage('Test Bio Service') { ... }
    }
}
```
Runs JUnit tests for both microservices in parallel. Test results are published to Jenkins.

### Stage 3: Frontend Tests
```groovy
stage('Frontend Tests') {
    steps {
        sh 'npm ci'
        sh 'npm run test:ci'
    }
}
```
Installs dependencies and runs Karma tests in headless Firefox.

### Stage 4: Build Docker Images (Parallel)
```groovy
stage('Build Docker Images') {
    parallel {
        stage('Build Eureka Server') { ... }
        stage('Build API Gateway') { ... }
        stage('Build User Service') { ... }
        stage('Build Bio Service') { ... }
        stage('Build Angular App') { ... }
    }
}
```
Builds all 5 Docker images in parallel with two tags:
- `latest` - Latest stable version
- `${BUILD_NUMBER}` - Specific build version

### Stage 5: Push to Docker Hub
```groovy
stage('Push to Docker Hub') {
    when { branch 'main' }
    steps {
        sh 'docker login ...'
        sh 'docker push ...'
    }
}
```
**Only runs on main branch.** Pushes all images to Docker Hub.

### Stage 6: Deploy to Development
```groovy
stage('Deploy to Development') {
    when { branch 'develop' }
    steps {
        sh 'docker compose down'
        sh 'docker compose up -d'
    }
}
```
**Only runs on develop branch.** Deploys to local development environment.

## Branch Strategy

The pipeline behaves differently based on the branch:

| Branch | Tests | Build | Push to Registry | Deploy |
|--------|-------|-------|------------------|--------|
| `feature/*` | ✅ | ✅ | ❌ | ❌ |
| `develop` | ✅ | ✅ | ❌ | ✅ Dev |
| `main` | ✅ | ✅ | ✅ Hub | ❌ |

## Viewing Build Results

### Console Output
1. Click on the build number (e.g., `#1`)
2. Click **Console Output**
3. View full build logs

### Test Results
1. Click on the build number
2. Click **Test Result**
3. View JUnit test reports with pass/fail status

### Build Status
- **Blue** = Success
- **Red** = Failure
- **Yellow** = Unstable (tests failed but build succeeded)
- **Gray** = Aborted

## Email Notifications

The pipeline sends email notifications on:
- ✅ **Success** - Build completed successfully
- ❌ **Failure** - Build or tests failed

Configure in **Manage Jenkins > System > Extended E-mail Notification**:
- SMTP server: `smtp.gmail.com`
- Port: `587`
- Use TLS: ✅
- Credentials: Add Gmail app password

## Troubleshooting

### Build Fails at Test Stage

**Symptom:** `mvn test` or `npm test` fails

**Solution:**
1. Run tests locally first: `mvn test` or `npm test`
2. Fix failing tests
3. Commit and push
4. Rebuild

### Docker Build Fails

**Symptom:** `docker build` fails with permission error

**Solution (Linux/Mac):**
```bash
sudo usermod -aG docker jenkins
sudo systemctl restart jenkins
```

**Solution (Windows):**
- Ensure Docker Desktop is running
- Jenkins user has access to Docker

### Docker Push Fails

**Symptom:** `denied: requested access to the resource is denied`

**Solutions:**
1. Verify Docker Hub credentials in Jenkins
2. Check username in Jenkinsfile matches Docker Hub
3. Ensure repository exists on Docker Hub (or allow auto-create)

### Tests Pass Locally But Fail in Jenkins

**Symptom:** Tests work on your machine but fail in Jenkins

**Common causes:**
- **Database not available** - Mock database connections in tests
- **Environment variables missing** - Add to Jenkinsfile
- **Port conflicts** - Use random ports in tests
- **Timezone issues** - Use UTC in tests

### Pipeline Stuck on Input

**Symptom:** Pipeline waits indefinitely

**Solution:**
- Check for prompts in console output
- Disable interactive confirmations in scripts

## Advanced Configuration

### Parameterized Builds

Add parameters to allow runtime configuration:

```groovy
pipeline {
    agent any
    parameters {
        choice(name: 'ENVIRONMENT', choices: ['dev', 'staging', 'prod'], description: 'Target environment')
        booleanParam(name: 'SKIP_TESTS', defaultValue: false, description: 'Skip test execution')
        string(name: 'DOCKER_TAG', defaultValue: 'latest', description: 'Docker image tag')
    }
    // ...
}
```

### Slack Notifications

Install **Slack Notification Plugin** and add:

```groovy
post {
    success {
        slackSend(color: 'good', message: "Build #${BUILD_NUMBER} succeeded!")
    }
    failure {
        slackSend(color: 'danger', message: "Build #${BUILD_NUMBER} failed!")
    }
}
```

### SonarQube Code Quality

Add stage for code quality analysis:

```groovy
stage('SonarQube Analysis') {
    steps {
        withSonarQubeEnv('SonarQube') {
            sh 'mvn sonar:sonar'
        }
    }
}
```

## Docker Hub Image Tags

After a successful build on `main` branch, images will be available:

```bash
# Pull latest version
docker pull your-username/practice-eureka-server:latest
docker pull your-username/practice-api-gateway:latest
docker pull your-username/practice-user-service:latest
docker pull your-username/practice-bio-service:latest
docker pull your-username/practice-angular-app:latest

# Pull specific build version
docker pull your-username/practice-user-service:42
```

## Local Pipeline Testing

Test the pipeline locally before committing:

```bash
# Test backend builds
cd backend/user-service && mvn clean test
cd backend/bio-service && mvn clean test

# Test frontend build
cd frontend/angular-app
npm ci
npm run test:ci

# Test Docker builds
docker build -t test-eureka backend/eureka-server
docker build -t test-gateway backend/api-gateway
docker build -t test-user backend/user-service
docker build -t test-bio backend/bio-service
docker build -t test-angular frontend/angular-app

# Cleanup
docker rmi test-eureka test-gateway test-user test-bio test-angular
```

## Performance Optimization

### Parallel Execution
The pipeline already uses parallel stages for:
- Backend tests (User + Bio services)
- Docker builds (all 5 services)

### Caching
- **Maven dependencies** - Cached in Docker layers
- **npm dependencies** - Cached in Docker layers
- **Docker layers** - Reused if unchanged

### Build Time Estimates
- Checkout: 5-10 seconds
- Backend Tests: 15-30 seconds (parallel)
- Frontend Tests: 20-40 seconds
- Docker Builds: 3-5 minutes (parallel, first build)
- Docker Builds: 30-60 seconds (cached)
- Docker Push: 1-2 minutes
- **Total:** 5-8 minutes (first build), 2-3 minutes (cached)

## Security Best Practices

1. **Never commit credentials** - Use Jenkins credentials store
2. **Use secret text** - For API keys and tokens
3. **Scan images** - Add Trivy or Snyk scanning
4. **Least privilege** - Jenkins user minimal permissions
5. **Enable audit logs** - Track all pipeline executions
6. **Use HTTPS** - For Jenkins web interface

## Next Steps

After Jenkins is working:
1. Set up webhooks for automatic builds on push
2. Add staging environment deployment
3. Implement blue-green deployment strategy
4. Add security scanning with Trivy
5. Integrate with monitoring (Prometheus)
6. Set up automated rollback on failure

## Resources

- [Jenkins Documentation](https://www.jenkins.io/doc/)
- [Pipeline Syntax](https://www.jenkins.io/doc/book/pipeline/syntax/)
- [Docker Pipeline Plugin](https://plugins.jenkins.io/docker-workflow/)
- [JUnit Plugin](https://plugins.jenkins.io/junit/)
