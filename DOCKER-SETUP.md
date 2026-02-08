# Docker Setup – Interview Notes

This document explains how **Docker** and **Docker Compose** are used in the Car Service project to containerize and orchestrate the entire application stack. Use it to explain the Docker architecture in an interview.

---

## 1. Overview: What We Containerized

We containerized the **entire application stack**:
- **Frontend** (React) → served via Nginx
- **Backend** (Spring Boot) → Java 17 runtime
- **Database** (MySQL 8.0) → persistent data storage

**Why Docker?**
- **Consistency:** Same environment across dev, staging, and production
- **Isolation:** Each service runs in its own container, avoiding conflicts
- **Easy deployment:** One command (`docker-compose up`) starts everything
- **Dependency management:** MySQL is included, no need to install locally
- **Portability:** Works on any machine with Docker installed

---

## 2. Architecture: Multi-Container Setup

We use **Docker Compose** to orchestrate three services:

```
┌─────────────────────────────────────────────────┐
│  Docker Compose (docker-compose.yml)            │
├─────────────────────────────────────────────────┤
│                                                 │
│  ┌──────────────┐    ┌──────────────┐         │
│  │  Frontend   │───▶│   Backend     │         │
│  │  (Nginx)     │    │  (Spring Boot)│         │
│  │  Port 3000   │    │  Port 8080   │         │
│  └──────────────┘    └──────┬───────┘         │
│                              │                  │
│                              ▼                  │
│                       ┌──────────────┐         │
│                       │    MySQL     │         │
│                       │  Port 3307   │         │
│                       │  (internal)  │         │
│                       └──────────────┘         │
└─────────────────────────────────────────────────┘
```

---

## 3. Service Breakdown

### 3.1 MySQL Database (`db` service)

**Image:** `mysql:8.0` (official MySQL image)

**Configuration:**
- **Database:** `cdac`
- **User:** `cdac` / Password: `SleepTime00@`
- **Port mapping:** `3307:3306` (host:container) — accessible on host at port 3307
- **Volume:** `mysql_data` (persistent storage for data files)
- **Health check:** Uses `mysqladmin ping` to verify MySQL is ready before other services start
- **Command flags:** Sets authentication plugin and UTF-8 charset

**Why port 3307?** To avoid conflicts if MySQL is already running on the default port 3306.

**Key feature:** `depends_on` with `condition: service_healthy` ensures the backend waits for MySQL to be ready.

---

### 3.2 Backend Service (`backend`)

**Build:** Custom Dockerfile in `./car-service-backend`

**Multi-stage build:**
1. **Build stage:** Uses `eclipse-temurin:17-jdk` (OpenJDK 17)
   - Copies Maven wrapper and `pom.xml`
   - Downloads dependencies (cached layer)
   - Copies source code and builds JAR with `mvnw package`
2. **Runtime stage:** Uses `eclipse-temurin:17-jre` (smaller, no JDK)
   - Creates non-root user (`appuser`) for security
   - Copies the built JAR from the build stage
   - Runs `java -jar app.jar`

**Environment variables:**
- `SPRING_PROFILES_ACTIVE=docker` → uses `application-docker.properties`
- `DB_HOST=db` → connects to MySQL service by Docker Compose service name
- `DB_PORT=3306`, `DB_NAME=cdac`, `DB_USERNAME=cdac`, `DB_PASSWORD=...`

**Port:** `8080:8080` (exposed on host)

**Dependency:** Waits for `db` service to be healthy before starting.

---

### 3.3 Frontend Service (`frontend`)

**Build:** Custom Dockerfile in `./car-service-frontend`

**Multi-stage build:**
1. **Build stage:** Uses `node:20-alpine` (Node.js 20, Alpine Linux)
   - Copies `package.json` and installs dependencies
   - Copies source code
   - Sets `REACT_APP_API_URL` as build argument (baked into the build)
   - Runs `npm run build` to create production bundle
2. **Runtime stage:** Uses `nginx:alpine` (lightweight web server)
   - Removes default Nginx files
   - Copies built React app from `build/` directory
   - Copies custom `nginx.conf` for SPA routing

**Nginx configuration (`nginx.conf`):**
- **SPA routing:** `try_files $uri $uri/ /index.html` → all routes fallback to `index.html` (React Router)
- **Static asset caching:** JS/CSS/images cached for 1 year with `Cache-Control: public, immutable`

**Port:** `3000:80` (host port 3000 → container port 80)

**Build argument:** `REACT_APP_API_URL=http://localhost:8080` → frontend calls backend at this URL (from browser's perspective)

**Dependency:** Waits for `backend` to start (though not strictly required, ensures order).

---

## 4. Docker Compose Features Used

### 4.1 Service Discovery

- Services communicate using **service names** as hostnames (e.g., backend connects to `db`, not `localhost`).
- Docker Compose creates an internal network where services can reach each other by name.

### 4.2 Health Checks

- MySQL has a health check (`mysqladmin ping`).
- Backend uses `depends_on: condition: service_healthy` to wait for MySQL to be ready.

### 4.3 Volumes

- **Named volume:** `mysql_data` persists MySQL data across container restarts.
- If you remove containers, data remains (unless you use `docker-compose down -v`).

### 4.4 Environment Variables

- Passed via `environment:` in `docker-compose.yml`.
- Backend reads them via Spring's `${DB_HOST}` syntax in `application-docker.properties`.

---

## 5. Build Process

### 5.1 Backend Dockerfile

```dockerfile
# Build stage
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline -B  # Cache dependencies
COPY src ./src
RUN ./mvnw package -DskipTests -B     # Build JAR

# Runtime stage
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN groupadd appgroup && useradd -g appgroup appuser
USER appuser                          # Security: non-root
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Why multi-stage?**
- Final image is smaller (JRE only, no JDK, no Maven, no source code)
- Build tools stay in the build stage, not in production

**Security:** Runs as non-root user (`appuser`).

---

### 5.2 Frontend Dockerfile

```dockerfile
# Build stage
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
ARG REACT_APP_API_URL=http://localhost:8080
ENV REACT_APP_API_URL=$REACT_APP_API_URL
RUN npm run build

# Runtime stage
FROM nginx:alpine
WORKDIR /usr/share/nginx/html
RUN rm -rf ./*
COPY --from=build /app/build .
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

**Why Nginx?**
- Serves static files efficiently
- Handles SPA routing (all routes → `index.html`)
- Caches static assets
- Much smaller than Node.js runtime for serving static files

**Build-time env:** `REACT_APP_API_URL` is baked into the JavaScript bundle at build time (Create React App pattern).

---

## 6. Configuration Files

### 6.1 `application-docker.properties`

- **Profile:** Activated when `SPRING_PROFILES_ACTIVE=docker`
- **Database URL:** `jdbc:mysql://db:3306/cdac` (uses service name `db`)
- **Context path:** `/api` (all endpoints under `/api`)
- **Schema initialization:** Runs `schema.sql` and `data.sql` on startup

### 6.2 `nginx.conf`

- **SPA routing:** `try_files` ensures React Router works on refresh
- **Caching:** Static assets cached for performance

---

## 7. How to Run (Commands)

### Start everything:
```bash
docker-compose up -d
```

### View logs:
```bash
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f db
```

### Stop everything:
```bash
docker-compose down
```

### Rebuild after code changes:
```bash
docker-compose up -d --build
```

### Access:
- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/api
- MySQL: localhost:3307 (if needed for external tools)

---

## 8. Interview Talking Points

### Architecture decisions:

1. **Multi-stage builds:** Smaller production images, faster deployments
2. **Service discovery:** Services communicate by name (`db`, not IP)
3. **Health checks:** Ensures MySQL is ready before backend starts
4. **Non-root user:** Backend runs as `appuser` for security
5. **Nginx for frontend:** Efficient static file serving, SPA routing, caching
6. **Named volumes:** MySQL data persists across restarts

### Challenges solved:

1. **Port conflicts:** MySQL on 3307, backend on 8080, frontend on 3000
2. **Environment differences:** Same Docker image works everywhere
3. **Dependency management:** MySQL included, no local installation needed
4. **SPA routing:** Nginx config handles React Router routes

### Production considerations:

- **Environment variables:** Use `.env` file or Docker secrets for sensitive data
- **Image tags:** Use specific versions (e.g., `mysql:8.0`, not `mysql:latest`)
- **Resource limits:** Can add `mem_limit` and `cpus` in `docker-compose.yml`
- **Networks:** Can create custom networks for isolation
- **Health checks:** Already implemented for MySQL

---

## 9. Files Structure

```
CarService/
├── docker-compose.yml          # Orchestrates all services
├── car-service-backend/
│   ├── Dockerfile              # Backend multi-stage build
│   └── src/main/resources/
│       └── application-docker.properties  # Docker profile config
└── car-service-frontend/
    ├── Dockerfile              # Frontend multi-stage build
    └── nginx.conf              # Nginx config for SPA
```

---

## 10. Quick Summary (30-second answer)

*"We containerized the entire stack using Docker Compose: MySQL database, Spring Boot backend, and React frontend served via Nginx. Each service has its own Dockerfile with multi-stage builds for smaller images. The backend connects to MySQL using Docker's service discovery (hostname 'db'), and the frontend is built with the API URL baked in at build time. We use health checks to ensure MySQL is ready before the backend starts, and named volumes to persist database data. One command (`docker-compose up`) starts everything, making deployment consistent across environments."*
