# Notification service

Spring Boot consumer for ShopSphere events. It reads Avro records from the MSK topics `shopsphere.orders` and `shopsphere.payments`, using the Glue Schema Registry and IAM authentication. It does not own a database. External Secrets mounts the broker list. The pod identity role can connect, read, and describe the consumer group.

When `KAFKA_ENABLED` is false the process only serves health and an empty notification list, which is how the tests run.

## API

- `GET /health`
- `GET /api/v1/notifications` returns events received since the process started

## Run

```bash
mvn test
mvn spring-boot:run
```
