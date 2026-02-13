# Postman API Testing Guide

## Setup Instructions

### 1. Import Collection and Environment

1. Open Postman
2. Click **Import** in the top left
3. Import both files:
   - `Microservices-API.postman_collection.json`
   - `Microservices-Local.postman_environment.json`

### 2. Select Environment

1. In the top-right corner, select **Microservices Local** from the environment dropdown
2. Verify the `baseUrl` is set to `http://localhost:8080`

### 3. Start All Services

Before testing, ensure all services are running:

```bash
# Terminal 1: Eureka Server
cd backend/eureka-server
./mvnw spring-boot:run

# Terminal 2: API Gateway
cd backend/api-gateway
./mvnw spring-boot:run

# Terminal 3: User Service
cd backend/user-service
./mvnw spring-boot:run

# Terminal 4: Bio Service
cd backend/bio-service
./mvnw spring-boot:run

# Terminal 5: Angular Frontend (optional)
cd frontend/angular-app
ng serve
```

Also start MongoDB and Logstash:
```bash
cd database
docker compose up -d
```

## Testing Flow

### Step 1: Register a New User

1. Open **Auth & User Service** → **Register User**
2. Modify the request body if desired (username, email, password)
3. Click **Send**
4. ✅ The `userId` will be auto-saved to your environment

### Step 2: Login

1. Open **Auth & User Service** → **Login**
2. Use the same username/password from registration
3. Click **Send**
4. ✅ The JWT `authToken`, `userId`, and `username` are auto-saved

### Step 3: Get User Details (Authenticated)

1. Open **Auth & User Service** → **Get User by ID**
2. Click **Send**
3. Notice the Authorization header is automatically added with your token

### Step 4: Create a Bio (Authenticated)

1. Open **Bio Service** → **Create or Update Bio**
2. Modify the bio content if desired
3. Click **Send**
4. ✅ The `bioId` will be auto-saved

### Step 5: Get Bio by User ID (Authenticated)

1. Open **Bio Service** → **Get Bio by User ID**
2. Click **Send**
3. Verify your bio content is returned

## Collection Features

### Auto-Save Variables
The collection includes test scripts that automatically save:
- **authToken**: JWT token from login
- **userId**: User ID from registration/login
- **username**: Username from registration/login
- **bioId**: Bio ID from bio creation

### Bearer Token Authentication
All authenticated endpoints automatically use the `{{authToken}}` variable in the Authorization header.

### Health Checks
The **Health Checks** folder includes:
- API Gateway health check (if actuator enabled)
- Eureka Dashboard link (http://localhost:8761)

## Environment Variables

| Variable | Description | Auto-Set? |
|----------|-------------|-----------|
| `baseUrl` | API Gateway URL | No (pre-configured) |
| `authToken` | JWT authentication token | Yes (from Login) |
| `userId` | Logged-in user's ID | Yes (from Register/Login) |
| `username` | Logged-in user's username | Yes (from Register/Login) |
| `bioId` | Created bio's ID | Yes (from Create Bio) |

## Troubleshooting

### 401 Unauthorized
- Make sure you've run the **Login** request first
- Check that your token hasn't expired (default: 24 hours)
- Verify the token in the environment variables

### 503 Service Unavailable
- Ensure all services are registered with Eureka (check http://localhost:8761)
- Verify all microservices are running
- Check API Gateway logs for routing issues

### 403 Forbidden
- Verify the Authorization header is present
- Check that the token is valid and not expired
- Ensure the user exists and has proper permissions

### Connection Refused
- Verify MongoDB is running: `docker ps`
- Check that all Spring Boot services started successfully
- Ensure no port conflicts (8080, 8081, 8082, 8761)

## Expected Response Times

- **Register User**: 200-500ms
- **Login**: 100-300ms
- **Get User**: 50-150ms
- **Create Bio**: 100-200ms
- **Get Bio**: 50-150ms

Slower times may indicate:
- MongoDB connection issues
- Service discovery delays
- High system load

## Next Steps

After verifying all endpoints work:
1. Run a complete flow from registration to bio creation
2. Test with multiple users
3. Verify CORS from the Angular frontend
4. Export collection results for documentation
5. Move on to JMeter load testing
