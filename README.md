# AdPulse: Ad-Serving & Analytics Platform

An ad platform built as Spring Boot microservices. Advertisers create campaigns with budgets and targeting,
publishers request ads, every impression and click flows through Kafka, budgets are spent down in real time,
and advertisers see hourly analytics.

**Stack:** Java 17 · Spring Boot 3.3 · Spring Cloud 2023 (Gateway, Eureka, OpenFeign) · MyBatis ·
PostgreSQL 16 · Flyway · Kafka (KRaft) · JWT (jjwt) · Resilience4j · Micrometer Tracing + Zipkin · Prometheus ·
Logback JSON logs · Docker Compose


