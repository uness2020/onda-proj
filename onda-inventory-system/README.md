# ONDA IT Inventory Management System

A comprehensive web-based inventory management system designed for ONDA's Service SID (Service des Systèmes d'Information et de Documentation) to manage IT equipment, track assignments, handle interventions, and generate reports.

## 🎯 Project Overview

This system provides digital management of IT equipment with the following key features:
- Equipment lifecycle management (CRUD operations)
- User assignment and tracking
- Intervention ticket system
- Stock movement tracking
- Dashboard with statistics and alerts
- Report generation (PDF/Excel)
- Role-based access control (Admin, Technician, User)

## 🏗️ Architecture

### Backend (Spring Boot)
- **Framework**: Java 17 + Spring Boot 3.2.0
- **Database**: MySQL 8.0
- **Security**: JWT authentication with role-based access
- **API**: RESTful services with comprehensive endpoints

### Frontend (React.js)
- **Framework**: React 18.2.0 with Bootstrap 5
- **State Management**: Context API for authentication
- **UI Components**: React Bootstrap with responsive design
- **Charts**: Chart.js for data visualization

### Database Schema
- Users (role-based authentication)
- Equipment (assets with full lifecycle tracking)
- Categories (equipment classification)
- Tickets (intervention management)
- Stock Movements (transfer tracking)
- Notifications (system alerts)
- Equipment History (audit trail)

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Node.js 16 or higher
- MySQL 8.0
- Maven 3.6+

### Backend Setup

1. **Database Setup**
   ```sql
   -- Create database
   CREATE DATABASE onda_inventory;
   
   -- Run the schema script
   mysql -u root -p onda_inventory < database/schema.sql
   ```

2. **Configure Application**
   ```yaml
   # Update backend/src/main/resources/application.yml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/onda_inventory
       username: your_username
       password: your_password
   ```

3. **Run Backend**
   ```bash
   cd backend
   mvn clean install
   mvn spring-boot:run
   ```

   The backend will start on `http://localhost:8080`

### Frontend Setup

1. **Install Dependencies**
   ```bash
   cd frontend
   npm install
   ```

2. **Start Development Server**
   ```bash
   npm start
   ```

   The frontend will start on `http://localhost:3000`

## 👥 User Roles & Permissions

### Admin
- Full system access
- User management
- Equipment CRUD operations
- Ticket assignment and resolution
- Report generation
- System configuration

### Technician
- Equipment management
- Ticket handling and assignment
- Stock movement tracking
- Report generation
- User equipment assignments

### User
- View assigned equipment
- Create support tickets
- View ticket status
- Basic dashboard access

## 🔐 Default Credentials

- **Username**: admin
- **Password**: admin123
- **Role**: ADMIN

*Note: Change default credentials in production*

## 📊 Key Features

### Equipment Management
- Asset tracking with unique tags
- Category-based organization
- Status tracking (Available, Assigned, In Repair, etc.)
- Warranty management with expiration alerts
- Assignment history and audit trail

### Ticket System
- Priority-based ticket management
- Automatic technician notifications
- Status tracking (New, In Progress, Resolved, Closed)
- Equipment-linked interventions
- Resolution tracking

### Dashboard & Analytics
- Real-time statistics
- Equipment status distribution
- Ticket priority analysis
- System alerts and notifications
- Warranty expiration warnings

### Reporting
- Equipment inventory reports
- Ticket analysis reports
- Warranty expiration reports
- CSV export functionality
- Date range filtering

## 🔧 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout
- `GET /api/auth/me` - Current user info

### Equipment
- `GET /api/equipment` - List all equipment
- `POST /api/equipment` - Create equipment
- `PUT /api/equipment/{id}` - Update equipment
- `DELETE /api/equipment/{id}` - Delete equipment
- `POST /api/equipment/{id}/assign/{userId}` - Assign equipment

### Tickets
- `GET /api/tickets` - List all tickets
- `POST /api/tickets` - Create ticket
- `PUT /api/tickets/{id}` - Update ticket
- `POST /api/tickets/{id}/assign/{userId}` - Assign ticket
- `POST /api/tickets/{id}/resolve` - Resolve ticket

### Dashboard
- `GET /api/dashboard/stats` - System statistics
- `GET /api/dashboard/alerts` - System alerts
- `GET /api/dashboard/critical-tickets` - Critical tickets

## 🛡️ Security Features

- JWT-based authentication
- Role-based access control
- Password encryption (BCrypt)
- CORS configuration
- Input validation
- SQL injection prevention
- XSS protection

## 📱 Responsive Design

The application is fully responsive and works on:
- Desktop computers
- Tablets
- Mobile devices
- Print-friendly layouts

## 🔄 Development Workflow

1. **Backend Development**
   - Use Spring Boot DevTools for hot reload
   - Run tests: `mvn test`
   - Build: `mvn clean package`

2. **Frontend Development**
   - Hot reload enabled by default
   - Run tests: `npm test`
   - Build: `npm run build`

## 📦 Deployment

### Production Build
```bash
# Backend
cd backend
mvn clean package -Pprod

# Frontend
cd frontend
npm run build
```

### Apache Server Deployment
1. Deploy Spring Boot JAR to server
2. Copy React build files to Apache document root
3. Configure Apache proxy for API calls
4. Set up SSL certificates
5. Configure database connection

## 🧪 Testing

### Backend Tests
```bash
cd backend
mvn test
```

### Frontend Tests
```bash
cd frontend
npm test
```

## 📚 Documentation

- **API Documentation**: Available at `/swagger-ui.html` when running
- **Database Schema**: See `database/schema.sql`
- **User Manual**: See `docs/user-manual.md`
- **Technical Documentation**: See `docs/technical-documentation.md`

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📄 License

This project is proprietary software developed for ONDA (Office National Des Aéroports).

## 📞 Support

For technical support or questions:
- Email: support@onda.ma
- Internal: Service SID

## 🔄 Version History

- **v1.0.0** - Initial release with core functionality
- Equipment management
- Ticket system
- User authentication
- Dashboard and reporting

---

**Developed for ONDA - Service SID**  
*Système de Gestion d'Inventaire Informatique*
