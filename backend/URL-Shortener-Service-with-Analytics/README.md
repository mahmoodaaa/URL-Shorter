# 🔗 URL Shortener Service with Analytics

> A professional URL shortening service with detailed analytics tracking built with Spring Boot

## 📋 Table of Contents
- [Overview](#overview)
- [Features](#features)
- [Technologies](#technologies)
- [Project Structure](#project-structure)
- [Database Schema](#database-schema)
- [API Endpoints](#api-endpoints)
- [Setup Instructions](#setup-instructions)
- [Configuration](#configuration)
- [Usage Examples](#usage-examples)

---

## 🎯 Overview

This project is a comprehensive URL shortening service similar to bit.ly, with advanced analytics capabilities. Users can create shortened URLs and track detailed statistics about clicks including geographic location, device type, browser, and traffic sources.

### Key Highlights:
- ✅ **URL Shortening** with custom aliases support
- ✅ **JWT Authentication** for secure user management
- ✅ **Geographic Tracking** using GeoIP2 (MaxMind)
- ✅ **Device & Browser Detection** from User-Agent
- ✅ **Traffic Source Analysis** (referrers)
- ✅ **Time-based Analytics** (clicks by date/hour)
- ✅ **RESTful API** with Swagger documentation
- ✅ **Spring Security** with role-based access control

---

## ✨ Features

### Core Features
1. **URL Shortening**
   - Generate unique 7-character short codes
   - Custom aliases (e.g., `/my-custom-link`)
   - Optional expiration dates
   - URL validation and sanitization

2. **Analytics Tracking**
   - Click count
   - Geographic location (Country, City, Region)
   - Device type (Mobile, Tablet, Desktop)
   - Browser and Operating System
   - Referrer/Traffic source
   - Timestamp of each click
   - Click distribution by hour/date

3. **User Management**
   - User registration and login
   - JWT-based authentication
   - Secure password hashing (BCrypt)
   - User-specific URL management

4. **Dashboard Data**
   - Total clicks per URL
   - Geographic distribution charts
   - Device breakdown
   - Browser statistics
   - Traffic sources
   - Recent clicks history

---

## 🛠 Technologies

| Technology | Purpose |
|-----------|---------|
| **Spring Boot 3.3.5** | Backend framework |
| **Spring Security** | Authentication & Authorization |
| **Spring Data JPA** | Database ORM |
| **PostgreSQL** | Primary database |
| **JWT (JJWT)** | Token-based authentication |
| **GeoIP2 (MaxMind)** | Geographic location detection |
| **Lombok** | Reduce boilerplate code |
| **Swagger/OpenAPI** | API documentation |
| **Maven** | Dependency management |

---

## 📁 Project Structure

```
src/main/java/com/example/URL_Shortener_Service/with/Analytics/
├── config/                    # Configuration classes
│   ├── AppConfig.java        # General app configuration
│   ├── SecurityConfig.java   # Spring Security setup
│   ├── JwtProvider.java      # JWT token generation
│   ├── JwtTokenValidator.java # JWT validation filter
│   └── OpenApiConfig.java    # Swagger configuration
│
├── controller/               # REST Controllers
│   ├── AuthController.java  # Register/Login endpoints
│   ├── UrlController.java   # URL CRUD operations
│   ├── UrlAnalyticsController.java # Analytics endpoints
│   └── RedirectController.java     # Short URL redirect
│
├── model/
│   ├── entity/              # JPA Entities
│   │   ├── User.java
│   │   ├── Url.java
│   │   └── UrlAnalytics.java
│   ├── dto/
│   │   ├── request/         # Request DTOs
│   │   └── response/        # Response DTOs
│   ├── enums/               # Enumerations
│   │   ├── UserRole.java
│   │   └── DeviceType.java
│   └── mapper/              # Entity-DTO Mappers
│
├── repository/              # JPA Repositories
│   ├── UserRepository.java
│   ├── UrlRepository.java
│   └── UrlAnalyticsRepository.java
│
├── service/                 # Service Interfaces
│   ├── IAuthService.java
│   ├── IUrlService.java
│   ├── IUrlAnalyticsService.java
│   ├── GeoLocationService.java
│   ├── UserAgentParserService.java
│   └── impl/                # Service Implementations
│       ├── AuthServiceImpl.java
│       ├── UrlServiceImpl.java
│       └── UrlAnalyticsServiceImpl.java
│
└── exception/               # Custom Exceptions
    ├── GlobalExceptionHandler.java
    ├── ApiBaseException.java
    ├── ConflictException.java
    ├── RecordNotFoundExciption.java
    └── UnauthorizedException.java
```

---

## 🗄 Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'USER',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

### URLs Table
```sql
CREATE TABLE urls (
    id BIGSERIAL PRIMARY KEY,
    original_url VARCHAR(2048) NOT NULL,
    short_code VARCHAR(20) UNIQUE NOT NULL,
    custom_alias VARCHAR(100),
    title VARCHAR(500),
    user_id BIGINT NOT NULL REFERENCES users(id),
    click_count BIGINT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    expires_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_short_code ON urls(short_code);
CREATE INDEX idx_user_id ON urls(user_id);
```

### URL Analytics Table
```sql
CREATE TABLE url_analytics (
    id BIGSERIAL PRIMARY KEY,
    url_id BIGINT NOT NULL REFERENCES urls(id),
    ip_address VARCHAR(45) NOT NULL,
    country VARCHAR(100),
    city VARCHAR(100),
    region VARCHAR(50),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    user_agent VARCHAR(200),
    device_type VARCHAR(50),
    browser VARCHAR(100),
    operating_system VARCHAR(100),
    referrer VARCHAR(500),
    referrer_domain VARCHAR(100),
    clicked_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_url_id ON url_analytics(url_id);
CREATE INDEX idx_clicked_at ON url_analytics(clicked_at);
```

---

## 🚀 API Endpoints

### Authentication
```http
POST /api/auth/register     # Register new user
POST /api/auth/login        # User login
```

### URL Management (Requires Authentication)
```http
POST   /api/urls            # Create short URL
GET    /api/urls            # Get all user URLs
GET    /api/urls/{id}       # Get specific URL
DELETE /api/urls/{id}       # Delete/Deactivate URL
```

### Analytics (Requires Authentication)
```http
GET /api/analytics/urls/{id}  # Get analytics for URL
```

### Public Redirect
```http
GET /{shortCode}            # Redirect to original URL + track analytics
```

### API Documentation
```http
GET /swagger-ui.html        # Swagger UI
GET /v3/api-docs            # OpenAPI JSON
```

---

## ⚙️ Setup Instructions

### Prerequisites
- Java 17 or higher
- PostgreSQL 12 or higher
- Maven 3.6+
- GeoIP2 Database (GeoLite2-City.mmdb)

### Step 1: Clone Repository
```bash
git clone <repository-url>
cd URL-Shortener-Service-with-Analytics
```

### Step 2: Setup Database
```sql
CREATE DATABASE url_shortener_db;
CREATE USER postgres WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE url_shortener_db TO postgres;
```

### Step 3: Configure Application
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/url_shortener_db
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### Step 4: Download GeoIP Database
1. Go to [MaxMind](https://dev.maxmind.com/geoip/geolite2-free-geolocation-data)
2. Download `GeoLite2-City.mmdb`
3. Place it in: `src/main/resources/geoip/GeoLite2-City.mmdb`

### Step 5: Build and Run
```bash
mvn clean install
mvn spring-boot:run
```

The server will start on `http://localhost:8080`

---

## 🔧 Configuration

### application.properties
```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/url_shortener_db
spring.datasource.username=postgres
spring.datasource.password=your_password

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT
jwt.secret=UKe5wptm5diypt91i1wpsa42h6xSuperSecureKey!
jwt.expiration=86400000

# GeoIP
geoip.database.path=src/main/resources/geoip/GeoLite2-City.mmdb
# Enable external API fallback for private IPs (ip-api.com - free tier, 45 requests/minute)
geoip.use-external-api=true

# Base URL (change in production)
# Use your local IP address (e.g., 192.168.100.29) to access from other devices on the same network
app.base-url=http://192.168.100.29:8080
```

### ⚠️ Important: Geographic Location Detection

#### The Problem with Private IPs

When accessing the URL shortener from devices on the same local network (e.g., `192.168.x.x`, `10.x.x.x`), the system receives a **private IP address** instead of a public one. 

**Why this happens:**
- Private IPs (like `192.168.100.30`) are internal network addresses
- External GeoIP services (like `ip-api.com`) **cannot determine the geographic location** of private IPs
- The system will show "Local" as the location for private IPs

**What you'll see:**
- Country: `Local`
- City: `Local`
- Region: `Local`

#### Solutions

**Option 1: Use ngrok (Recommended for Testing)**

ngrok creates a public tunnel to your local server, allowing you to test with real public IPs:

1. **Install ngrok:**
   ```bash
   # Download from https://ngrok.com/download
   # Or use package manager
   ```

2. **Start ngrok tunnel:**
   ```bash
   ngrok http 8080
   ```

3. **Update configuration:**
   ```properties
   app.base-url=https://your-ngrok-url.ngrok.io
   ```

4. **Access your short URLs through the ngrok URL** - now you'll get real geographic locations!

**Option 2: Deploy to a Public Server**

Deploy your application to a cloud provider (AWS, Heroku, DigitalOcean, etc.) where it will receive public IPs.

**Option 3: Test from Different Networks**

Access your short URLs from:
- Mobile data (4G/5G) instead of WiFi
- Different networks (coffee shop, friend's house, etc.)

#### How It Works

The system uses a **two-tier approach**:

1. **GeoIP2 Database (MaxMind):** 
   - Works for **public IPs only**
   - Fast, local database lookup
   - No external API calls needed

2. **External API Fallback (ip-api.com):**
   - Used when GeoIP2 database fails or for private IPs
   - **Note:** Cannot determine location for private IPs
   - Free tier: 45 requests/minute

#### Configuration

```properties
# Enable/disable external API fallback
geoip.use-external-api=true

# GeoIP database path
geoip.database.path=src/main/resources/geoip/GeoLite2-City.mmdb
```

#### Logging

The system logs detailed information about IP detection:
- `INFO`: IP address being processed
- `INFO`: Whether it's a private IP
- `INFO`: Which method was used (GeoIP2 or External API)
- `WARN`: If location cannot be determined

Check your logs to see what's happening:
```bash
# Look for lines like:
# "Getting location for IP: 192.168.100.30"
# "Private IP detected: 192.168.100.30. Will try external API if enabled."
# "External API could not determine location for private IP: 192.168.100.30"
```

---

## 📖 Usage Examples

### 1. Register User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Mahmoud Ahmad",
    "email": "mahmoud@example.com",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "fullName": "Mahmoud Ahmad",
    "email": "mahmoud@example.com",
    "role": "USER"
  }
}
```

### 2. Create Short URL
```bash
curl -X POST http://localhost:8080/api/urls \
  -H "Authorization: Bearer <your-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "originalUrl": "https://www.example.com/very/long/url/path",
    "customAlias": "my-link",
    "title": "My Example Link",
    "expirationDays": 30
  }'
```

**Response:**
```json
{
  "id": 1,
  "originalUrl": "https://www.example.com/very/long/url/path",
  "shortCode": "my-link",
  "shortUrl": "http://localhost:8080/my-link",
  "title": "My Example Link",
  "clickCount": 0,
  "isActive": true,
  "createdAt": "2025-11-25T10:00:00"
}
```

### 3. Access Short URL
```bash
curl -L http://localhost:8080/my-link
```
This redirects to the original URL and tracks analytics.

### 4. Get Analytics
```bash
curl -X GET http://localhost:8080/api/analytics/urls/1 \
  -H "Authorization: Bearer <your-token>"
```

**Response:**
```json
{
  "urlId": 1,
  "shortCode": "my-link",
  "totalClicks": 150,
  "clicksByCountry": {
    "United States": 80,
    "United Kingdom": 40,
    "Germany": 30
  },
  "clicksByDevice": {
    "MOBILE": 90,
    "DESKTOP": 50,
    "TABLET": 10
  },
  "clicksByBrowser": {
    "Chrome": 100,
    "Firefox": 30,
    "Safari": 20
  },
  "recentClicks": [...]
}
```

---

##  Analytics Features Explained

### Geographic Tracking
Uses MaxMind GeoIP2 to detect:
- Country
- City  
- Region/State
- Latitude/Longitude

### Device Detection
Parses User-Agent to identify:
- Device Type (Mobile/Tablet/Desktop)
- Browser (Chrome, Firefox, Safari, Edge, etc.)
- Operating System (Windows, MacOS, Linux, Android, iOS)

### Traffic Sources
Tracks referrers to identify where clicks came from:
- Direct (no referrer)
- Social Media (Facebook, Twitter, etc.)
- Search Engines (Google, Bing)
- Other websites

---

## 🔒 Security Features

1. **JWT Authentication**: Stateless token-based auth
2. **Password Encryption**: BCrypt hashing
3. **Role-Based Access Control**: USER and ADMIN roles
4. **CORS Configuration**: Configured for frontend integration
5. **Input Validation**: Bean Validation on all inputs
6. **SQL Injection Protection**: JPA parameterized queries

---

## 📝 License

This project is created for educational purposes.

---

## 👨‍💻 Developer

**Mahmoud Ahmad**

For questions or support, please contact the development team.

---

## 🎓 Learning Objectives

This project demonstrates:
- ✅ Spring Boot REST API development
- ✅ JWT Authentication implementation
- ✅ Spring Security configuration
- ✅ JPA/Hibernate ORM
- ✅ Service layer patterns (Interface + Implementation)
- ✅ DTO pattern with Mappers
- ✅ Exception handling
- ✅ Geographic data processing
- ✅ Analytics aggregation
- ✅ API documentation with Swagger

---

**Happy Coding! 🚀**

