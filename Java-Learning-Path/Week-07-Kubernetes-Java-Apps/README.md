# Week 7: Kubernetes for Java Applications ☸️☕

> **Goal:** Deploy Java applications on Kubernetes clusters  
> **Duration:** 5-7 days  
> **Prerequisites:** Week 1-6 completion, Basic Kubernetes knowledge

## 🎯 **Learning Objectives**

- ✅ Deploy Java apps on Kubernetes
- ✅ Configure Services & Ingress
- ✅ Manage ConfigMaps & Secrets
- ✅ Implement auto-scaling
- ✅ Set up persistent storage

## 🏗️ **Kubernetes Deployment Example**

### **Spring Boot Deployment:**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: spring-boot-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: spring-boot-app
  template:
    metadata:
      labels:
        app: spring-boot-app
    spec:
      containers:
      - name: app
        image: spring-boot-app:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "kubernetes"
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

### **Quick Start:**
```bash
# Deploy to Kubernetes
cd Week-07-Kubernetes-Java-Apps/examples/k8s-spring-boot
kubectl apply -f k8s/

# Check deployment
kubectl get pods
kubectl get services
```

### **Key Features:**
- **Deployments:** Stateless Java applications
- **Services:** Load balancing
- **ConfigMaps:** External configuration
- **Secrets:** Database credentials
- **HPA:** Auto-scaling based on CPU/memory

## 📊 **Assessment:**
- [ ] Java app deployed on Kubernetes
- [ ] Services and Ingress configured
- [ ] ConfigMaps and Secrets working
- [ ] Auto-scaling implemented
