# ELK Stack (Elasticsearch, Logstash, Kibana) Guide

This guide explains how to use the ELK stack for centralized logging and log visualization in the microservices application.

## Overview

The ELK stack provides:
- **Elasticsearch** - Stores and indexes logs
- **Logstash** - Collects, processes, and forwards logs from services
- **Kibana** - Web UI for searching, visualizing, and analyzing logs

## Architecture

```
┌─────────────────────────────────────────────────────┐
│  Spring Boot Services (User, Bio, API Gateway)      │
│  - Log via Logback                                  │
│  - Send JSON logs to Logstash:5000                  │
└─────────────────┬───────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────┐
│  Logstash :5000                                     │
│  - Receives JSON logs via TCP                       │
│  - Filters and enriches logs                        │
│  - Outputs to Elasticsearch                         │
└─────────────────┬───────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────┐
│  Elasticsearch :9200                                │
│  - Indexes logs by service and date                 │
│  - Enables full-text search                         │
│  - Stores data in volumes                           │
└─────────────────┬───────────────────────────────────┘
                  │
                  ↓
┌─────────────────────────────────────────────────────┐
│  Kibana :5601                                       │
│  - Web UI for log analysis                          │
│  - Create dashboards and visualizations             │
│  - Real-time log monitoring                         │
└─────────────────────────────────────────────────────┘
```

## Quick Start

### 1. Start ELK Stack

The ELK stack is included in the docker-compose.yml:

```bash
cd database
docker compose up -d
```

Wait for all services to become healthy (2-3 minutes):
- Elasticsearch: ~60 seconds
- Logstash: ~30 seconds (waits for Elasticsearch)
- Kibana: ~60 seconds (waits for Elasticsearch)

### 2. Verify Services Are Running

```bash
# Check Elasticsearch
curl http://localhost:9200

# Check Logstash
curl http://localhost:9600

# Check Kibana
curl http://localhost:5601/api/status
```

### 3. Access Kibana

Open http://localhost:5601 in your browser.

## Kibana Setup

### First-Time Setup

#### 1. Create Index Pattern

When you first access Kibana:

1. Wait for logs to be generated (use the application or run Postman tests)
2. Navigate to **Management** → **Stack Management** → **Index Patterns**
3. Click **Create index pattern**
4. Index pattern name: `microservices-logs-*`
5. Click **Next step**
6. Time field: `@timestamp`
7. Click **Create index pattern**

#### 2. View Logs in Discover

1. Click the hamburger menu (☰) → **Discover**
2. Select your index pattern: `microservices-logs-*`
3. You should see logs from all services!

## Using Kibana

### Discover - Search Logs

#### Basic Search

In the **Discover** tab:

**Search by service:**
```
service_name:"user-service"
service_name:"bio-service"
service_name:"api-gateway"
```

**Search by log level:**
```
level:"ERROR"
level:"WARN"
level:"INFO"
```

**Search by message content:**
```
message:"NullPointerException"
message:"Authentication failed"
message:"registered"
```

**Combine filters:**
```
service_name:"user-service" AND level:"ERROR"
message:"MongoDB" AND level:"WARN"
```

#### Time Range

- Click the time picker (top right)
- Select: Last 15 minutes, Last 1 hour, Last 24 hours, etc.
- Or set custom range

#### Filter by Fields

1. Click **+ Add filter**
2. Field: `service_name`
3. Operator: `is`
4. Value: `user-service`
5. Click **Save**

### Visualizations

#### Create a Pie Chart - Logs by Service

1. Click **Visualize** → **Create visualization**
2. Select **Pie**
3. Choose index pattern: `microservices-logs-*`
4. **Buckets** → **Add** → **Split slices**
   - Aggregation: `Terms`
   - Field: `service_name.keyword`
   - Size: 10
5. Click **Update** (▶️)
6. Click **Save** → Name: "Logs by Service"

#### Create a Line Chart - Logs Over Time

1. **Visualize** → **Create visualization** → **Line**
2. Choose index pattern: `microservices-logs-*`
3. Y-axis: Count (default)
4. X-axis: Date Histogram → `@timestamp`
5. **Add sub-buckets** → **Split series**
   - Aggregation: `Terms`
   - Field: `service_name.keyword`
6. Click **Update**
7. Save: "Logs Over Time by Service"

#### Create a Data Table - Error Logs

1. **Visualize** → **Create visualization** → **Data table**
2. Choose index pattern: `microservices-logs-*`
3. **Buckets** → **Split rows**
   - Aggregation: `Terms`
   - Field: `logger_name.keyword`
   - Order by: `Metric: Count`
   - Descending
   - Size: 20
4. **Add filter**: `level:"ERROR"`
5. Save: "Top Error Loggers"

### Dashboards

#### Create a Dashboard

1. Click **Dashboard** → **Create dashboard**
2. Click **Add**
3. Select your saved visualizations:
   - Logs by Service
   - Logs Over Time by Service
   - Top Error Loggers
4. Arrange and resize panels
5. Click **Save** → Name: "Microservices Overview"

#### Real-Time Monitoring

1. Open your dashboard
2. Click the time picker → **Last 15 minutes**
3. Enable auto-refresh: Click ⟳ → Select **10 seconds**
4. Watch logs update in real-time!

## Index Management

### View Indices

```bash
# List all indices
curl http://localhost:9200/_cat/indices?v

# Check specific index
curl http://localhost:9200/microservices-logs-user-service-2026.02.13
```

### Index Naming Pattern

Logs are stored in daily indices:
```
microservices-logs-user-service-2026.02.13
microservices-logs-bio-service-2026.02.13
microservices-logs-api-gateway-2026.02.13
microservices-logs-eureka-server-2026.02.13
```

### Delete Old Indices

```bash
# Delete indices older than 7 days (manual)
curl -X DELETE http://localhost:9200/microservices-logs-*-2026.02.01
```

## Common Use Cases

### 1. Debug Authentication Issues

**Query:**
```
service_name:"user-service" AND message:"Authentication"
```

**Filter:** Last 1 hour

### 2. Find All Errors

**Query:**
```
level:"ERROR"
```

**Group by:** `service_name` to see which service has the most errors

### 3. Monitor Service Startup

**Query:**
```
message:"Started" OR message:"Tomcat started"
```

**Sort by:** `@timestamp` (descending)

### 4. Track API Requests

**Query:**
```
message:"HTTP" OR message:"Request"
```

**Filter by service:** `api-gateway`

### 5. Database Connection Issues

**Query:**
```
message:"MongoDB" AND level:"ERROR"
```

## Advanced Queries (KQL)

Kibana Query Language (KQL) examples:

```kql
# Exact match
service_name:"user-service"

# Wildcard
message:*Exception*

# Exists
_exists_:error_message

# Range
level_value >= 30000

# Boolean
service_name:"user-service" and level:"ERROR"
service_name:("user-service" or "bio-service")

# Negation
not level:"INFO"

# Nested
message:(failed or error) and service_name:"api-gateway"
```

## Sample Searches

### 1. Recent Errors Across All Services

```kql
level:"ERROR"
```
Time: Last 15 minutes

### 2. User Service Registration Activity

```kql
service_name:"user-service" AND message:*register*
```
Time: Last 1 hour

### 3. API Gateway Routing Issues

```kql
service_name:"api-gateway" AND (message:*404* OR message:*503*)
```

### 4. High-Level Logs Only (WARN/ERROR)

```kql
level:("WARN" OR "ERROR")
```

### 5. Slow Database Queries

```kql
message:*MongoDB* AND message:*slow*
```

## Troubleshooting

### No Logs Appearing in Kibana

**Check Elasticsearch is receiving logs:**
```bash
curl http://localhost:9200/_cat/indices?v
```
You should see indices like `microservices-logs-user-service-*`

**Check Logstash is forwarding logs:**
```bash
docker logs practice-logstash
```
Look for Elasticsearch connection messages.

**Generate logs:**
- Use the Angular app (login, create bio)
- Run Postman tests
- Check `docker compose logs user-service`

### Kibana Won't Load

**Check Kibana logs:**
```bash
docker logs practice-kibana
```

**Verify Elasticsearch is healthy:**
```bash
curl http://localhost:9200/_cluster/health
```

**Restart Kibana:**
```bash
docker compose restart kibana
```

### Elasticsearch Out of Memory

**Symptom:** Elasticsearch crashes or becomes unresponsive

**Solution:** Increase heap size in docker-compose.yml:
```yaml
environment:
  - "ES_JAVA_OPTS=-Xmx1g -Xms1g"  # Increase from 512m
```

### Disk Space Issues

**Check disk usage:**
```bash
docker system df
```

**Delete old indices:**
```bash
# Delete all logs older than 3 days
curl -X DELETE "http://localhost:9200/microservices-logs-*-2026.02.0[1-9]"
```

## Performance Optimization

### 1. Index Lifecycle Management

Set up automatic deletion of old indices:

```bash
# Create ILM policy (via Kibana Dev Tools)
PUT _ilm/policy/microservices-logs-policy
{
  "policy": {
    "phases": {
      "hot": {
        "actions": {}
      },
      "delete": {
        "min_age": "7d",
        "actions": {
          "delete": {}
        }
      }
    }
  }
}
```

### 2. Reduce Log Volume

**Filter out noisy logs in Logback:**

```xml
<logger name="org.springframework.web" level="WARN"/>
<logger name="com.netflix.discovery" level="WARN"/>
```

**Filter in Logstash:**

```
filter {
  # Drop DEBUG logs
  if [level] == "DEBUG" {
    drop {}
  }
}
```

### 3. Optimize Elasticsearch

**Increase refresh interval:**
```bash
curl -X PUT "http://localhost:9200/microservices-logs-*/_settings" \
  -H 'Content-Type: application/json' \
  -d '{"index": {"refresh_interval": "30s"}}'
```

## Exporting Data

### Export Search Results

1. Run your search in **Discover**
2. Click **Share** → **CSV Reports**
3. Click **Generate CSV**
4. Download the file

### Export Dashboard

1. Open your dashboard
2. Click **Share** → **PDF Reports**
3. Click **Generate PDF**

## Integration with Alerts

### Example: Email Alert on Errors

1. Navigate to **Stack Management** → **Alerts and Insights** → **Rules**
2. Create new rule
3. **Index threshold**:
   - Index: `microservices-logs-*`
   - When: `count() > 10`
   - Over: `5 minutes`
   - Grouped by: `service_name`
   - Filter: `level:"ERROR"`
4. Action: **Email**
5. Configure SMTP settings
6. Save

## Useful Kibana Shortcuts

- **`/`** - Focus search bar
- **`Ctrl+/`** - Show keyboard shortcuts
- **`t`** - Toggle top menu
- **`d`** - Go to Dashboard
- **`v`** - Go to Visualize

## Best Practices

1. **Create index patterns** for each service separately if needed
2. **Use time-based indices** for better performance
3. **Set up ILM policies** to auto-delete old data
4. **Create dashboards** for common scenarios (errors, performance, etc.)
5. **Use saved searches** for frequently used queries
6. **Enable auto-refresh** for real-time monitoring
7. **Export dashboards** for backup and sharing
8. **Monitor Elasticsearch health** regularly
9. **Set up alerts** for critical errors
10. **Document custom queries** and visualizations

## Sample Dashboard Queries

Save these as **Saved Searches** for quick access:

**1. Authentication Failures**
```kql
service_name:"user-service" AND message:*authentication* AND level:"ERROR"
```

**2. Service Startup Events**
```kql
message:*Started*Application*
```

**3. MongoDB Connection Issues**
```kql
message:*MongoDB* AND level:("ERROR" OR "WARN")
```

**4. HTTP 500 Errors**
```kql
message:*500* OR message:*Internal Server Error*
```

**5. Slow Requests (>1s)**
```kql
message:*took* AND message:*ms* # Adjust based on your logging format
```

## Resources

- [Kibana User Guide](https://www.elastic.co/guide/en/kibana/current/index.html)
- [KQL Syntax](https://www.elastic.co/guide/en/kibana/current/kuery-query.html)
- [Elasticsearch Reference](https://www.elastic.co/guide/en/elasticsearch/reference/current/index.html)
- [Logstash Configuration](https://www.elastic.co/guide/en/logstash/current/configuration.html)

## Next Steps

1. Set up index lifecycle management for auto-cleanup
2. Create alerts for critical errors
3. Build comprehensive dashboards for each service
4. Integrate with Slack/email for notifications
5. Set up Elasticsearch security (production)
6. Consider adding APM (Application Performance Monitoring)
7. Explore machine learning features for anomaly detection
