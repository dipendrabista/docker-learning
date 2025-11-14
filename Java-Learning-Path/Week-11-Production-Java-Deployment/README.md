# Week 11: Production Java Deployment 🏭☕

> **Goal:** Deploy enterprise Java applications to production  
> **Duration:** 5-7 days  
> **Prerequisites:** Week 1-10 completion

## 🎯 **Learning Objectives**

- ✅ AWS EKS cluster setup
- ✅ RDS integration
- ✅ Load balancers & networking
- ✅ Secrets management
- ✅ Blue-Green deployments

## 🏗️ **Production Architecture**

### **EKS Cluster Setup:**
```yaml
# eks-cluster.yaml
apiVersion: eksctl.io/v1alpha5
kind: ClusterConfig

metadata:
  name: java-production-cluster
  region: us-west-2
  version: "1.28"

managedNodeGroups:
  - name: java-workers
    instanceType: m5.large
    desiredCapacity: 3
    minSize: 1
    maxSize: 10
    
addons:
- name: aws-load-balancer-controller
- name: cluster-autoscaler
```

### **Production Deployment:**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: java-app-production
spec:
  replicas: 5
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxSurge: 2
      maxUnavailable: 1
  template:
    spec:
      containers:
      - name: app
        image: java-app:production
        resources:
          requests:
            memory: "512Mi"
            cpu: "500m"
          limits:
            memory: "1Gi"
            cpu: "1000m"
        env:
        - name: DB_HOST
          valueFrom:
            secretKeyRef:
              name: db-credentials
              key: host
```

### **Quick Start:**
```bash
cd Week-11-Production-Java-Deployment/examples/aws-deployment
./setup-production.sh
```

## 📊 **Assessment:**
- [ ] EKS cluster deployed
- [ ] RDS database integrated
- [ ] Load balancer configured
- [ ] Production monitoring active
