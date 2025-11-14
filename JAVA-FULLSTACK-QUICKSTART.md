# Java Full-Stack Developer - Container Mastery Guide 🚀☕

> **तपाईंको Background:** Java + React Developer  
> **Goal:** Production-ready containerization skills  
> **Timeline:** 3-4 महिना intensive learning

## 🎯 **Learning Path - Java Developer Optimized**

### **Phase 1: Container Foundation (3-4 weeks)**

_तपाईंको Java apps containerize गर्न सिक्ने_

#### **Week 1: Docker Basics with Spring Boot**

- **Module:** `01-Docker-Fundamentals`
- **Focus:** Spring Boot application containerization
- **Practice Project:** Simple REST API को Docker image बनाउने

```dockerfile
# तपाईंको Spring Boot app को लागि optimized Dockerfile
FROM eclipse-temurin:17-jre-alpine
VOLUME /tmp
COPY target/spring-boot-app.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

#### **Week 2: Multi-stage Builds for Java**

- **Module:** `02-Images-and-Registry`
- **Focus:** Production-ready Spring Boot images
- **Practice Project:** Maven/Gradle build process containerize गर्ने

```dockerfile
# Multi-stage build - Maven
FROM maven:3.8.4-openjdk-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

#### **Week 3: Full-Stack with Docker Compose**

- **Module:** `05-Docker-Compose`
- **Focus:** Spring Boot + React + Database stack
- **Practice Project:** Complete full-stack application

```yaml
# docker-compose.yml - तपाईंको full-stack setup
version: "3.8"
services:
  # Spring Boot Backend
  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - DB_HOST=database
    depends_on:
      - database

  # React Frontend
  frontend:
    build: ./frontend
    ports:
      - "3000:80"
    depends_on:
      - backend

  # PostgreSQL Database
  database:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: myapp
      POSTGRES_USER: user
      POSTGRES_PASSWORD: password
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

#### **Week 4: Data Management & Production Setup**

- **Module:** `06-Data-Management`
- **Focus:** Database persistence, file uploads
- **Practice Project:** File upload feature with S3 integration

---

### **Phase 2: Kubernetes for Java Apps (4-5 weeks)**

_Production-scale deployment सिक्ने_

#### **Week 5-6: Kubernetes Fundamentals**

- **Module:** `08-Kubernetes-Platform`
- **Focus:** Spring Boot deployment on Kubernetes
- **Practice Project:** REST API को K8s deployment

```yaml
# Spring Boot Kubernetes Deployment
apiVersion: apps/v1
kind: Deployment
metadata:
  name: spring-boot-api
spec:
  replicas: 3
  selector:
    matchLabels:
      app: spring-boot-api
  template:
    metadata:
      labels:
        app: spring-boot-api
    spec:
      containers:
        - name: api
          image: your-registry/spring-boot-api:latest
          ports:
            - containerPort: 8080
          env:
            - name: SPRING_PROFILES_ACTIVE
              value: "kubernetes"
            - name: DB_HOST
              valueFrom:
                configMapKeyRef:
                  name: app-config
                  key: database.host
          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: 8080
            initialDelaySeconds: 30
          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 8080
            initialDelaySeconds: 60
```

#### **Week 7-8: ConfigMaps, Secrets & Persistence**

- **Module:** `08-Kubernetes-Platform`
- **Focus:** Spring Boot configuration management
- **Practice Project:** Database integration with persistent storage

```yaml
# Spring Boot Configuration
apiVersion: v1
kind: ConfigMap
metadata:
  name: spring-boot-config
data:
  application.yml: |
    spring:
      datasource:
        url: jdbc:postgresql://postgres-service:5432/myapp
        username: ${DB_USERNAME}
        password: ${DB_PASSWORD}
      jpa:
        hibernate:
          ddl-auto: validate
        properties:
          hibernate:
            dialect: org.hibernate.dialect.PostgreSQLDialect
    management:
      endpoints:
        web:
          exposure:
            include: health,info,metrics
      endpoint:
        health:
          show-details: always
          probes:
            enabled: true
```

#### **Week 9: Auto-scaling & Monitoring**

- **Module:** `08-Kubernetes-Platform` + `Production-Guide`
- **Focus:** HPA for Spring Boot, monitoring setup
- **Practice Project:** Load testing र auto-scaling

---

### **Phase 3: Production Deployment (4-5 weeks)**

_Real-world deployment pipeline बनाउने_

#### **Week 10-11: CI/CD with GitHub Actions**

- **Module:** `07-Production-Deployment`
- **Focus:** Maven/Gradle को automated pipeline
- **Practice Project:** Complete CI/CD for Spring Boot + React

```yaml
# GitHub Actions - Java focused
name: Java Full-Stack CI/CD

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  test-backend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: "17"
          distribution: "temurin"

      - name: Cache Maven dependencies
        uses: actions/cache@v3
        with:
          path: ~/.m2
          key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}

      - name: Run backend tests
        run: |
          cd backend
          mvn clean test
          mvn jacoco:report

      - name: Upload coverage to Codecov
        uses: codecov/codecov-action@v3
        with:
          file: ./backend/target/site/jacoco/jacoco.xml

  test-frontend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Setup Node.js
        uses: actions/setup-node@v3
        with:
          node-version: "18"
          cache: "npm"
          cache-dependency-path: frontend/package-lock.json

      - name: Install dependencies
        run: |
          cd frontend
          npm ci

      - name: Run frontend tests
        run: |
          cd frontend
          npm run test:coverage

      - name: Build React app
        run: |
          cd frontend
          npm run build

  build-and-deploy:
    needs: [test-backend, test-frontend]
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'

    steps:
      - uses: actions/checkout@v4

      # Build Spring Boot
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: "17"
          distribution: "temurin"

      - name: Build Spring Boot JAR
        run: |
          cd backend
          mvn clean package -DskipTests

      # Build React
      - name: Setup Node.js
        uses: actions/setup-node@v3
        with:
          node-version: "18"
          cache: "npm"
          cache-dependency-path: frontend/package-lock.json

      - name: Build React
        run: |
          cd frontend
          npm ci
          npm run build

      # Docker builds
      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3

      - name: Login to DockerHub
        uses: docker/login-action@v3
        with:
          username: ${{ secrets.DOCKERHUB_USERNAME }}
          password: ${{ secrets.DOCKERHUB_TOKEN }}

      - name: Build and push backend
        uses: docker/build-push-action@v5
        with:
          context: ./backend
          push: true
          tags: |
            ${{ secrets.DOCKERHUB_USERNAME }}/spring-boot-api:latest
            ${{ secrets.DOCKERHUB_USERNAME }}/spring-boot-api:${{ github.sha }}

      - name: Build and push frontend
        uses: docker/build-push-action@v5
        with:
          context: ./frontend
          push: true
          tags: |
            ${{ secrets.DOCKERHUB_USERNAME }}/react-frontend:latest
            ${{ secrets.DOCKERHUB_USERNAME }}/react-frontend:${{ github.sha }}

      # Deploy to Kubernetes
      - name: Deploy to EKS
        run: |
          # Update image tags in K8s manifests
          sed -i 's|BACKEND_IMAGE_TAG|${{ github.sha }}|g' k8s/backend-deployment.yaml
          sed -i 's|FRONTEND_IMAGE_TAG|${{ github.sha }}|g' k8s/frontend-deployment.yaml

          # Apply manifests
          kubectl apply -f k8s/

          # Wait for deployments
          kubectl rollout status deployment/spring-boot-api
          kubectl rollout status deployment/react-frontend
```

#### **Week 12-13: AWS EKS Production Setup**

- **Module:** `Production-Guide`
- **Focus:** EKS cluster, RDS, Load Balancers
- **Practice Project:** Production-grade Java application deployment

#### **Week 14-15: Monitoring & Security**

- **Module:** `Production-Guide` + `Advanced-Topics`
- **Focus:** Prometheus/Grafana, security best practices
- **Practice Project:** Complete observability setup

---

## 🛠️ **Java Developer को लागि Key Projects:**

### **Project 1: E-commerce Microservice**

```
📁 ecommerce-microservice/
├── 📁 user-service/          # Spring Boot + JPA
├── 📁 product-service/       # Spring Boot + MongoDB
├── 📁 order-service/         # Spring Boot + PostgreSQL
├── 📁 frontend/              # React + TypeScript
├── 📁 api-gateway/           # Spring Cloud Gateway
└── 📁 k8s-manifests/         # Kubernetes deployments
```

### **Project 2: Real-time Chat Application**

```
📁 chat-application/
├── 📁 backend/               # Spring Boot + WebSocket
├── 📁 frontend/              # React + Socket.io
├── 📁 redis/                 # Session storage
└── 📁 monitoring/            # Prometheus + Grafana
```

### **Project 3: DevOps Dashboard**

```
📁 devops-dashboard/
├── 📁 spring-boot-api/       # REST API
├── 📁 react-dashboard/       # Admin UI
├── 📁 jenkins-integration/   # CI/CD pipeline
└── 📁 helm-charts/           # Kubernetes packaging
```

---

## 🎯 **Learning Milestones:**

| Week      | Milestone        | Output                              |
| --------- | ---------------- | ----------------------------------- |
| **1-2**   | Container Basics | Spring Boot image बनाउन सक्ने       |
| **3-4**   | Full-Stack Setup | Complete development environment    |
| **5-6**   | K8s Fundamentals | Production deployment गर्न सक्ने    |
| **7-8**   | Configuration    | Secrets र configs manage गर्न सक्ने |
| **9-10**  | CI/CD Pipeline   | Automated deployment pipeline       |
| **11-12** | Cloud Production | AWS EKS मा deploy गर्न सक्ने        |
| **13-15** | Monitoring       | Complete observability setup        |

---

## 🚀 **Practical Commands तपाईंले daily use गर्ने:**

### **Docker Commands:**

```bash
# Spring Boot image build
docker build -t my-spring-app .

# Run with database
docker run -d --name postgres -e POSTGRES_PASSWORD=password postgres:15
docker run -p 8080:8080 --link postgres my-spring-app

# Docker Compose
docker-compose up -d
docker-compose logs backend
docker-compose exec backend bash
```

### **Kubernetes Commands:**

```bash
# Deploy Spring Boot
kubectl apply -f spring-boot-deployment.yaml

# Check pods
kubectl get pods -l app=spring-boot-api

# Check logs
kubectl logs -f deployment/spring-boot-api

# Port forward for testing
kubectl port-forward svc/spring-boot-service 8080:8080

# Scale application
kubectl scale deployment spring-boot-api --replicas=5
```

### **Maven/Gradle Integration:**

```bash
# Build with Docker
mvn spring-boot:build-image -Dspring-boot.build-image.imageName=my-app

# Run tests in container
docker run --rm my-app mvn test

# Multi-stage build
docker build --target test .
docker build --target production .
```

---

## 📚 **तपाईंको Background अनुसार Module Priority:**

| Priority        | Module                   | Java Focus                   | React Focus              | Timeline   |
| --------------- | ------------------------ | ---------------------------- | ------------------------ | ---------- |
| **🔥 High**     | 01-Docker-Fundamentals   | Spring Boot containerization | React build optimization | Week 1     |
| **🔥 High**     | 05-Docker-Compose        | Backend + Frontend + DB      | Development environment  | Week 2-3   |
| **🔥 High**     | 08-Kubernetes-Platform   | Microservices deployment     | Static file serving      | Week 4-6   |
| **⚡ Medium**   | 07-Production-Deployment | Maven/Gradle CI/CD           | npm/yarn workflows       | Week 7-9   |
| **⚡ Medium**   | Production-Guide         | Spring Boot monitoring       | React performance        | Week 10-12 |
| **💡 Advanced** | Advanced-Topics          | Enterprise patterns          | Micro-frontends          | Week 13-15 |

---

## 🎉 **Final Outcome - 3 महिना पछि तपाईं:**

✅ **Spring Boot applications efficiently containerize गर्न सक्नुहुन्छ**  
✅ **React frontend को साथ complete full-stack setup**  
✅ **Kubernetes मा production-grade deployment**  
✅ **CI/CD pipeline आफैं setup गर्न सक्नुहुन्छ**  
✅ **AWS EKS मा enterprise applications deploy गर्न सक्नुहुन्छ**  
✅ **Monitoring र observability implement गर्न सक्नुहुन्छ**

**तपाईंको Java + React background perfectly leveraged! 🚀☕⚛️**

कुन project देखि start गर्ने? ecommerce-microservice recommended छ! 🛒✨
