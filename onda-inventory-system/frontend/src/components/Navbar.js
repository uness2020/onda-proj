import React, { useState, useEffect } from 'react';
import { Navbar as BootstrapNavbar, Nav, NavDropdown, Badge, Button } from 'react-bootstrap';
import { LinkContainer } from 'react-router-bootstrap';
import { useAuth } from '../contexts/AuthContext';
import apiService from '../services/apiService';

const Navbar = () => {
  const { user, logout } = useAuth();
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);

  useEffect(() => {
    fetchNotifications();
    fetchUnreadCount();
    
    // Poll for notifications every 30 seconds
    const interval = setInterval(() => {
      fetchUnreadCount();
    }, 30000);
    
    return () => clearInterval(interval);
  }, []);

  const fetchNotifications = async () => {
    try {
      const response = await apiService.notifications.getUnread();
      setNotifications(response.data.slice(0, 5)); // Show only 5 recent notifications
    } catch (error) {
      console.error('Error fetching notifications:', error);
    }
  };

  const fetchUnreadCount = async () => {
    try {
      const response = await apiService.notifications.getUnreadCount();
      setUnreadCount(response.data);
    } catch (error) {
      console.error('Error fetching unread count:', error);
    }
  };

  const handleMarkAsRead = async (notificationId) => {
    try {
      await apiService.notifications.markAsRead(notificationId);
      fetchNotifications();
      fetchUnreadCount();
    } catch (error) {
      console.error('Error marking notification as read:', error);
    }
  };

  const handleLogout = () => {
    logout();
  };

  return (
    <BootstrapNavbar bg="white" expand="lg" className="border-bottom px-4">
      <BootstrapNavbar.Brand>
        <span className="text-muted">Welcome back, {user?.fullName}</span>
      </BootstrapNavbar.Brand>
      
      <BootstrapNavbar.Toggle />
      <BootstrapNavbar.Collapse className="justify-content-end">
        <Nav>
          {/* Notifications Dropdown */}
          <NavDropdown
            title={
              <>
                <i className="bi bi-bell"></i>
                {unreadCount > 0 && (
                  <Badge bg="danger" className="ms-1">
                    {unreadCount}
                  </Badge>
                )}
              </>
            }
            id="notifications-dropdown"
            align="end"
          >
            <NavDropdown.Header>Notifications</NavDropdown.Header>
            {notifications.length === 0 ? (
              <NavDropdown.Item disabled>No new notifications</NavDropdown.Item>
            ) : (
              notifications.map((notification) => (
                <NavDropdown.Item
                  key={notification.id}
                  onClick={() => handleMarkAsRead(notification.id)}
                  className="notification-item"
                >
                  <div className="d-flex justify-content-between">
                    <div>
                      <strong>{notification.title}</strong>
                      <br />
                      <small className="text-muted">
                        {notification.message.substring(0, 50)}...
                      </small>
                    </div>
                    <Badge 
                      bg={notification.type.toLowerCase() === 'error' ? 'danger' : 
                          notification.type.toLowerCase() === 'warning' ? 'warning' :
                          notification.type.toLowerCase() === 'success' ? 'success' : 'info'}
                    >
                      {notification.type}
                    </Badge>
                  </div>
                </NavDropdown.Item>
              ))
            )}
            <NavDropdown.Divider />
            <NavDropdown.Item href="#/notifications">
              View all notifications
            </NavDropdown.Item>
          </NavDropdown>

          {/* User Dropdown */}
          <NavDropdown
            title={
              <>
                <i className="bi bi-person-circle"></i> {user?.username}
              </>
            }
            id="user-dropdown"
            align="end"
          >
            <LinkContainer to="/profile">
              <NavDropdown.Item>
                <i className="bi bi-person me-2"></i>
                Profile
              </NavDropdown.Item>
            </LinkContainer>
            <NavDropdown.Divider />
            <NavDropdown.Item onClick={handleLogout}>
              <i className="bi bi-box-arrow-right me-2"></i>
              Logout
            </NavDropdown.Item>
          </NavDropdown>
        </Nav>
      </BootstrapNavbar.Collapse>
    </BootstrapNavbar>
  );
};

export default Navbar;
