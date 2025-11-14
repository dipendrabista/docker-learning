# 🐳 Docker Learning Journey

Complete Docker tutorial series from basics to advanced concepts with hands-on examples.

## 📚 Course Structure

| Module                       | Topic                            | Concepts Covered                             |
| ---------------------------- | -------------------------------- | -------------------------------------------- |
| **01-Docker-Fundamentals**   | Container Basics & Installation  | Docker Setup, Basic Commands, Hello World    |
| **02-Images-and-Registry**   | Images & Dockerfile Mastery      | Custom Images, Multi-stage Builds, Registry  |
| **03-Container-Operations**  | Container Lifecycle Management   | Port Mapping, Volumes, Environment Variables |
| **04-Docker-Networking**     | Container Communication          | Networks, Service Discovery, Load Balancing  |
| **05-Docker-Compose**        | Multi-Container Orchestration    | YAML Configuration, Service Dependencies     |
| **06-Data-Management**       | Persistent Storage Solutions     | Volumes, Bind Mounts, Backup Strategies      |
| **07-Production-Deployment** | Enterprise Ready Containers      | Security, Monitoring, CI/CD Integration      |
| **08-Kubernetes-Platform**   | Container Orchestration at Scale | Pods, Services, Deployments, Auto-scaling    |

## 🎯 Learning Objectives

- Understand containerization concepts
- Master Docker CLI commands
- Build and deploy applications
- Implement best practices
- Deploy production-ready containers

## 🚀 Quick Start

**New to containers?** Choose your learning path:

### 🏃‍♂️ **30-Minute Quick Start**

👉 **[QUICK-START.md](./QUICK-START.md)** - Zero to containerized app in 30 minutes!

### 🎯 **Interactive Learning**

```bash
chmod +x scripts/*.sh
./scripts/quick-start.sh
```

### 📚 **Complete Course**

1. **Install Docker Desktop**
2. **Clone this repository**
3. **Follow module-by-module tutorials**
4. **Practice with provided examples**

### Option 3: Try Examples

```bash
# Hello World
cd examples/hello-world
docker build -t hello-world .
docker run --rm hello-world

# Web Application
cd examples/web-app
docker build -t web-app .
docker run -p 3000:3000 web-app

# Full Stack Application
cd examples/docker-compose-stack
docker compose up -d
```

## 📁 Repository Structure

```
Docker-learning/
├── README.md                   # This file
├── CONTRIBUTING.md             # Contribution guidelines
├── .gitignore                  # Git ignore rules
├── 01-Docker-Fundamentals/     # Container basics & installation
├── 02-Images-and-Registry/     # Images & Dockerfile mastery
├── 03-Container-Operations/    # Container lifecycle management
├── 04-Docker-Networking/       # Container communication
├── 05-Docker-Compose/          # Multi-container orchestration
├── 06-Data-Management/         # Persistent storage solutions
├── 07-Production-Deployment/   # Enterprise ready containers
├── 08-Kubernetes-Platform/     # Container orchestration at scale
├── examples/
│   ├── hello-world/            # Simple container
│   ├── web-app/                # Node.js application
│   ├── docker-compose-stack/   # Full-stack application
│   └── kubernetes-examples/    # Kubernetes manifests
├── Production-Guide/           # Enterprise production setup
│   ├── 01-foundation/          # Security & cluster setup
│   ├── 02-orchestration/       # Advanced deployments
│   ├── 04-monitoring/          # Observability stack
│   ├── 05-cicd/               # GitOps & automation
│   ├── 06-optimization/        # Performance tuning
│   └── setup-production.sh    # Complete automation
├── Advanced-Topics/            # Senior developer concepts
│   ├── README.md              # Architecture patterns
│   └── platform-engineering/  # Developer platforms
└── scripts/
    ├── quick-start.sh          # Interactive tutorial
    ├── build-all.sh            # Build all examples
    └── cleanup.sh              # Clean Docker resources
```

## 🏃‍♂️ Hands-on Examples

### 1. Hello World Container

- Basic Dockerfile
- Simple Alpine-based container
- Health checks
- Clean container practices

### 2. Node.js Web Application

- Multi-stage builds
- Production optimization
- Security best practices
- Health monitoring

### 3. Full-Stack Application

- **Frontend**: React application
- **Backend**: Node.js + Express API
- **Database**: PostgreSQL with persistence
- **Cache**: Redis for performance
- **Proxy**: Nginx reverse proxy
- **Admin**: Database management interface

## 🛠️ Utility Scripts

### Build All Examples

```bash
./scripts/build-all.sh
```

### Interactive Quick Start

```bash
./scripts/quick-start.sh
```

### Clean Up Resources

```bash
./scripts/cleanup.sh
```

## 📖 Prerequisites

- Basic command line knowledge
- Understanding of applications and servers
- Text editor (VS Code recommended)
- Docker Desktop installed

## 🎓 Learning Path

### Beginner (Days 1-3)

1. **Start with Day-1** - Learn Docker basics
2. **Practice examples** - Run hello-world and web-app
3. **Understand containers** - vs VMs, isolation, images

### Intermediate (Days 4-5)

1. **Master networking** - Container communication
2. **Learn Compose** - Multi-container applications
3. **Build full-stack** - Complete application deployment

### Advanced (Days 6-8)

1. **Data management** - Persistence, backups, migration
2. **Production deployment** - Security, monitoring, CI/CD
3. **Container orchestration** - Kubernetes, scaling, automation

### Enterprise & Senior Level

1. **Production Guide** - Enterprise-grade setup with latest versions
2. **Advanced Topics** - Microservices, event-driven architecture, chaos engineering
3. **Platform Engineering** - Developer experience, self-service platforms

## 🔧 Development Workflow

### 1. Learn Concepts

```bash
# Read day-specific documentation
cat Day-1/readme.md
```

### 2. Practice Examples

```bash
# Try hands-on examples
cd examples/hello-world
docker build -t test .
docker run --rm test
```

### 3. Complete Exercises

- Follow exercise sections in each day
- Build your own variations
- Experiment with configurations

### 4. Build Projects

- Create your own Dockerfiles
- Design multi-container applications
- Implement production workflows

## 🌟 Key Features

### ✅ **Progressive Learning**

- Beginner to advanced concepts
- Step-by-step tutorials
- Real-world examples

### ✅ **Hands-on Practice**

- Executable examples
- Interactive scripts
- Complete applications

### ✅ **Production Ready**

- Security best practices
- Performance optimization
- Deployment strategies

### ✅ **Community Driven**

- Open source contributions
- Regular updates
- Issue tracking and resolution

## 🤝 Contributing

We welcome contributions! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

### Ways to Contribute:

- Add new examples or tutorials
- Fix bugs or improve documentation
- Share your Docker projects
- Help others in discussions

## 🐛 Troubleshooting

### Common Issues:

**Docker not running:**

```bash
# Check Docker status
docker version
docker info
```

**Port conflicts:**

```bash
# Use different ports
docker run -p 8080:3000 my-app
```

**Permission issues:**

```bash
# Add user to docker group (Linux)
sudo usermod -aG docker $USER
```

**Out of disk space:**

```bash
# Clean up Docker resources
docker system prune -a
```

## 📊 Learning Progress

Track your progress:

- [ ] 01: Docker Fundamentals - Container Basics & Installation
- [ ] 02: Images & Registry - Dockerfile Mastery & Multi-stage Builds
- [ ] 03: Container Operations - Lifecycle Management & Best Practices
- [ ] 04: Docker Networking - Container Communication & Service Discovery
- [ ] 05: Docker Compose - Multi-Container Orchestration
- [ ] 06: Data Management - Persistent Storage & Backup Strategies
- [ ] 07: Production Deployment - Enterprise Security & Monitoring
- [ ] 08: Kubernetes Platform - Container Orchestration at Scale
- [ ] Production Guide: Enterprise Setup
- [ ] Advanced Topics: Senior Concepts
- [ ] Platform Engineering: Developer Experience
- [ ] Complete all examples
- [ ] Build your own project

## 🔗 Additional Resources

### Official Documentation

- [Docker Documentation](https://docs.docker.com/)
- [Docker Hub](https://hub.docker.com/)
- [Docker Compose](https://docs.docker.com/compose/)

### Best Practices

- [Dockerfile Best Practices](https://docs.docker.com/develop/dev-best-practices/)
- [Security Guidelines](https://docs.docker.com/engine/security/)
- [Production Deployment](https://docs.docker.com/engine/swarm/)

### Community

- [Docker Community](https://www.docker.com/community)
- [Stack Overflow](https://stackoverflow.com/questions/tagged/docker)
- [Reddit r/docker](https://reddit.com/r/docker)

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🎉 Acknowledgments

- Docker community for excellent documentation
- Contributors who help improve this learning resource
- Everyone who shares their Docker knowledge

---

**Happy Learning! 🐳🚀**

Start your Docker journey today with Day-1 or try the quick-start script!
