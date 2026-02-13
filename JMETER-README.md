# JMeter Load Testing Guide

## Overview

This JMeter test plan simulates multiple users performing the complete application flow:
1. Register a new user
2. Login to get JWT token
3. Create a bio
4. Retrieve the bio

## Prerequisites

### Install JMeter

**Download:**
- Visit: https://jmeter.apache.org/download_jmeter.cgi
- Download Apache JMeter (binary)
- Extract to a folder (e.g., `C:\jmeter` or `/opt/jmeter`)

**Verify Installation:**
```bash
# Windows
cd C:\jmeter\bin
jmeter.bat

# Mac/Linux
cd /opt/jmeter/bin
./jmeter.sh
```

### Start All Services

Before running load tests, ensure all services are running:

```bash
# Start MongoDB and Logstash
cd database
docker compose up -d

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
```

Wait for all services to register with Eureka (check http://localhost:8761).

## Running the Load Test

### Option 1: GUI Mode (Recommended for Testing)

1. **Open JMeter:**
   ```bash
   cd C:\jmeter\bin
   jmeter.bat  # Windows
   # or
   ./jmeter.sh  # Mac/Linux
   ```

2. **Load Test Plan:**
   - File → Open
   - Select `Microservices-LoadTest.jmx`

3. **Configure Load:**
   - Click on "User Registration and Login Flow" thread group
   - Adjust settings:
     - **Number of Threads (users)**: 10 (default)
     - **Ramp-Up Period**: 5 seconds (1 user every 0.5s)
     - **Loop Count**: 1 (each user runs once)

4. **Run Test:**
   - Click the green "Start" button (▶️)
   - Watch results in real-time

5. **View Results:**
   - **View Results Tree**: See individual requests/responses
   - **Summary Report**: See aggregated statistics
   - **Graph Results**: See performance over time

### Option 2: CLI Mode (Recommended for Production)

```bash
# Navigate to JMeter bin directory
cd C:\jmeter\bin

# Run test and generate report
jmeter -n -t "path/to/Microservices-LoadTest.jmx" -l results.jtl -e -o report/

# -n: Non-GUI mode
# -t: Test plan file
# -l: Results log file
# -e: Generate report dashboard
# -o: Output folder for report
```

Then open `report/index.html` in your browser to view the dashboard.

## Test Plan Details

### Thread Group Configuration

| Parameter | Default | Description |
|-----------|---------|-------------|
| Number of Threads | 10 | Concurrent users |
| Ramp-Up Period | 5 seconds | Time to start all threads |
| Loop Count | 1 | Times each thread runs |

**Total Requests:** 10 users × 4 requests = 40 requests

### Request Flow

1. **Register User**
   - POST `/api/users`
   - Creates unique user: `loadtest_1`, `loadtest_2`, etc.
   - Extracts `userId` from response

2. **Login**
   - POST `/api/auth/login`
   - Uses credentials from registration
   - Extracts JWT `authToken` from response

3. **Create Bio**
   - POST `/api/bios`
   - Sends Authorization header with token
   - Uses extracted `userId`
   - Asserts 200 OK response

4. **Get Bio**
   - GET `/api/bios/user/{userId}`
   - Sends Authorization header with token
   - Verifies bio can be retrieved
   - Asserts 200 OK response

### Assertions

Each request includes a **200 OK** assertion that fails if the response code isn't 200.

### Listeners (Result Viewers)

1. **View Results Tree**: Individual request/response details
2. **Summary Report**: Aggregated statistics (avg, min, max, throughput)
3. **Graph Results**: Visual performance graph

## Interpreting Results

### Key Metrics

| Metric | Good | Warning | Critical |
|--------|------|---------|----------|
| **Average Response Time** | <200ms | 200-500ms | >500ms |
| **Error Rate** | 0% | <1% | >1% |
| **Throughput** | >20/sec | 10-20/sec | <10/sec |
| **90th Percentile** | <300ms | 300-800ms | >800ms |

### Summary Report Columns

- **# Samples**: Total requests sent
- **Average**: Average response time (ms)
- **Min**: Fastest response time
- **Max**: Slowest response time
- **Std. Dev.**: Standard deviation (consistency)
- **Error %**: Percentage of failed requests
- **Throughput**: Requests per second
- **KB/sec**: Data transferred per second

## Scaling the Load Test

### Light Load (Baseline)
```
Threads: 5
Ramp-Up: 2 seconds
Loops: 1
Total Requests: 20
```

### Medium Load
```
Threads: 50
Ramp-Up: 10 seconds
Loops: 2
Total Requests: 400
```

### Heavy Load (Stress Test)
```
Threads: 100
Ramp-Up: 20 seconds
Loops: 5
Total Requests: 2000
```

### Endurance Test
```
Threads: 20
Ramp-Up: 10 seconds
Loops: Infinite
Duration: 300 seconds (5 minutes)
```

## Troubleshooting

### High Error Rate

**Symptoms:** Error % > 1%

**Common Causes:**
1. Services not fully started
2. MongoDB not running
3. Services not registered with Eureka
4. Port conflicts

**Fix:**
- Check all services are UP in Eureka dashboard
- Verify MongoDB: `docker ps | grep mongo`
- Check service logs for errors

### Slow Response Times

**Symptoms:** Average > 500ms

**Common Causes:**
1. Cold start (first requests are slow)
2. Database connection pool exhausted
3. Too many concurrent requests
4. System resource constraints

**Fix:**
- Run a warm-up test first (5 users, 1 loop)
- Reduce thread count
- Check system CPU/memory usage
- Increase MongoDB connection pool

### Connection Refused

**Symptoms:** Connection refused errors

**Fix:**
- Verify API Gateway is running on port 8080
- Check `BASE_URL` variable in test plan
- Ensure no firewall blocking

### Authentication Failures

**Symptoms:** 401 or 403 errors after login

**Causes:**
- JWT token extraction failed
- Token expired during test
- Authorization header not sent

**Fix:**
- Check "View Results Tree" → Login request
- Verify token is extracted (check variables)
- Ensure Authorization header on Bio requests

## Expected Performance

Based on a typical development machine:

| Endpoint | Expected Avg | 90th Percentile |
|----------|--------------|-----------------|
| Register User | 150-250ms | 300ms |
| Login | 100-200ms | 250ms |
| Create Bio | 100-180ms | 220ms |
| Get Bio | 50-120ms | 150ms |

**Overall Test (40 requests):**
- Duration: 6-8 seconds
- Throughput: 5-7 requests/sec
- Error Rate: 0%

## Advanced: Custom Load Patterns

### Spike Test
Test how system handles sudden traffic spike:
1. Start with 5 users, ramp-up 2s
2. Add constant timer: 10000ms (10s pause)
3. Spike to 100 users, ramp-up 1s

### Ramp-Up Test
Gradually increase load to find breaking point:
```
Thread Group 1: 10 users, ramp 5s, loop 1
Thread Group 2: 25 users, ramp 10s, loop 1 (start after 30s)
Thread Group 3: 50 users, ramp 15s, loop 1 (start after 60s)
```

## Generating Reports

### HTML Dashboard Report

```bash
# After running test in CLI mode
jmeter -n -t Microservices-LoadTest.jmx -l results.jtl -e -o report/

# Open report
# Windows
start report/index.html

# Mac
open report/index.html

# Linux
xdg-open report/index.html
```

The dashboard includes:
- APDEX (Application Performance Index)
- Requests summary
- Statistics table
- Error analysis
- Response time graphs
- Throughput over time

## Next Steps

1. **Establish Baseline**: Run test with current load (10 users)
2. **Document Results**: Save Summary Report screenshot
3. **Increase Load**: Test with 50, 100 users
4. **Identify Bottlenecks**: Find slowest endpoints
5. **Optimize**: Improve slow services
6. **Retest**: Verify improvements
7. **Set SLAs**: Define acceptable response times

## Resources

- JMeter Documentation: https://jmeter.apache.org/usermanual/index.html
- Best Practices: https://jmeter.apache.org/usermanual/best-practices.html
