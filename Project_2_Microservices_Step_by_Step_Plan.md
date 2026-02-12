# Project 2 -- Microservices Conversion & Cloud Deployment Plan

## Step 1 -- Define Microservice Boundaries (Feature-Based)

-   Identify distinct features and split into separate services (e.g.,
    Auth, Calendar, Event, Poll).
-   Clearly define which service owns which data.
-   Document all endpoints per service.
-   Define shared IDs (userId, calendarId, eventId).
-   Ensure each service is independently deployable.

------------------------------------------------------------------------

## Step 2 -- Set Up Spring Cloud Foundation

-   Create a **Discovery Service (Eureka Server)**.
-   Create an **API Gateway (Spring Cloud Gateway)**.
-   Configure all services to register with Eureka.
-   Define gateway route rules (e.g., `/api/auth/**`,
    `/api/calendars/**`).
-   Confirm services can be accessed only through the gateway.

------------------------------------------------------------------------

## Step 3 -- Extract Microservices from the Monolith

-   Create separate Spring Boot applications per service.
-   Move controllers, services, repositories, and DTOs into the correct
    service.
-   Remove cross-service repository dependencies.
-   Replace cross-service calls with REST calls if required.
-   Verify each service runs independently.

------------------------------------------------------------------------

## Step 4 -- Assign Independent Databases

-   Provide each microservice with its own database.
-   Configure separate connection strings per service.
-   Use environment variables for DB configuration.
-   Validate data isolation across services.

------------------------------------------------------------------------

## Step 5 -- Implement JWT Authentication

-   Auth service issues JWT tokens upon login.
-   API Gateway validates JWT for protected routes.
-   Frontend stores token securely and attaches
    `Authorization: Bearer <token>`.
-   Secure all protected endpoints.

------------------------------------------------------------------------

## Step 6 -- Dockerize All Services

-   Create a Dockerfile for each microservice.
-   Create Dockerfile for discovery and gateway.
-   Use Docker Compose locally for integration testing.
-   Confirm containerized services communicate correctly.

------------------------------------------------------------------------

## Step 7 -- Implement Required Testing

### Backend

-   Unit testing with JUnit5 and Mockito.
-   Validate service logic and controller endpoints.

### API Testing

-   Create Postman collection for all services.
-   Include authentication flow and protected endpoints.

### Frontend

-   Maintain Jasmine and Karma tests.

### Load Testing

-   Create JMeter test plan targeting gateway endpoints.

------------------------------------------------------------------------

## Step 8 -- Provision AWS Infrastructure

-   Create EC2 instances (one per microservice container).
-   Configure security groups (Gateway public, services private).
-   Install Docker on all EC2 instances.
-   Verify network connectivity between instances.

------------------------------------------------------------------------

## Step 9 -- Deploy Containers to EC2

-   Push Docker images to a registry (Docker Hub or ECR).
-   Pull images on respective EC2 instances.
-   Run containers with proper environment variables.
-   Confirm services register with discovery in cloud.

------------------------------------------------------------------------

## Step 10 -- Serve Frontend via S3

-   Run Angular production build
    (`ng build --configuration production`).
-   Create S3 bucket for static hosting.
-   Upload build artifacts to S3.
-   Configure bucket for public static website hosting.

------------------------------------------------------------------------

## Step 11 -- Configure Jenkins for Automated Deployment

-   Install and configure Jenkins.
-   Create pipeline stages:
    1.  Checkout code
    2.  Run backend tests
    3.  Build Docker images
    4.  Push images to registry
    5.  Deploy containers to EC2
    6.  Build frontend
    7.  Upload frontend to S3
-   Validate end-to-end automated deployment from commit to cloud.

------------------------------------------------------------------------

# Definition of Done Checklist

-   Gateway routes correctly to all microservices
-   All services registered with discovery
-   JWT authentication enforced
-   Each service has its own database
-   Each service runs as Docker container on its own EC2
-   Jenkins performs automated deployment
-   Frontend hosted on S3
-   Postman, JMeter, and unit tests validated
