# 🚀 Quick Start Guide - Container Mastery Journey

**Get started with containers in 30 minutes!** This guide will take you from zero to running your first containerized application.

## 🎯 What We'll Accomplish

In the next 30 minutes, you'll:
- ✅ Install Docker and verify it works
- ✅ Run your first container
- ✅ Create a custom application image
- ✅ Set up data persistence
- ✅ Deploy a multi-container application

## 🏃‍♂️ Quick Setup (5 minutes)

### Step 1: Install Docker
```bash
# Windows/Mac: Download Docker Desktop
# https://www.docker.com/products/docker-desktop

# Linux (Ubuntu/Debian):
curl -fsSL https://get.docker.com -o get-docker.sh
sh get-docker.sh
sudo usermod -aG docker $USER
# Logout and login again

# Verify installation
docker --version
docker run hello-world
```

### Step 2: Verify Everything Works
```bash
# Should see Docker version
docker --version

# Should download and run successfully
docker run hello-world

# Should show no containers running
docker ps
```

**✅ If all commands work, you're ready to go!**

---

## 🐳 Your First Real Application (10 minutes)

Let's create and run a simple web application:

### Create the Application
```bash
# Create project directory
mkdir my-first-app && cd my-first-app

# Create a simple Node.js web server
cat > app.js << 'EOF'
const http = require('http');
const os = require('os');

const server = http.createServer((req, res) => {
  res.writeHead(200, { 'Content-Type': 'text/html' });
  res.end(`
    <h1>🎉 Hello from Docker!</h1>
    <p><strong>Container ID:</strong> ${os.hostname()}</p>
    <p><strong>Platform:</strong> ${os.platform()}</p>
    <p><strong>Time:</strong> ${new Date().toISOString()}</p>
    <hr>
    <p>Congratulations! Your first containerized app is running! 🚀</p>
  `);
});

server.listen(3000, () => {
  console.log('🚀 Server running on http://localhost:3000');
});
EOF

# Create package.json
cat > package.json << 'EOF'
{
  "name": "my-first-app",
  "version": "1.0.0",
  "main": "app.js",
  "scripts": {
    "start": "node app.js"
  }
}
EOF
```

### Create Docker Image
```bash
# Create Dockerfile
cat > Dockerfile << 'EOF'
# Use Node.js base image
FROM node:18-alpine

# Set working directory
WORKDIR /app

# Copy application files
COPY package.json app.js ./

# Expose port
EXPOSE 3000

# Start the application
CMD ["npm", "start"]
EOF

# Build the image
docker build -t my-first-app .

# Run the container
docker run -d -p 3000:3000 --name webapp my-first-app
```

### Test Your Application
```bash
# Check if container is running
docker ps

# View logs
docker logs webapp

# Test the application
curl http://localhost:3000
# Or open http://localhost:3000 in your browser

# See live logs
docker logs -f webapp
```

**🎉 Congratulations! You just containerized and deployed your first application!**

---

## 💾 Add Data Persistence (5 minutes)

Let's add a database with persistent storage:

```bash
# Run PostgreSQL with persistent data
docker run -d \
  --name database \
  -e POSTGRES_PASSWORD=mypassword \
  -e POSTGRES_DB=myapp \
  -v postgres-data:/var/lib/postgresql/data \
  -p 5432:5432 \
  postgres:15

# Verify database is running
docker ps

# Connect to database (optional)
docker exec -it database psql -U postgres -d myapp
# Type \q to exit
```

### Test Data Persistence
```bash
# Stop and remove database container
docker stop database
docker rm database

# Start new container with same volume
docker run -d \
  --name database-new \
  -e POSTGRES_PASSWORD=mypassword \
  -e POSTGRES_DB=myapp \
  -v postgres-data:/var/lib/postgresql/data \
  -p 5432:5432 \
  postgres:15

# Data is still there! 🎉
```

---

## 🏗️ Multi-Container Application (10 minutes)

Let's create a complete application stack with Docker Compose:

### Create Docker Compose Setup
```bash
# Create new project
mkdir fullstack-app && cd fullstack-app

# Create docker-compose.yml
cat > docker-compose.yml << 'EOF'
version: '3.8'

services:
  # Web application
  web:
    build: .
    ports:
      - "3000:3000"
    environment:
      - NODE_ENV=development
      - DATABASE_URL=postgresql://postgres:secret@db:5432/myapp
      - REDIS_URL=redis://cache:6379
    depends_on:
      - db
      - cache
    volumes:
      - .:/app
      - node_modules:/app/node_modules

  # Database
  db:
    image: postgres:15
    environment:
      - POSTGRES_PASSWORD=secret
      - POSTGRES_DB=myapp
    volumes:
      - postgres_data:/var/lib/postgresql/data
    ports:
      - "5432:5432"

  # Cache
  cache:
    image: redis:7-alpine
    ports:
      - "6379:6379"

volumes:
  postgres_data:
  node_modules:
EOF

# Create enhanced application
cat > app.js << 'EOF'
const express = require('express');
const { Client } = require('pg');
const redis = require('redis');

const app = express();
app.use(express.json());

// Database client
const db = new Client({
  connectionString: process.env.DATABASE_URL || 'postgresql://postgres:secret@localhost:5432/myapp'
});

// Redis client
const redisClient = redis.createClient({
  url: process.env.REDIS_URL || 'redis://localhost:6379'
});

// Initialize connections
async function init() {
  await db.connect();
  await redisClient.connect();
  
  // Create table if not exists
  await db.query(`
    CREATE TABLE IF NOT EXISTS visits (
      id SERIAL PRIMARY KEY,
      timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
      ip VARCHAR(45)
    )
  `);
}

app.get('/', async (req, res) => {
  try {
    // Get visit count from Redis
    const visits = await redisClient.incr('visits');
    
    // Store visit in database
    await db.query('INSERT INTO visits (ip) VALUES ($1)', [req.ip]);
    
    // Get recent visits from database
    const result = await db.query('SELECT COUNT(*) as total FROM visits');
    const totalVisits = result.rows[0].total;

    res.json({
      message: '🎉 Full-stack app running!',
      visits: parseInt(visits),
      totalDbRecords: parseInt(totalVisits),
      timestamp: new Date().toISOString(),
      services: {
        web: '✅ Running',
        database: '✅ Connected',
        cache: '✅ Connected'
      }
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

app.get('/health', (req, res) => {
  res.json({ status: 'healthy', timestamp: new Date().toISOString() });
});

const PORT = process.env.PORT || 3000;

init().then(() => {
  app.listen(PORT, () => {
    console.log(`🚀 Full-stack app running on port ${PORT}`);
  });
}).catch(console.error);
EOF

# Create package.json with dependencies
cat > package.json << 'EOF'
{
  "name": "fullstack-app",
  "version": "1.0.0",
  "main": "app.js",
  "scripts": {
    "start": "node app.js",
    "dev": "nodemon app.js"
  },
  "dependencies": {
    "express": "^4.18.2",
    "pg": "^8.11.0",
    "redis": "^4.6.7"
  },
  "devDependencies": {
    "nodemon": "^3.0.1"
  }
}
EOF

# Create Dockerfile
cat > Dockerfile << 'EOF'
FROM node:18-alpine

WORKDIR /app

# Copy package files first (for better caching)
COPY package*.json ./

# Install dependencies
RUN npm install

# Copy application code
COPY . .

EXPOSE 3000

CMD ["npm", "start"]
EOF
```

### Run the Full Stack
```bash
# Start all services
docker-compose up -d

# Check all services are running
docker-compose ps

# View logs from all services
docker-compose logs

# Test the application
curl http://localhost:3000

# Test multiple times to see visit counter
curl http://localhost:3000
curl http://localhost:3000
```

### Manage the Stack
```bash
# View logs of specific service
docker-compose logs web

# Scale the web service
docker-compose up -d --scale web=3

# Stop all services
docker-compose stop

# Remove everything
docker-compose down

# Remove with volumes (careful!)
docker-compose down -v
```

**🎉 You just deployed a full-stack application with database and cache!**

---

## 🧹 Cleanup (2 minutes)

```bash
# Stop and remove all containers
docker stop $(docker ps -aq)
docker rm $(docker ps -aq)

# Remove all images (optional)
docker rmi $(docker images -q)

# Remove all volumes (careful - deletes data!)
docker volume prune

# Remove all networks
docker network prune

# Complete cleanup
docker system prune -a
```

---

## 🎯 What You Just Accomplished

In 30 minutes, you:
- ✅ **Installed Docker** and verified it works
- ✅ **Created your first containerized app** with custom Dockerfile
- ✅ **Added data persistence** with volumes
- ✅ **Deployed a full-stack application** with database and cache
- ✅ **Learned essential Docker commands** for daily use

## 🚀 What's Next?

Now that you've got the basics down, here's your learning path:

### **Immediate Next Steps:**
1. **[01-Docker-Fundamentals](./01-Docker-Fundamentals/README.md)** - Deep dive into Docker concepts
2. **[02-Images-and-Registry](./02-Images-and-Registry/README.md)** - Master image creation and optimization

### **For Production Applications:**
3. **[05-Docker-Compose](./05-Docker-Compose/README.md)** - Advanced multi-container orchestration
4. **[08-Kubernetes-Platform](./08-Kubernetes-Platform/README.md)** - Scale to enterprise container orchestration

### **For Senior Developers:**
5. **[Production-Guide/](./Production-Guide/README.md)** - Enterprise-grade deployment
6. **[Advanced-Topics/](./Advanced-Topics/README.md)** - Microservices, security, platform engineering

## 📚 Essential Commands Reference

```bash
# Images
docker build -t myapp .          # Build image
docker images                    # List images
docker rmi myapp                 # Remove image

# Containers
docker run -d -p 3000:3000 myapp # Run container
docker ps                        # List running containers
docker stop myapp                # Stop container
docker rm myapp                  # Remove container

# Data
docker volume create mydata      # Create volume
docker run -v mydata:/data myapp # Use volume

# Multi-container
docker-compose up -d            # Start stack
docker-compose down             # Stop stack
docker-compose logs             # View logs
```

## 🎉 Congratulations!

You're now ready to containerize applications and deploy them anywhere! 

**Welcome to the world of containers! 🐳**

---

*Want to dive deeper? Check out our complete modules starting with [01-Docker-Fundamentals](./01-Docker-Fundamentals/README.md)*
