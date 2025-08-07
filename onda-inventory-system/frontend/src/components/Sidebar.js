import React from 'react';
import { Nav } from 'react-bootstrap';
import { LinkContainer } from 'react-router-bootstrap';
import { useAuth } from '../contexts/AuthContext';

const Sidebar = () => {
  const { user, hasRole } = useAuth();

  return (
    <div className="sidebar text-dark" style={{ 
      width: '250px', 
      height: '100%',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderRadius: '0px',
      margin: '0px',
      marginRight: '50px',
      boxShadow: '0 4px 6px rgba(0, 0, 0, 0.1)'
    }}>
      <div className="p-3 text-center">
        <img 
          src="/images/onda-logo.png" 
          alt="ONDA Logo" 
          style={{ maxHeight: '80px', maxWidth: '220px', marginBottom: '15px' }}
          onError={(e) => {
            e.target.style.display = 'none';
            e.target.nextSibling.style.display = 'block';
          }}
        />
        <h5 className="text-primary" style={{ display: 'none' }}>ONDA Inventory</h5>
        <small className="text-muted d-block mb-3">Service SID</small>
      </div>
      
      <Nav className="flex-column">
        <LinkContainer to="/dashboard">
          <Nav.Link className="text-dark py-3 px-4">
            <i className="bi bi-speedometer2 me-2"></i>
            Dashboard
          </Nav.Link>
        </LinkContainer>
        
        <LinkContainer to="/my-equipment">
          <Nav.Link className="text-dark py-3 px-4">
            <i className="bi bi-laptop-fill me-2"></i>
            My Equipment
          </Nav.Link>
        </LinkContainer>
        
        {hasRole('TECHNICIAN') && (
          <LinkContainer to="/equipment">
            <Nav.Link className="text-dark py-3 px-4">
              <i className="bi bi-laptop me-2"></i>
              Equipment
            </Nav.Link>
          </LinkContainer>
        )}
        
        {hasRole('TECHNICIAN') && (
          <LinkContainer to="/categories">
            <Nav.Link className="text-dark py-3 px-4">
              <i className="bi bi-tags me-2"></i>
              Categories
            </Nav.Link>
          </LinkContainer>
        )}
        
        <LinkContainer to="/messagerie">
          <Nav.Link className="text-dark py-3 px-4">
            <i className="bi bi-chat-dots me-2"></i>
            Messagerie
          </Nav.Link>
        </LinkContainer>
        
        {hasRole('TECHNICIAN') && (
          <LinkContainer to="/users">
            <Nav.Link className="text-dark py-3 px-4">
              <i className="bi bi-people me-2"></i>
              Users
            </Nav.Link>
          </LinkContainer>
        )}
        
        {hasRole('TECHNICIAN') && (
          <LinkContainer to="/reports">
            <Nav.Link className="text-dark py-3 px-4">
              <i className="bi bi-file-earmark-bar-graph me-2"></i>
              Reports
            </Nav.Link>
          </LinkContainer>
        )}
      </Nav>
      
      <div className="mt-auto p-3">
        <small className="text-muted">
          Logged in as: <br />
          <strong>{user?.fullName}</strong><br />
          <span className="badge bg-secondary">{user?.role}</span>
        </small>
      </div>
    </div>
  );
};

export default Sidebar;
