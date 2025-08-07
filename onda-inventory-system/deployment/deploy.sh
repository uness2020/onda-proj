#!/bin/bash

# ONDA Inventory Management System Deployment Script
# This script automates the deployment process for production

set -e

echo "🚀 Starting ONDA Inventory Management System Deployment..."

# Configuration
PROJECT_NAME="onda-inventory"
BACKUP_DIR="/opt/backups/onda-inventory"
DEPLOY_DIR="/opt/onda-inventory"
DB_NAME="onda_inventory"
APACHE_SITES_DIR="/etc/apache2/sites-available"
APACHE_SITES_ENABLED="/etc/apache2/sites-enabled"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Functions
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if running as root
check_root() {
    if [[ $EUID -ne 0 ]]; then
        log_error "This script must be run as root"
        exit 1
    fi
}

# Create backup
create_backup() {
    log_info "Creating backup..."
    
    # Create backup directory
    mkdir -p "$BACKUP_DIR/$(date +%Y%m%d_%H%M%S)"
    CURRENT_BACKUP="$BACKUP_DIR/$(date +%Y%m%d_%H%M%S)"
    
    # Backup database
    if command -v mysqldump &> /dev/null; then
        log_info "Backing up database..."
        mysqldump -u root -p "$DB_NAME" > "$CURRENT_BACKUP/database_backup.sql"
    fi
    
    # Backup application files if they exist
    if [ -d "$DEPLOY_DIR" ]; then
        log_info "Backing up application files..."
        cp -r "$DEPLOY_DIR" "$CURRENT_BACKUP/application_backup"
    fi
    
    log_info "Backup created at: $CURRENT_BACKUP"
}

# Install system dependencies
install_dependencies() {
    log_info "Installing system dependencies..."
    
    # Update package list
    apt-get update
    
    # Install required packages
    apt-get install -y \
        openjdk-17-jdk \
        mysql-server \
        apache2 \
        curl \
        wget \
        unzip \
        git \
        certbot \
        python3-certbot-apache
    
    # Enable Apache modules
    a2enmod rewrite
    a2enmod ssl
    a2enmod proxy
    a2enmod proxy_http
    a2enmod headers
    
    log_info "Dependencies installed successfully"
}

# Setup database
setup_database() {
    log_info "Setting up database..."
    
    # Start MySQL service
    systemctl start mysql
    systemctl enable mysql
    
    # Create database and user
    mysql -u root -p << EOF
CREATE DATABASE IF NOT EXISTS $DB_NAME;
CREATE USER IF NOT EXISTS 'onda_user'@'localhost' IDENTIFIED BY 'secure_password_change_me';
GRANT ALL PRIVILEGES ON $DB_NAME.* TO 'onda_user'@'localhost';
FLUSH PRIVILEGES;
EOF
    
    # Import schema
    if [ -f "database/schema.sql" ]; then
        log_info "Importing database schema..."
        mysql -u root -p "$DB_NAME" < database/schema.sql
    fi
    
    log_info "Database setup completed"
}

# Deploy backend
deploy_backend() {
    log_info "Deploying backend application..."
    
    # Create application directory
    mkdir -p "$DEPLOY_DIR/backend"
    mkdir -p "$DEPLOY_DIR/uploads"
    mkdir -p "$DEPLOY_DIR/logs"
    
    # Copy backend files
    cp -r backend/* "$DEPLOY_DIR/backend/"
    
    # Build application
    cd "$DEPLOY_DIR/backend"
    ./mvnw clean package -DskipTests
    
    # Create systemd service
    cat > /etc/systemd/system/onda-inventory-backend.service << EOF
[Unit]
Description=ONDA Inventory Management Backend
After=mysql.service
Requires=mysql.service

[Service]
Type=simple
User=www-data
Group=www-data
WorkingDirectory=$DEPLOY_DIR/backend
ExecStart=/usr/bin/java -jar $DEPLOY_DIR/backend/target/inventory-*.jar
Restart=always
RestartSec=10
Environment=SPRING_PROFILES_ACTIVE=prod

[Install]
WantedBy=multi-user.target
EOF
    
    # Set permissions
    chown -R www-data:www-data "$DEPLOY_DIR"
    chmod -R 755 "$DEPLOY_DIR"
    
    # Start service
    systemctl daemon-reload
    systemctl enable onda-inventory-backend
    systemctl start onda-inventory-backend
    
    log_info "Backend deployed successfully"
}

# Deploy frontend
deploy_frontend() {
    log_info "Deploying frontend application..."
    
    # Install Node.js if not present
    if ! command -v node &> /dev/null; then
        curl -fsSL https://deb.nodesource.com/setup_18.x | bash -
        apt-get install -y nodejs
    fi
    
    # Create frontend directory
    mkdir -p "$DEPLOY_DIR/frontend"
    
    # Copy frontend files
    cp -r frontend/* "$DEPLOY_DIR/frontend/"
    
    # Build frontend
    cd "$DEPLOY_DIR/frontend"
    npm install
    npm run build
    
    # Copy build files to Apache document root
    mkdir -p /var/www/onda-inventory
    cp -r build/* /var/www/onda-inventory/
    
    # Set permissions
    chown -R www-data:www-data /var/www/onda-inventory
    chmod -R 755 /var/www/onda-inventory
    
    log_info "Frontend deployed successfully"
}

# Configure Apache
configure_apache() {
    log_info "Configuring Apache..."
    
    # Copy Apache configuration
    cp deployment/apache/onda-inventory.conf "$APACHE_SITES_DIR/"
    
    # Enable site
    a2ensite onda-inventory.conf
    a2dissite 000-default.conf
    
    # Test configuration
    apache2ctl configtest
    
    # Restart Apache
    systemctl restart apache2
    systemctl enable apache2
    
    log_info "Apache configured successfully"
}

# Setup SSL certificate
setup_ssl() {
    log_info "Setting up SSL certificate..."
    
    read -p "Enter your domain name (e.g., inventory.onda.ma): " DOMAIN_NAME
    read -p "Enter your email address: " EMAIL_ADDRESS
    
    if [ ! -z "$DOMAIN_NAME" ] && [ ! -z "$EMAIL_ADDRESS" ]; then
        certbot --apache -d "$DOMAIN_NAME" --email "$EMAIL_ADDRESS" --agree-tos --non-interactive
        log_info "SSL certificate configured for $DOMAIN_NAME"
    else
        log_warn "Skipping SSL setup - domain name or email not provided"
    fi
}

# Setup firewall
setup_firewall() {
    log_info "Configuring firewall..."
    
    # Install and configure UFW
    apt-get install -y ufw
    
    # Configure firewall rules
    ufw default deny incoming
    ufw default allow outgoing
    ufw allow ssh
    ufw allow 'Apache Full'
    ufw allow 3306  # MySQL (restrict to localhost in production)
    
    # Enable firewall
    ufw --force enable
    
    log_info "Firewall configured successfully"
}

# Setup monitoring
setup_monitoring() {
    log_info "Setting up basic monitoring..."
    
    # Create log rotation configuration
    cat > /etc/logrotate.d/onda-inventory << EOF
$DEPLOY_DIR/logs/*.log {
    daily
    missingok
    rotate 30
    compress
    delaycompress
    notifempty
    create 644 www-data www-data
    postrotate
        systemctl reload onda-inventory-backend
    endscript
}
EOF
    
    # Create health check script
    cat > /usr/local/bin/onda-health-check.sh << EOF
#!/bin/bash
# Health check script for ONDA Inventory System

# Check backend health
if ! curl -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo "Backend health check failed" | logger -t onda-inventory
    systemctl restart onda-inventory-backend
fi

# Check Apache
if ! systemctl is-active --quiet apache2; then
    echo "Apache is not running" | logger -t onda-inventory
    systemctl restart apache2
fi

# Check MySQL
if ! systemctl is-active --quiet mysql; then
    echo "MySQL is not running" | logger -t onda-inventory
    systemctl restart mysql
fi
EOF
    
    chmod +x /usr/local/bin/onda-health-check.sh
    
    # Add to crontab
    (crontab -l 2>/dev/null; echo "*/5 * * * * /usr/local/bin/onda-health-check.sh") | crontab -
    
    log_info "Monitoring setup completed"
}

# Main deployment function
main() {
    log_info "ONDA Inventory Management System Deployment"
    log_info "=========================================="
    
    # Check prerequisites
    check_root
    
    # Create backup
    create_backup
    
    # Install dependencies
    install_dependencies
    
    # Setup database
    setup_database
    
    # Deploy applications
    deploy_backend
    deploy_frontend
    
    # Configure web server
    configure_apache
    
    # Setup SSL (optional)
    read -p "Do you want to setup SSL certificate? (y/n): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        setup_ssl
    fi
    
    # Setup firewall
    setup_firewall
    
    # Setup monitoring
    setup_monitoring
    
    log_info "=========================================="
    log_info "Deployment completed successfully!"
    log_info "=========================================="
    log_info "Application URL: http://$(hostname -I | awk '{print $1}')"
    log_info "Default admin credentials: admin / admin123"
    log_info "Please change default passwords immediately!"
    log_info "=========================================="
}

# Run main function
main "$@"
