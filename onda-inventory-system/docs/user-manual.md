# ONDA IT Inventory Management System - User Manual

## Table of Contents
1. [Getting Started](#getting-started)
2. [User Roles and Permissions](#user-roles-and-permissions)
3. [Dashboard Overview](#dashboard-overview)
4. [Equipment Management](#equipment-management)
5. [Ticket System](#ticket-system)
6. [Stock Management](#stock-management)
7. [Reports and Analytics](#reports-and-analytics)
8. [File Management](#file-management)
9. [User Profile](#user-profile)
10. [Troubleshooting](#troubleshooting)

## Getting Started

### System Access
1. Open your web browser and navigate to the system URL
2. Enter your username and password on the login page
3. Click "Login" to access the system

### Default Credentials
- **Administrator**: admin / admin123
- **Note**: Change default passwords immediately after first login

### First Login
1. Log in with your credentials
2. Navigate to Profile section to update your information
3. Change your password for security
4. Familiarize yourself with the dashboard

## User Roles and Permissions

### Administrator (ADMIN)
- **Full system access**
- User management (create, edit, delete users)
- Equipment management (all operations)
- Ticket management (assign, resolve, close)
- Category management
- System configuration
- Report generation and export
- File upload and management

### Technician (TECHNICIAN)
- Equipment management (create, edit, assign)
- Ticket handling (assign, update, resolve)
- Stock movement tracking
- Report generation
- File upload for equipment and tickets
- Equipment history viewing

### User (USER)
- View assigned equipment
- Create support tickets
- View ticket status and updates
- Update personal profile
- Basic dashboard access
- Download files related to their equipment

## Dashboard Overview

### Main Dashboard Components

#### Statistics Cards
- **Total Equipment**: Shows total number of equipment items
- **Active Tickets**: Number of open tickets
- **Available Equipment**: Equipment ready for assignment
- **Critical Alerts**: High-priority notifications

#### Charts and Graphs
- **Equipment Status Distribution**: Pie chart showing equipment by status
- **Ticket Priority Analysis**: Bar chart of tickets by priority
- **Monthly Trends**: Line chart showing system activity over time

#### System Alerts
- Warranty expiration warnings
- Critical ticket notifications
- Equipment maintenance reminders
- System status updates

#### Recent Activity
- Latest ticket updates
- Recent equipment assignments
- New user registrations
- System changes

## Equipment Management

### Viewing Equipment
1. Navigate to **Equipment** section from sidebar
2. Use search bar to find specific equipment
3. Apply filters by status, category, or assigned user
4. Click on equipment name to view details

### Adding New Equipment
1. Click **"Add Equipment"** button
2. Fill in required information:
   - Asset Tag (unique identifier)
   - Equipment Name
   - Category
   - Brand and Model
   - Serial Number
   - Purchase Information
   - Warranty Details
3. Click **"Save"** to create equipment record

### Editing Equipment
1. Find equipment in the list
2. Click **"Edit"** button
3. Modify necessary fields
4. Click **"Update"** to save changes

### Assigning Equipment
1. Select equipment from list
2. Click **"Assign"** button
3. Choose user from dropdown
4. Add assignment notes if needed
5. Click **"Assign Equipment"**

### Equipment Status Management
- **Available**: Ready for assignment
- **Assigned**: Currently in use by a user
- **In Repair**: Under maintenance
- **Obsolete**: End of life, not in use
- **Disposed**: Permanently removed from inventory

### Equipment History
- View complete audit trail of equipment changes
- Track assignments, status changes, and modifications
- Access from equipment details page

## Ticket System

### Creating a Ticket
1. Navigate to **Tickets** section
2. Click **"Create Ticket"** button
3. Fill in ticket information:
   - Title (brief description)
   - Description (detailed problem description)
   - Priority level
   - Related equipment (if applicable)
4. Click **"Create Ticket"**

### Ticket Priorities
- **LOW**: Minor issues, non-urgent
- **MEDIUM**: Standard issues affecting productivity
- **HIGH**: Important issues requiring prompt attention
- **CRITICAL**: Urgent issues affecting operations

### Ticket Status Flow
1. **NEW**: Recently created, awaiting assignment
2. **IN_PROGRESS**: Being worked on by technician
3. **RESOLVED**: Issue fixed, awaiting user confirmation
4. **CLOSED**: Confirmed resolved and closed

### Managing Tickets (Technicians/Admins)
1. View all tickets in Tickets section
2. Filter by status, priority, or assigned technician
3. Click ticket to view details
4. Assign to technician using **"Assign"** button
5. Update status as work progresses
6. Add resolution notes when resolving

### Tracking Your Tickets (Users)
1. View tickets you've created in Tickets section
2. Check status updates and technician notes
3. Provide additional information if requested
4. Confirm resolution when issue is fixed

## Stock Management

### Stock Movements
Track all equipment transfers and assignments:
- **ENTRY**: New equipment added to inventory
- **EXIT**: Equipment removed from inventory
- **TRANSFER**: Equipment moved between locations
- **ASSIGNMENT**: Equipment assigned to user
- **RETURN**: Equipment returned from user

### Recording Stock Movements
1. Navigate to stock management section
2. Select movement type
3. Choose equipment and specify details
4. Add notes and reason for movement
5. Save the record

## Reports and Analytics

### Available Reports
- **Equipment Inventory Report**: Complete equipment listing
- **Ticket Analysis Report**: Ticket statistics and trends
- **User Assignment Report**: Equipment assignments by user
- **Warranty Expiration Report**: Equipment with expiring warranties

### Generating Reports
1. Navigate to **Reports** section
2. Select report type
3. Choose date range and filters
4. Click **"Generate Report"**
5. View results or export to CSV/Excel

### Export Options
- **CSV**: For spreadsheet applications
- **Excel**: For advanced analysis
- **PDF**: For printing and sharing

## File Management

### Uploading Files
1. Navigate to equipment or ticket details
2. Click **"Upload Files"** button
3. Select files from your computer
4. Supported formats: Images, PDF, Word, Excel, Text
5. Maximum file size: 10MB per file
6. Click **"Upload"** to save files

### Viewing and Downloading Files
1. Files appear in attachments section
2. Click file name to download
3. Use preview for images and PDFs
4. Delete files if you have permission

### File Types and Uses
- **Images**: Equipment photos, damage documentation
- **PDFs**: Manuals, warranties, certificates
- **Documents**: Specifications, reports, procedures
- **Spreadsheets**: Inventory lists, analysis data

## User Profile

### Updating Profile Information
1. Click your name in top navigation
2. Select **"Profile"** from dropdown
3. Update personal information:
   - Name and contact details
   - Department information
   - Notification preferences
4. Click **"Update Profile"**

### Changing Password
1. Go to Profile section
2. Click **"Change Password"**
3. Enter current password
4. Enter new password (minimum 8 characters)
5. Confirm new password
6. Click **"Change Password"**

### Notification Settings
- Configure email notifications
- Set alert preferences
- Choose notification frequency

## System Features

### Search and Filtering
- **Global Search**: Search across all equipment and tickets
- **Advanced Filters**: Filter by multiple criteria
- **Saved Searches**: Save frequently used search criteria

### Pagination and Sorting
- Navigate through large datasets
- Sort by any column
- Adjust items per page (5, 10, 25, 50, 100)

### Responsive Design
- Works on desktop computers
- Tablet-friendly interface
- Mobile device support
- Print-friendly layouts

## Troubleshooting

### Common Issues

#### Login Problems
- **Forgot Password**: Contact system administrator
- **Account Locked**: Wait 15 minutes or contact admin
- **Browser Issues**: Clear cache and cookies

#### Performance Issues
- **Slow Loading**: Check internet connection
- **Page Errors**: Refresh browser or try different browser
- **File Upload Fails**: Check file size and format

#### Data Issues
- **Missing Equipment**: Check filters and search terms
- **Incorrect Information**: Contact technician to update
- **Permission Denied**: Contact administrator for access

### Browser Requirements
- **Recommended**: Chrome, Firefox, Safari, Edge (latest versions)
- **JavaScript**: Must be enabled
- **Cookies**: Must be enabled for login
- **Pop-ups**: Allow for file downloads

### Getting Help
1. **System Notifications**: Check notification bell for alerts
2. **User Manual**: Refer to this document
3. **Technical Support**: Contact IT department
4. **Training**: Request additional training if needed

### Contact Information
- **Technical Support**: support@onda.ma
- **System Administrator**: admin@onda.ma
- **Training Requests**: training@onda.ma

## Best Practices

### Security
- Log out when finished using the system
- Don't share login credentials
- Report suspicious activity immediately
- Keep personal information updated

### Data Management
- Use descriptive names for equipment
- Add detailed descriptions for tickets
- Upload relevant documentation
- Keep information current and accurate

### Workflow Efficiency
- Use filters and search to find information quickly
- Set up notification preferences
- Regularly check for system updates
- Organize files with clear naming conventions

---

**Document Version**: 1.0  
**Last Updated**: 2024-01-15  
**For Technical Support**: Contact ONDA Service SID
