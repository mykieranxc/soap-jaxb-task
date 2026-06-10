# SOAP Integration Service (Spring Boot + MySQL + Kubernetes)

This project is a Spring Boot SOAP integration service that consumes a public Country SOAP API, enriches the data, and stores it in MySQL. It supports Docker and Kubernetes deployment.

---

# Tech Stack

- Java 17
- Spring Boot
- Spring Web Services (SOAP)
- MySQL 8
- JPA / Hibernate
- Resilience4j (Circuit Breaker + Retry)
- Docker
- Kubernetes (K8s)

---

# Project Structure


project-root/
│
├── src/
├── pom.xml
├── Dockerfile
├── k8s/
│ ├── mysql.yaml
│ ├── app.yaml
│


---

#  1. Running Locally

## 1.1 Start MySQL

Make sure MySQL is running locally:

```sql
CREATE DATABASE soapdb;

1.2 Configure application.properties

1.3 Run the application
./mvnw spring-boot:run
1.4 Test API
POST http://localhost:8080/api/countries/sync/Kenya

