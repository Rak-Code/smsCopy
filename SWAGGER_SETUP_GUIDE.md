# E-School Management System - Swagger/OpenAPI Documentation Setup

## 📋 Overview

This document provides comprehensive information about the Swagger/OpenAPI documentation implementation for the E-School Management System backend API.

## 🏗️ Architecture & Configuration

### Module-wise API Organization

The API documentation is organized into the following functional modules:

#### 1. **Authentication Module**
- **Purpose**: User authentication, registration, and JWT token management
- **Features**: Login, Registration, Token validation
- **Security**: BCrypt password hashing, JWT token generation
- **Access**: Public endpoints for login/register, Protected for token operations

#### 2. **Platform Administration Module**
- **Purpose**: Platform administrator management and system-wide operations
- **Features**: Admin CRUD operations, Profile management, Role assignment
- **Access**: Super Admin and Platform Admin roles required
- **Security**: Role-based access control with method-level security

#### 3. **School Management Module**
- **Purpose**: Complete lifecycle management of educational institutions
- **Features**: School CRUD, Status management, Geographic filtering, Search capabilities
- **Access**: 
  - Create/Read/Update: Super Admin and Platform Admin
  - Delete: Super Admin only
- **Data**: Comprehensive school information, contact details, subscription integration

#### 4. **User Management Module**
- **Purpose**: Centralized user account management across the platform
- **Features**: User lifecycle, Profile management, Role assignment, Activity monitoring
- **User Types**: Super Admin, Platform Admin, School Admin, End Users
- **Security**: Secure password management, Account controls, Audit trails

#### 5. **System Configuration Module**
- **Purpose**: Platform-wide configuration and settings management
- **Features**: Application settings, System parameters, Integration settings
- **Access**: Super Administrators only
- **Areas**: Database, Authentication, Notifications, API limits, Monitoring

#### 6. **System Health Module**
- **Purpose**: System monitoring, health checks, and testing endpoints
- **Features**: Health monitoring, Database connectivity, API validation, Performance metrics
- **Endpoints**: Health checks, Test endpoints, Real-time metrics

## 🔧 Technical Configuration

### Dependencies
```xml
<!-- SpringDoc OpenAPI for Swagger UI -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.2.0</version>
</dependency>
```

### Configuration Files

#### SwaggerConfig.java
- **Location**: `src/main/java/com/laitusneo/eschool/config/SwaggerConfig.java`
- **Purpose**: Comprehensive OpenAPI configuration with module organization
- **Features**:
  - JWT Bearer Authentication setup
  - Multi-environment server configuration
  - Detailed API information and descriptions
  - Module-wise tag organization
  - Professional contact and license information

#### SecurityConfig.java Updates
- **Purpose**: Allow public access to Swagger endpoints
- **Endpoints Whitelisted**:
  - `/v3/api-docs/**`
  - `/swagger-ui/**`
  - `/swagger-ui.html`
  - `/swagger-resources/**`
  - `/webjars/**`

#### Application Properties
```properties
# SpringDoc OpenAPI Configuration
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.try-it-out-enabled=true
springdoc.swagger-ui.operations-sorter=method
springdoc.swagger-ui.tags-sorter=alpha
springdoc.swagger-ui.filter=true
springdoc.swagger-ui.display-request-duration=true
springdoc.swagger-ui.display-operation-id=false
springdoc.swagger-ui.show-extensions=true
springdoc.swagger-ui.show-common-extensions=true
springdoc.show-actuator=false
springdoc.writer-with-default-pretty-printer=true
springdoc.model-and-view-allowed=true
```

## 🌐 Access Information

### Swagger UI URLs
- **Development**: http://localhost:8081/swagger-ui.html
- **API Docs JSON**: http://localhost:8081/v3/api-docs
- **API Docs YAML**: http://localhost:8081/v3/api-docs.yaml

### Server Environments
1. **Development (Local)**: http://localhost:8081
2. **Development (Cloud)**: https://api-dev.eschool.laitusneo.com
3. **Staging**: https://api-staging.eschool.laitusneo.com
4. **Production**: https://api.eschool.laitusneo.com

## 🔐 Authentication Setup

### JWT Bearer Token Authentication
1. **Obtain Token**: Use `/api/auth/login` endpoint
2. **Token Format**: `Bearer <your-jwt-token>`
3. **Header**: `Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`

### Swagger UI Authentication
1. Access Swagger UI
2. Click the **"Authorize"** button (🔒)
3. Enter: `Bearer <your-jwt-token>`
4. Click **"Authorize"**
5. Test protected endpoints

## 📊 API Documentation Features

### Professional Information
- **Title**: E-School Management System API
- **Version**: 1.0.0
- **Description**: Comprehensive REST API documentation with module organization
- **Contact**: LaitusNeo Development Team
- **License**: Apache License 2.0

### Advanced Features
- **Interactive Testing**: Test APIs directly from Swagger UI
- **Module Organization**: APIs grouped by functional modules
- **Security Integration**: JWT authentication pre-configured
- **Multi-Environment**: Support for different deployment environments
- **Comprehensive Descriptions**: Detailed module and feature explanations
- **Response Examples**: Sample request/response data
- **Error Documentation**: Common error scenarios and responses

### UI Enhancements
- **Alphabetical Tag Sorting**: Modules sorted alphabetically
- **Method Sorting**: Operations sorted by HTTP method
- **Search and Filter**: Built-in search capabilities
- **Request Duration Display**: Performance monitoring
- **Try It Out**: Interactive API testing
- **Pretty Printing**: Formatted JSON responses

## 🚀 Usage Guidelines

### Development Workflow
1. **Start Application**: Run Spring Boot application
2. **Access Documentation**: Open http://localhost:8081/swagger-ui.html
3. **Authenticate**: Use login endpoint to get JWT token
4. **Explore APIs**: Navigate through module-wise organized endpoints
5. **Test Operations**: Use "Try it out" feature for testing

### Postman Integration
You can export the OpenAPI specification for Postman:
1. Access: http://localhost:8081/v3/api-docs
2. Copy JSON response
3. Import into Postman collection

### Best Practices
- Always authenticate before testing protected endpoints
- Use module-wise navigation for better organization
- Check response schemas before making requests
- Utilize the search functionality for quick endpoint discovery
- Monitor request duration for performance analysis

## 🔍 Module Descriptions

Each module in the API documentation includes:
- **Purpose and Overview**: What the module does
- **Key Features**: Main functionalities provided
- **Access Control**: Required roles and permissions
- **Security Considerations**: Authentication and authorization requirements
- **Data Management**: Information about data handling and storage
- **Integration Points**: How modules interact with each other

## 🛠️ Customization

The SwaggerConfig.java file is designed for easy customization:
- **Server URLs**: Update for different environments
- **Module Descriptions**: Modify tag descriptions as features evolve
- **Security Schemes**: Add additional authentication methods
- **Contact Information**: Update team contact details
- **API Information**: Modify title, description, and version

## 📈 Benefits

1. **Developer Experience**: Clear, organized API documentation
2. **Testing Efficiency**: Built-in testing capabilities
3. **Module Organization**: Logical grouping of related endpoints
4. **Security Integration**: Pre-configured authentication
5. **Professional Presentation**: Complete project information
6. **Multi-Environment Support**: Easy environment switching
7. **Maintenance**: Centralized documentation configuration

This setup provides a professional, comprehensive API documentation solution that grows with your project and supports your development team's needs.