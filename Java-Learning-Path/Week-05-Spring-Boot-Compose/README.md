# Week 5: Spring Boot Compose - Full-Stack Development 🍃🌐

> **Goal:** Build complete full-stack applications with Docker Compose  
> **Duration:** 5-7 days  
> **Prerequisites:** Week 1-4 completion, Basic React knowledge

## 🎯 **Learning Objectives**

By the end of this week, you'll be able to:
- ✅ Design full-stack architecture with Spring Boot + React
- ✅ Orchestrate multi-container applications
- ✅ Manage environment-specific configurations
- ✅ Implement development workflows
- ✅ Deploy production-ready stacks

---

## 📚 **Day-by-Day Learning Plan**

### **Day 1: Full-Stack Architecture Design**
- Application architecture planning
- Service separation strategies
- API design patterns
- Container orchestration planning

### **Day 2: Spring Boot + React Integration**
- Backend API development
- Frontend React application
- CORS configuration
- API integration patterns

### **Day 3: Multi-Container Orchestration**
- Docker Compose advanced features
- Service dependencies
- Network configuration
- Volume management

### **Day 4: Environment Management**
- Development vs production configs
- Environment variables
- Secrets management
- Configuration validation

### **Day 5: Development Workflows**
- Hot reload setup
- Debugging containers
- Testing strategies
- Development automation

### **Day 6-7: Production-Ready Stack**
- Production optimizations
- Load balancing
- Monitoring integration
- Deployment strategies

---

## 🛠️ **Project Structure**

```
📁 Week-05-Spring-Boot-Compose/
├── 📁 full-stack-ecommerce/          # Complete e-commerce example
│   ├── 📁 backend/                   # Spring Boot API
│   ├── 📁 frontend/                  # React application
│   ├── 📁 database/                  # Database configs
│   ├── 📁 nginx/                     # Load balancer
│   └── docker-compose.yml
├── 📁 chat-application/              # Real-time chat app
│   ├── 📁 backend/                   # Spring Boot + WebSocket
│   ├── 📁 frontend/                  # React + Socket.io
│   └── docker-compose.yml
├── 📁 monitoring-stack/              # Observability
│   ├── 📁 prometheus/
│   ├── 📁 grafana/
│   └── docker-compose.monitoring.yml
└── README.md
```

---

## 🏗️ **Complete E-commerce Example**

### **Backend Spring Boot API:**

#### **Product Entity:**
```java
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Product name is required")
    private String name;
    
    @NotBlank(message = "Description is required")
    private String description;
    
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal price;
    
    @Min(value = 0)
    private Integer stock;
    
    private String imageUrl;
    
    @Enumerated(EnumType.STRING)
    private ProductCategory category;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    // Getters, setters, constructors...
}

@Entity
@Table(name = "carts")
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    private String sessionId;
    
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;
    
    @Min(value = 1)
    private Integer quantity;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    // Getters, setters...
}
```

#### **REST Controllers:**
```java
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:3000")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @GetMapping
    public ResponseEntity<Page<Product>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ProductCategory category) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productService.getAllProducts(pageable, search, category);
        return ResponseEntity.ok(products);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        Product savedProduct = productService.saveProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, 
                                               @Valid @RequestBody Product product) {
        try {
            Product updatedProduct = productService.updateProduct(id, product);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "http://localhost:3000")
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    @GetMapping("/{sessionId}")
    public ResponseEntity<List<Cart>> getCart(@PathVariable String sessionId) {
        List<Cart> cartItems = cartService.getCartItems(sessionId);
        return ResponseEntity.ok(cartItems);
    }
    
    @PostMapping
    public ResponseEntity<Cart> addToCart(@Valid @RequestBody CartRequest request) {
        Cart cartItem = cartService.addToCart(request.getSessionId(), 
                                            request.getProductId(), 
                                            request.getQuantity());
        return ResponseEntity.status(HttpStatus.CREATED).body(cartItem);
    }
    
    @DeleteMapping("/{sessionId}/products/{productId}")
    public ResponseEntity<Void> removeFromCart(@PathVariable String sessionId,
                                             @PathVariable Long productId) {
        cartService.removeFromCart(sessionId, productId);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{sessionId}/total")
    public ResponseEntity<Map<String, Object>> getCartTotal(@PathVariable String sessionId) {
        BigDecimal total = cartService.getCartTotal(sessionId);
        int itemCount = cartService.getCartItemCount(sessionId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", total);
        response.put("itemCount", itemCount);
        
        return ResponseEntity.ok(response);
    }
}
```

### **Frontend React Application:**

#### **Product List Component:**
```jsx
// src/components/ProductList.jsx
import React, { useState, useEffect } from 'react';
import { Card, CardContent, CardMedia, Typography, Button, Grid, TextField, Select, MenuItem, Pagination } from '@mui/material';
import { ShoppingCart } from '@mui/icons-material';
import { getProducts, addToCart } from '../services/api';

const ProductList = ({ sessionId, onCartUpdate }) => {
    const [products, setProducts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [search, setSearch] = useState('');
    const [category, setCategory] = useState('');

    useEffect(() => {
        fetchProducts();
    }, [page, search, category]);

    const fetchProducts = async () => {
        try {
            setLoading(true);
            const response = await getProducts(page, 12, search, category);
            setProducts(response.data.content);
            setTotalPages(response.data.totalPages);
        } catch (error) {
            console.error('Error fetching products:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleAddToCart = async (productId) => {
        try {
            await addToCart(sessionId, productId, 1);
            onCartUpdate();
        } catch (error) {
            console.error('Error adding to cart:', error);
        }
    };

    return (
        <div>
            {/* Search and Filter Controls */}
            <div style={{ marginBottom: '20px', display: 'flex', gap: '10px' }}>
                <TextField
                    label="Search products..."
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    variant="outlined"
                    size="small"
                />
                <Select
                    value={category}
                    onChange={(e) => setCategory(e.target.value)}
                    displayEmpty
                    size="small"
                    style={{ minWidth: '150px' }}
                >
                    <MenuItem value="">All Categories</MenuItem>
                    <MenuItem value="ELECTRONICS">Electronics</MenuItem>
                    <MenuItem value="CLOTHING">Clothing</MenuItem>
                    <MenuItem value="BOOKS">Books</MenuItem>
                    <MenuItem value="HOME">Home & Garden</MenuItem>
                </Select>
            </div>

            {/* Product Grid */}
            <Grid container spacing={3}>
                {products.map((product) => (
                    <Grid item xs={12} sm={6} md={4} lg={3} key={product.id}>
                        <Card>
                            <CardMedia
                                component="img"
                                height="200"
                                image={product.imageUrl || '/api/placeholder/300/200'}
                                alt={product.name}
                            />
                            <CardContent>
                                <Typography variant="h6" component="h2" gutterBottom>
                                    {product.name}
                                </Typography>
                                <Typography variant="body2" color="text.secondary" paragraph>
                                    {product.description}
                                </Typography>
                                <Typography variant="h6" color="primary" gutterBottom>
                                    ${product.price}
                                </Typography>
                                <Typography variant="body2" color="text.secondary">
                                    Stock: {product.stock}
                                </Typography>
                                <Button
                                    variant="contained"
                                    color="primary"
                                    startIcon={<ShoppingCart />}
                                    onClick={() => handleAddToCart(product.id)}
                                    disabled={product.stock === 0}
                                    fullWidth
                                    style={{ marginTop: '10px' }}
                                >
                                    {product.stock === 0 ? 'Out of Stock' : 'Add to Cart'}
                                </Button>
                            </CardContent>
                        </Card>
                    </Grid>
                ))}
            </Grid>

            {/* Pagination */}
            <div style={{ display: 'flex', justifyContent: 'center', marginTop: '20px' }}>
                <Pagination
                    count={totalPages}
                    page={page + 1}
                    onChange={(event, value) => setPage(value - 1)}
                    color="primary"
                />
            </div>
        </div>
    );
};

export default ProductList;
```

#### **Shopping Cart Component:**
```jsx
// src/components/ShoppingCart.jsx
import React, { useState, useEffect } from 'react';
import { 
    Dialog, DialogTitle, DialogContent, DialogActions,
    List, ListItem, ListItemText, ListItemSecondaryAction,
    IconButton, Typography, Button, Divider
} from '@mui/material';
import { Delete, ShoppingCart } from '@mui/icons-material';
import { getCart, removeFromCart, getCartTotal } from '../services/api';

const ShoppingCart = ({ open, onClose, sessionId, onCartUpdate }) => {
    const [cartItems, setCartItems] = useState([]);
    const [cartTotal, setCartTotal] = useState({ total: 0, itemCount: 0 });

    useEffect(() => {
        if (open && sessionId) {
            fetchCart();
            fetchCartTotal();
        }
    }, [open, sessionId]);

    const fetchCart = async () => {
        try {
            const response = await getCart(sessionId);
            setCartItems(response.data);
        } catch (error) {
            console.error('Error fetching cart:', error);
        }
    };

    const fetchCartTotal = async () => {
        try {
            const response = await getCartTotal(sessionId);
            setCartTotal(response.data);
        } catch (error) {
            console.error('Error fetching cart total:', error);
        }
    };

    const handleRemoveItem = async (productId) => {
        try {
            await removeFromCart(sessionId, productId);
            fetchCart();
            fetchCartTotal();
            onCartUpdate();
        } catch (error) {
            console.error('Error removing from cart:', error);
        }
    };

    return (
        <Dialog open={open} onClose={onClose} maxWidth="md" fullWidth>
            <DialogTitle>
                <ShoppingCart /> Shopping Cart
            </DialogTitle>
            <DialogContent>
                {cartItems.length === 0 ? (
                    <Typography variant="body1" align="center" style={{ padding: '20px' }}>
                        Your cart is empty
                    </Typography>
                ) : (
                    <>
                        <List>
                            {cartItems.map((item) => (
                                <React.Fragment key={item.id}>
                                    <ListItem>
                                        <ListItemText
                                            primary={item.product.name}
                                            secondary={
                                                <span>
                                                    Quantity: {item.quantity} × ${item.product.price} = 
                                                    ${(item.quantity * item.product.price).toFixed(2)}
                                                </span>
                                            }
                                        />
                                        <ListItemSecondaryAction>
                                            <IconButton 
                                                edge="end" 
                                                onClick={() => handleRemoveItem(item.product.id)}
                                                color="error"
                                            >
                                                <Delete />
                                            </IconButton>
                                        </ListItemSecondaryAction>
                                    </ListItem>
                                    <Divider />
                                </React.Fragment>
                            ))}
                        </List>
                        <div style={{ marginTop: '20px', textAlign: 'right' }}>
                            <Typography variant="h6">
                                Total Items: {cartTotal.itemCount}
                            </Typography>
                            <Typography variant="h5" color="primary">
                                Total: ${cartTotal.total.toFixed(2)}
                            </Typography>
                        </div>
                    </>
                )}
            </DialogContent>
            <DialogActions>
                <Button onClick={onClose}>Close</Button>
                {cartItems.length > 0 && (
                    <Button variant="contained" color="primary">
                        Checkout
                    </Button>
                )}
            </DialogActions>
        </Dialog>
    );
};

export default ShoppingCart;
```

---

## 🐳 **Complete Docker Compose Setup**

### **Production Docker Compose:**
```yaml
version: '3.8'

services:
  # Spring Boot Backend
  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile.production
    environment:
      - SPRING_PROFILES_ACTIVE=production
      - DB_HOST=postgres
      - DB_PORT=5432
      - DB_NAME=ecommerce_db
      - DB_USERNAME=postgres
      - DB_PASSWORD=password
      - REDIS_HOST=redis
      - REDIS_PORT=6379
      - CORS_ALLOWED_ORIGINS=http://localhost
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_started
    networks:
      - app-network
    restart: unless-stopped

  # React Frontend
  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile.production
    depends_on:
      - backend
    networks:
      - app-network
    restart: unless-stopped

  # Nginx Load Balancer
  nginx:
    image: nginx:alpine
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
      - ./nginx/ssl:/etc/nginx/ssl
    depends_on:
      - backend
      - frontend
    networks:
      - app-network
    restart: unless-stopped

  # PostgreSQL Database
  postgres:
    image: postgres:15-alpine
    environment:
      - POSTGRES_DB=ecommerce_db
      - POSTGRES_USER=postgres
      - POSTGRES_PASSWORD=password
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./database/init.sql:/docker-entrypoint-initdb.d/init.sql
    networks:
      - app-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 10s
      timeout: 5s
      retries: 5
    restart: unless-stopped

  # Redis Cache
  redis:
    image: redis:7-alpine
    volumes:
      - redis_data:/data
    networks:
      - app-network
    command: redis-server --appendonly yes
    restart: unless-stopped

  # Monitoring
  prometheus:
    image: prom/prometheus:latest
    ports:
      - "9090:9090"
    volumes:
      - ./monitoring/prometheus.yml:/etc/prometheus/prometheus.yml
      - prometheus_data:/prometheus
    networks:
      - app-network
    restart: unless-stopped

  grafana:
    image: grafana/grafana:latest
    ports:
      - "3001:3000"
    environment:
      - GF_SECURITY_ADMIN_PASSWORD=admin
    volumes:
      - grafana_data:/var/lib/grafana
      - ./monitoring/grafana/dashboards:/etc/grafana/provisioning/dashboards
    networks:
      - app-network
    restart: unless-stopped

volumes:
  postgres_data:
  redis_data:
  prometheus_data:
  grafana_data:

networks:
  app-network:
    driver: bridge
```

---

## 🚀 **Quick Start Script**

### **start-fullstack.sh:**
```bash
#!/bin/bash

echo "🍃 Starting Full-Stack Spring Boot + React Application"

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

print_step() {
    echo -e "${BLUE}➤ $1${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

# Clean up
print_step "Cleaning up previous deployment..."
docker-compose down -v

# Build and start
print_step "Building and starting services..."
docker-compose up -d --build

# Wait for services
print_step "Waiting for services to be ready..."
for i in {1..60}; do
    if curl -f http://localhost/api/actuator/health > /dev/null 2>&1; then
        print_success "Backend is ready!"
        break
    fi
    echo -n "."
    sleep 2
done

for i in {1..30}; do
    if curl -f http://localhost > /dev/null 2>&1; then
        print_success "Frontend is ready!"
        break
    fi
    echo -n "."
    sleep 2
done

print_success "Full-stack application is running!"

echo ""
echo -e "${YELLOW}🌐 Available services:${NC}"
echo "Frontend:     http://localhost/"
echo "Backend API:  http://localhost/api/"
echo "Grafana:      http://localhost:3001/ (admin/admin)"
echo "Prometheus:   http://localhost:9090/"
echo ""
echo -e "${YELLOW}🧪 Test the application:${NC}"
echo "1. Open http://localhost/ in your browser"
echo "2. Browse products and add items to cart"
echo "3. View monitoring at http://localhost:3001/"
echo ""
echo -e "${YELLOW}🛠️ Management:${NC}"
echo "docker-compose logs -f backend"
echo "docker-compose logs -f frontend"
echo "docker-compose down"
```

---

## 📊 **Week 5 Assessment**

### **Knowledge Check:**
- [ ] Can design full-stack application architecture
- [ ] Understands Docker Compose orchestration
- [ ] Can manage environment configurations
- [ ] Knows development workflow optimization
- [ ] Can deploy production-ready stacks

### **Practical Skills:**
- [ ] Built complete e-commerce application
- [ ] Implemented React + Spring Boot integration
- [ ] Set up monitoring and observability
- [ ] Created production deployment pipeline
- [ ] Optimized development workflows

**Ready for Week 6? Let's explore microservices! 🚀**
