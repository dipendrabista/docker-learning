# Java Full-Stack Projects Collection 🚀☕⚛️

> **Spring Boot + React** practical examples for container mastery

## 🎯 **Project Structure**

```
📁 java-fullstack-projects/
├── 📁 01-simple-rest-api/           # Beginner: Basic Spring Boot API
├── 📁 02-fullstack-todo/            # Intermediate: Spring Boot + React
├── 📁 03-ecommerce-microservice/    # Advanced: Microservices architecture
├── 📁 04-realtime-chat/             # Expert: WebSocket + Real-time features
└── 📁 05-devops-dashboard/          # Production: Complete DevOps integration
```

---

## 🏗️ **Project 1: Simple REST API**
*Docker fundamentals को लागि*

### **Features:**
- Spring Boot 3.2 + Java 17
- REST API with CRUD operations
- H2 in-memory database
- Docker containerization
- Basic health checks

### **Learning Goals:**
- Dockerfile creation
- Spring Boot containerization
- Port mapping
- Environment variables

### **Quick Start:**
```bash
cd 01-simple-rest-api
docker build -t simple-rest-api .
docker run -p 8080:8080 simple-rest-api
```

---

## 🎨 **Project 2: Full-Stack Todo Application**
*Docker Compose को लागि*

### **Features:**
- **Backend:** Spring Boot + PostgreSQL + JPA
- **Frontend:** React + TypeScript + Material-UI
- **Database:** PostgreSQL with persistence
- **Docker Compose:** Multi-container setup

### **Learning Goals:**
- Multi-container applications
- Database integration
- Frontend-Backend communication
- Volume management

### **Architecture:**
```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   React     │───▶│ Spring Boot │───▶│ PostgreSQL  │
│  Frontend   │    │   Backend   │    │  Database   │
│   :3000     │    │    :8080    │    │    :5432    │
└─────────────┘    └─────────────┘    └─────────────┘
```

### **Quick Start:**
```bash
cd 02-fullstack-todo
docker-compose up -d
```

---

## 🛒 **Project 3: E-commerce Microservice**
*Kubernetes deployment को लागि*

### **Features:**
- **User Service:** Spring Boot + JPA + JWT
- **Product Service:** Spring Boot + MongoDB
- **Order Service:** Spring Boot + PostgreSQL
- **API Gateway:** Spring Cloud Gateway
- **Frontend:** React + Redux Toolkit
- **Message Queue:** RabbitMQ
- **Caching:** Redis

### **Learning Goals:**
- Microservices architecture
- Service-to-service communication
- API Gateway patterns
- Message queues
- Kubernetes deployment

### **Services:**
```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   React     │───▶│ API Gateway │───▶│User Service │
│  Frontend   │    │  (Gateway)  │    │   (Auth)    │
└─────────────┘    └─────────────┘    └─────────────┘
                           │
                           ├─────────────────────────┐
                           ▼                         ▼
                   ┌─────────────┐           ┌─────────────┐
                   │Product Svc  │           │Order Service│
                   │ (MongoDB)   │           │(PostgreSQL)│
                   └─────────────┘           └─────────────┘
```

### **Quick Start:**
```bash
cd 03-ecommerce-microservice
kubectl apply -f k8s/
```

---

## 💬 **Project 4: Real-time Chat Application**
*Advanced features को लागि*

### **Features:**
- **Backend:** Spring Boot + WebSocket + STOMP
- **Frontend:** React + Socket.io + Real-time UI
- **Authentication:** JWT + Spring Security
- **Session Storage:** Redis
- **File Upload:** MinIO/S3
- **Monitoring:** Prometheus + Grafana

### **Learning Goals:**
- Real-time communication
- WebSocket implementation
- Session management
- File handling
- Monitoring setup

### **Quick Start:**
```bash
cd 04-realtime-chat
docker-compose up -d
helm install chat-app ./helm-chart
```

---

## 📊 **Project 5: DevOps Dashboard**
*Production deployment को लागि*

### **Features:**
- **Backend:** Spring Boot + Actuator + Metrics
- **Frontend:** React + Admin Dashboard
- **CI/CD:** GitHub Actions + ArgoCD
- **Monitoring:** Prometheus + Grafana + AlertManager
- **Logging:** ELK Stack (Elasticsearch + Logstash + Kibana)
- **Security:** OAuth2 + RBAC

### **Learning Goals:**
- Complete CI/CD pipeline
- Monitoring & observability
- Security implementation
- GitOps deployment
- Production best practices

### **Quick Start:**
```bash
cd 05-devops-dashboard
./scripts/setup-production.sh
```

---

## 🎓 **Learning Progression:**

| Project | Difficulty | Duration | Key Skills |
|---------|------------|----------|------------|
| **01-simple-rest-api** | 🟢 Beginner | 2-3 days | Docker basics, Spring Boot |
| **02-fullstack-todo** | 🟡 Intermediate | 1 week | Docker Compose, Full-stack |
| **03-ecommerce-microservice** | 🟠 Advanced | 2-3 weeks | Kubernetes, Microservices |
| **04-realtime-chat** | 🔴 Expert | 2-3 weeks | Real-time, Advanced features |
| **05-devops-dashboard** | ⚫ Production | 3-4 weeks | Complete DevOps pipeline |

---

## 🛠️ **Technology Stack:**

### **Backend Technologies:**
- **Spring Boot 3.2** - Latest stable version
- **Java 17** - LTS version
- **Spring Data JPA** - Database abstraction
- **Spring Security** - Authentication/Authorization
- **Spring Cloud Gateway** - API Gateway
- **Maven/Gradle** - Build tools

### **Frontend Technologies:**
- **React 18** - Latest version with concurrent features
- **TypeScript** - Type safety
- **Material-UI / Ant Design** - UI components
- **Redux Toolkit** - State management
- **React Query** - Server state management

### **Database & Storage:**
- **PostgreSQL** - Primary relational database
- **MongoDB** - Document database
- **Redis** - Caching and sessions
- **H2** - Testing and development

### **DevOps & Infrastructure:**
- **Docker** - Containerization
- **Kubernetes** - Orchestration
- **Helm** - Package management
- **GitHub Actions** - CI/CD
- **ArgoCD** - GitOps deployment
- **Prometheus** - Monitoring
- **Grafana** - Visualization

---

## 🚀 **Getting Started:**

### **Prerequisites:**
```bash
# Required tools
- Docker Desktop
- Java 17+
- Node.js 18+
- kubectl
- Maven/Gradle
```

### **Clone और Setup:**
```bash
# Clone the repository
git clone https://github.com/your-username/container-mastery-guide.git
cd container-mastery-guide/examples/java-fullstack-projects

# Start with Project 1
cd 01-simple-rest-api
./run.sh
```

### **Development Environment:**
```bash
# Setup complete development environment
./scripts/setup-dev-environment.sh

# This will install:
# - Docker Desktop
# - Java 17 (SDKMAN)
# - Node.js 18 (NVM)
# - kubectl
# - helm
# - VSCode extensions
```

---

## 📚 **Documentation:**

Each project includes:
- **README.md** - Setup और usage instructions
- **ARCHITECTURE.md** - System design और patterns
- **DEPLOYMENT.md** - Kubernetes deployment guide
- **MONITORING.md** - Observability setup
- **TROUBLESHOOTING.md** - Common issues और solutions

---

## 🎯 **Success Metrics:**

After completing all projects, you'll be able to:

✅ **Build production-ready Spring Boot applications**  
✅ **Create React frontends with proper state management**  
✅ **Design microservices architectures**  
✅ **Implement CI/CD pipelines**  
✅ **Deploy to Kubernetes clusters**  
✅ **Setup monitoring और observability**  
✅ **Handle real-time features**  
✅ **Implement security best practices**

**Ready to become a Java Full-Stack Container Expert! 🚀☕⚛️**

---

## 🤝 **Contributing:**

प्रत्येक project मा improvements, bug fixes, या नया features add गर्न सक्नुहुन्छ।
Check `CONTRIBUTING.md` for guidelines.

## 📞 **Support:**

- **Issues:** GitHub Issues
- **Discussions:** GitHub Discussions  
- **Documentation:** Individual project READMEs
