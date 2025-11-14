# Week 10: CI/CD Pipeline for Java 🚀☕

> **Goal:** Automate complete build, test, and deployment pipeline  
> **Duration:** 5-7 days  
> **Prerequisites:** Week 1-9 completion

## 🎯 **Learning Objectives**

- ✅ GitHub Actions for Java
- ✅ Maven/Gradle automation
- ✅ Docker image building & pushing
- ✅ Automated testing & quality gates
- ✅ Security scanning integration

## 🏗️ **Complete CI/CD Pipeline**

### **GitHub Actions Workflow:**
```yaml
name: Java CI/CD Pipeline

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v4
    
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
        
    - name: Cache Maven dependencies
      uses: actions/cache@v3
      with:
        path: ~/.m2
        key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}
        
    - name: Run tests
      run: mvn clean test
      
    - name: Generate coverage report
      run: mvn jacoco:report
      
    - name: Upload coverage to Codecov
      uses: codecov/codecov-action@v3

  build-and-deploy:
    needs: test
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    
    steps:
    - uses: actions/checkout@v4
    
    - name: Build Docker image
      run: |
        docker build -t ${{ secrets.DOCKER_REGISTRY }}/java-app:${{ github.sha }} .
        docker push ${{ secrets.DOCKER_REGISTRY }}/java-app:${{ github.sha }}
        
    - name: Deploy to Kubernetes
      run: |
        kubectl set image deployment/java-app app=${{ secrets.DOCKER_REGISTRY }}/java-app:${{ github.sha }}
```

### **Quick Start:**
```bash
cd Week-10-CI-CD-Java-Pipeline/examples/pipeline-demo
# Setup GitHub repository and configure secrets
# Push code to trigger pipeline
```

## 📊 **Assessment:**
- [ ] CI/CD pipeline automated
- [ ] Tests running automatically
- [ ] Docker images building and pushing
- [ ] Deployment to Kubernetes working
