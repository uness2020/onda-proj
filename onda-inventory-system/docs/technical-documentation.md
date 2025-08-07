# ONDA Inventory Management System - Technical Documentation

## System Architecture

### Overview
The ONDA IT Inventory Management System follows a modern three-tier architecture:
- **Presentation Layer**: React.js frontend with Bootstrap UI
- **Business Logic Layer**: Spring Boot REST API
- **Data Layer**: MySQL database with JPA/Hibernate

### Technology Stack

#### Backend
- **Java 17**: Programming language
- **Spring Boot 3.2.0**: Application framework
- **Spring Security**: Authentication and authorization
- **Spring Data JPA**: Data access layer
- **MySQL 8.0**: Relational database
- **JWT**: Token-based authentication
- **Maven**: Dependency management

#### Frontend
- **React 18.2.0**: UI framework
- **Bootstrap 5**: CSS framework
- **Axios**: HTTP client
- **Chart.js**: Data visualization
- **React Router**: Client-side routing

## Database Design

### Entity Relationship Model

#### Core Entities
1. **Users**: System users with role-based access
2. **Equipment**: IT assets and their properties
3. **Categories**: Equipment classification
4. **Tickets**: Intervention requests
5. **StockMovements**: Asset transfer tracking
6. **Notifications**: System alerts
7. **EquipmentHistory**: Audit trail

#### Key Relationships
- User (1) → (N) Equipment (assigned_to)
- Category (1) → (N) Equipment
- Equipment (1) → (N) Tickets
- User (1) → (N) Tickets (reported_by, assigned_to)
- Equipment (1) → (N) StockMovements
- Equipment (1) → (N) EquipmentHistory

### Database Schema Details

#### Users Table
```sql
- id: BIGINT (PK, Auto-increment)
- username: VARCHAR(50) UNIQUE
- email: VARCHAR(100) UNIQUE
- password_hash: VARCHAR(255)
- first_name, last_name: VARCHAR(50)
- role: ENUM('ADMIN', 'TECHNICIAN', 'USER')
- department: VARCHAR(100)
- phone: VARCHAR(20)
- is_active: BOOLEAN
- created_at, updated_at: TIMESTAMP
```

#### Equipment Table
```sql
- id: BIGINT (PK, Auto-increment)
- asset_tag: VARCHAR(50) UNIQUE
- name: VARCHAR(100)
- description: TEXT
- category_id: BIGINT (FK)
- brand, model: VARCHAR(50)
- serial_number: VARCHAR(100) UNIQUE
- purchase_date, warranty_expiry: DATE
- purchase_price: DECIMAL(10,2)
- status: ENUM('AVAILABLE', 'ASSIGNED', 'IN_REPAIR', 'OBSOLETE', 'DISPOSED')
- condition_status: ENUM('EXCELLENT', 'GOOD', 'FAIR', 'POOR')
- location: VARCHAR(100)
- assigned_to: BIGINT (FK)
- notes: TEXT
- created_at, updated_at: TIMESTAMP
```

## API Documentation

### Authentication Endpoints

#### POST /api/auth/login
**Description**: Authenticate user and return JWT token
**Request Body**:
```json
{
  "username": "string",
  "password": "string"
}
```
**Response**:
```json
{
  "token": "jwt_token",
  "type": "Bearer",
  "id": 1,
  "username": "admin",
  "email": "admin@onda.ma",
  "role": "ADMIN",
  "fullName": "System Administrator"
}
```

### Equipment Endpoints

#### GET /api/equipment
**Description**: Retrieve paginated equipment list
**Parameters**:
- page: int (default: 0)
- size: int (default: 10)
- sortBy: string (default: "id")
- sortDir: string (default: "desc")

**Response**:
```json
{
  "content": [...],
  "totalElements": 100,
  "totalPages": 10,
  "size": 10,
  "number": 0
}
```

#### POST /api/equipment
**Description**: Create new equipment
**Authorization**: TECHNICIAN, ADMIN
**Request Body**:
```json
{
  "assetTag": "ONDA-001",
  "name": "Dell Laptop",
  "description": "Dell Latitude 5520",
  "category": {"id": 1},
  "brand": "Dell",
  "model": "Latitude 5520",
  "serialNumber": "DL123456",
  "purchaseDate": "2023-01-15",
  "purchasePrice": 1200.00,
  "warrantyExpiry": "2026-01-15",
  "status": "AVAILABLE",
  "conditionStatus": "EXCELLENT",
  "location": "IT Storage"
}
```

### Ticket Endpoints

#### POST /api/tickets
**Description**: Create new support ticket
**Authorization**: All authenticated users
**Request Body**:
```json
{
  "title": "Laptop not starting",
  "description": "Dell laptop won't boot up",
  "priority": "HIGH",
  "equipment": {"id": 1}
}
```

## Security Implementation

### Authentication Flow
1. User submits credentials to `/api/auth/login`
2. Server validates credentials against database
3. If valid, server generates JWT token with user claims
4. Client stores token and includes in Authorization header
5. Server validates token on each protected request

### JWT Token Structure
```json
{
  "sub": "username",
  "userId": 1,
  "role": "ADMIN",
  "fullName": "System Administrator",
  "iat": 1640995200,
  "exp": 1641081600
}
```

### Role-Based Access Control
- **ADMIN**: Full system access
- **TECHNICIAN**: Equipment and ticket management
- **USER**: Limited access to own tickets and assigned equipment

### Security Configurations
- Password encryption using BCrypt
- CORS configuration for cross-origin requests
- HTTPS enforcement in production
- Input validation and sanitization
- SQL injection prevention through JPA

## Frontend Architecture

### Component Structure
```
src/
├── components/
│   ├── Navbar.js
│   ├── Sidebar.js
│   └── ProtectedRoute.js
├── pages/
│   ├── Dashboard.js
│   ├── Equipment.js
│   ├── Tickets.js
│   ├── Categories.js
│   ├── Users.js
│   ├── Reports.js
│   └── Profile.js
├── services/
│   ├── apiService.js
│   └── authService.js
├── contexts/
│   └── AuthContext.js
└── utils/
```

### State Management
- **AuthContext**: Global authentication state
- **Local State**: Component-specific state using useState
- **API State**: Managed through service layer

### Routing Configuration
```javascript
<Routes>
  <Route path="/login" element={<Login />} />
  <Route path="/*" element={
    <ProtectedRoute>
      <Routes>
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/equipment" element={<Equipment />} />
        <Route path="/tickets" element={<Tickets />} />
        // ... other routes
      </Routes>
    </ProtectedRoute>
  } />
</Routes>
```

## Performance Considerations

### Backend Optimizations
- Database indexing on frequently queried columns
- Lazy loading for entity relationships
- Pagination for large datasets
- Connection pooling
- Query optimization

### Frontend Optimizations
- Code splitting with React.lazy()
- Memoization for expensive calculations
- Debounced search inputs
- Optimized re-renders
- Image optimization

## Deployment Architecture

### Production Environment
```
[Load Balancer] → [Apache HTTP Server] → [Spring Boot App] → [MySQL Database]
                           ↓
                    [React Static Files]
```

### Configuration Management
- Environment-specific properties files
- Docker containerization support
- CI/CD pipeline integration
- Automated testing and deployment

## Monitoring and Logging

### Application Logging
- Structured logging with Logback
- Log levels: ERROR, WARN, INFO, DEBUG
- Request/response logging
- Security event logging

### Monitoring Metrics
- Application performance metrics
- Database connection pool monitoring
- Memory and CPU usage
- API response times

## Error Handling

### Backend Error Handling
```java
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.notFound().build();
    }
}
```

### Frontend Error Handling
- Global error boundaries
- API error interceptors
- User-friendly error messages
- Toast notifications for feedback

## Testing Strategy

### Backend Testing
- Unit tests with JUnit 5
- Integration tests with @SpringBootTest
- Repository tests with @DataJpaTest
- Security tests with @WithMockUser

### Frontend Testing
- Component tests with React Testing Library
- Integration tests for user flows
- Mock API responses for testing
- Accessibility testing

## Backup and Recovery

### Database Backup
- Daily automated backups
- Point-in-time recovery capability
- Backup verification procedures
- Disaster recovery plan

### Application Backup
- Source code version control
- Configuration backup
- File upload backup
- System documentation backup

## Maintenance Procedures

### Regular Maintenance
- Database optimization and cleanup
- Log file rotation and archival
- Security updates and patches
- Performance monitoring and tuning

### Troubleshooting Guide
- Common issues and solutions
- Log analysis procedures
- Performance debugging
- Database maintenance queries

---

**Document Version**: 1.0  
**Last Updated**: 2024-01-15  
**Maintained By**: ONDA Service SID
