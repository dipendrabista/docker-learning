# Week 6: Java Microservices Architecture 🔗☕

> **Goal:** Design and implement microservices architecture with Spring Cloud  
> **Duration:** 5-7 days  
> **Prerequisites:** Week 1-5 completion, Microservices concepts

## 🎯 **Learning Objectives**

- ✅ Design microservices architecture patterns
- ✅ Implement Spring Cloud Gateway
- ✅ Set up service discovery & communication
- ✅ Handle distributed data management
- ✅ Implement event-driven architecture

## 🏗️ **Microservices Example**

### **Service Architecture:**
```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Gateway   │───▶│User Service │    │Order Service│
│  (Port 8080)│    │ (Port 8081) │    │ (Port 8082) │
└─────────────┘    └─────────────┘    └─────────────┘
       │                   │                   │
       ▼                   ▼                   ▼
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   Eureka    │    │ PostgreSQL  │    │ PostgreSQL  │
│   Server    │    │   (Users)   │    │  (Orders)   │
│ (Port 8761) │    └─────────────┘    └─────────────┘
└─────────────┘
```

### **Quick Start:**
```bash
# Clone and start microservices
cd Week-06-Java-Microservices/examples/microservices-demo
./start-microservices.sh

# Test services
curl http://localhost:8080/api/users
curl http://localhost:8080/api/orders
```

### **Key Components:**
- **Eureka Server:** Service discovery
- **API Gateway:** Request routing
- **User Service:** User management
- **Order Service:** Order processing
- **Config Server:** Centralized configuration

## 📊 **Assessment:**
- [ ] Microservices architecture implemented
- [ ] Service discovery working
- [ ] API Gateway routing configured
- [ ] Inter-service communication established
