# Sports Settlement Service

A microservices-based sports betting event outcome handling and bet settlement system using Kafka and RocketMQ.

## Architecture

The system consists of two microservices:

### 1. Event API Service (Port 8080)
- **REST API**: Receives sports event results
- **Kafka Producer**: Publishes event outcomes to `event-outcomes` topic
- **Technologies**: Spring Boot, Kafka, Lombok

### 2. Settlement Service (Port 8081)
- **Kafka Consumer**: Listens to `event-outcomes` topic
- **Bet Matching**: Finds matching bets by eventId from H2 database
- **RocketMQ Producer**: Forwards bet settlements to `bet-settlements` topic
- **Technologies**: Spring Boot, Kafka, RocketMQ, H2, JPA, Lombok

## Prerequisites

- Docker & Docker Compose
- Java 21 (for local development)
- curl (for testing)

## Quick Start

### 1. Start All Services

```bash
docker compose up --build
```

This will start:
- Zookeeper (port 2181)
- Kafka (port 9092)
- RocketMQ NameServer (port 9876)
- RocketMQ Broker (ports 10909, 10911)
- Event API Service (port 8080)
- Settlement Service (port 8081)

### 2. Test the System

Submit an event result:

```bash
curl -X POST http://localhost:8080/events/evt-123/results \
  -H 'Content-Type: application/json' \
  -d '{"eventName":"Team A vs Team B","winnerId":"team-a"}'
```

Expected response: `202 Accepted`

### 3. Verify the Flow

Check the logs to see the message flow:

```bash
# Event API Service logs
docker logs event-api-service

# Settlement Service logs  
docker logs settlement-service
```

You should see:
1. Event API Service publishing to Kafka `event-outcomes`
2. Settlement Service consuming from Kafka
3. Settlement Service finding matching bets for `evt-123`
4. Settlement Service publishing bet settlements to RocketMQ

## Pre-seeded Test Data

The H2 database comes with sample bets:

| Bet ID | User ID | Event ID | Predicted Winner | Bet Amount |
|--------|---------|----------|------------------|------------|
| bet-1  | user-1  | evt-123  | team-a          | 100.0      |
| bet-2  | user-2  | evt-123  | team-b          | 50.0       |
| bet-3  | user-3  | evt-123  | team-a          | 75.0       |
| bet-4  | user-1  | evt-456  | team-c          | 200.0      |
| bet-5  | user-4  | evt-456  | team-d          | 125.0      |
| bet-6  | user-5  | evt-789  | team-e          | 150.0      |
| bet-7  | user-2  | evt-789  | team-f          | 80.0       |
| bet-8  | user-6  | evt-100  | team-g          | 300.0      |
| bet-9  | user-7  | evt-100  | team-h          | 90.0       |
| bet-10 | user-8  | evt-100  | team-g          | 180.0      |

## API Endpoints

### Event API Service

- **POST** `/events/{eventId}/results` - Submit event result
- **GET** `/health` - Health check

### Settlement Service

- **GET** `/h2-console` - H2 database console (JDBC URL: `jdbc:h2:mem:betsdb`)

## Message Schemas

### Event Outcome (Kafka `event-outcomes`)
```json
{
  "eventId": "evt-123",
  "eventName": "Team A vs Team B", 
  "winnerId": "team-a"
}
```

### Bet Settlement (RocketMQ `bet-settlements`)
```json
{
  "betId": "bet-1",
  "userId": "user-1",
  "eventId": "evt-123",
  "predictedWinnerId": "team-a",
  "actualWinnerId": "team-a",
  "betAmount": 100.0
}
```

## Testing Different Events

Try these sample requests:

```bash
# Event evt-123 (3 matching bets)
curl -X POST http://localhost:8080/events/evt-123/results \
  -H 'Content-Type: application/json' \
  -d '{"eventName":"Team A vs Team B","winnerId":"team-a"}'

# Event evt-456 (2 matching bets)
curl -X POST http://localhost:8080/events/evt-456/results \
  -H 'Content-Type: application/json' \
  -d '{"eventName":"Team C vs Team D","winnerId":"team-c"}'

# Event evt-789 (2 matching bets)
curl -X POST http://localhost:8080/events/evt-789/results \
  -H 'Content-Type: application/json' \
  -d '{"eventName":"Team E vs Team F","winnerId":"team-e"}'

# Event evt-100 (3 matching bets)
curl -X POST http://localhost:8080/events/evt-100/results \
  -H 'Content-Type: application/json' \
  -d '{"eventName":"Team G vs Team H","winnerId":"team-g"}'
```

## Development

### Local Development (without Docker)

1. Start infrastructure:
```bash
# Start only Kafka and RocketMQ
docker compose up zookeeper kafka rocketmq-nameserver rocketmq-broker
```

2. Run services:
```bash
# Terminal 1 - Event API Service
cd event-api-service
./gradlew bootRun

# Terminal 2 - Settlement Service  
cd settlement-service
./gradlew bootRun
```

### Run Tests

```bash
# Event API Service tests
cd event-api-service
./gradlew test

# Settlement Service tests
cd settlement-service
./gradlew test
```

## Troubleshooting

### Services won't start
- Ensure ports 8080, 8081, 2181, 9092, 9876, 10909, 10911 are available
- Check Docker logs: `docker logs <container-name>`

### RocketMQ connection issues
- Verify RocketMQ containers are healthy: `docker ps`
- Check RocketMQ logs: `docker logs rocketmq-nameserver` and `docker logs rocketmq-broker`

### Kafka connection issues
- Ensure Kafka is ready before services start (Docker Compose handles this with `depends_on`)
- Check Kafka logs: `docker logs kafka`

### No matching bets found
- Verify the eventId in your request matches the pre-seeded data
- Check H2 console at `http://localhost:8081/h2-console`

## Monitoring

### Container Status
```bash
docker ps
```

### Services Health
```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
```

### Application Logs
```bash
# Real-time logs
docker logs -f event-api-service
docker logs -f settlement-service

# All logs
docker compose logs
```

## Cleanup

Stop all services:
```bash
docker compose down
```