# Intelligent Banking Risk Assessment System

Java Spring Boot backend + Python FastAPI ML engine for real-time credit risk scoring and fraud detection.

## Stack
Java · Spring Boot · JPA/Hibernate · H2 · REST API

## ML Engine
See: [banking-ml-engine](https://github.com/kevoflat/banking-ml-engine)

## API Endpoints
- POST /api/customers — create customer + auto credit score
- POST /api/loans/apply/{id} — loan application + ML risk decision  
- POST /api/transactions/customer/{id} — transaction + fraud scoring
- GET /actuator/health — system health

## Run
mvnw spring-boot:run