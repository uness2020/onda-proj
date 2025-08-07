import React from 'react';
import { Container, Row, Col } from 'react-bootstrap';

const Footer = () => {
  const currentYear = new Date().getFullYear();

  return (
    <footer className="text-dark py-4 mt-5" style={{ 
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderRadius: '0px',
      margin: '10px',
      marginLeft: '250px',
    }}>
      <Container>
        <Row>
          <Col md={6}>
            <h5 className="mb-3">
              <i className="fas fa-boxes me-2"></i>
              ONDA Inventory System
            </h5>
            <p className="mb-2">
              Système de gestion d'inventaire professionnel pour l'organisation 
              et le suivi des équipements.
            </p>
            <p className="text-muted small">
              Développé pour optimiser la gestion des ressources et améliorer 
              la communication entre les équipes.
            </p>
          </Col>
          <Col md={3}>
            <h6 className="mb-3">Liens rapides</h6>
            <ul className="list-unstyled">
              <li className="mb-2">
                <i className="fas fa-tachometer-alt me-2"></i>
                <span>Tableau de bord</span>
              </li>
              <li className="mb-2">
                <i className="fas fa-laptop me-2"></i>
                <span>Équipements</span>
              </li>
              <li className="mb-2">
                <i className="fas fa-comments me-2"></i>
                <span>Messagerie</span>
              </li>
              <li className="mb-2">
                <i className="fas fa-chart-bar me-2"></i>
                <span>Rapports</span>
              </li>
            </ul>
          </Col>
          <Col md={3}>
            <h6 className="mb-3">Support</h6>
            <ul className="list-unstyled">
              <li className="mb-2">
                <i className="fas fa-question-circle me-2"></i>
                <span>Centre d'aide</span>
              </li>
              <li className="mb-2">
                <i className="fas fa-envelope me-2"></i>
                <span>Contact IT</span>
              </li>
              <li className="mb-2">
                <i className="fas fa-book me-2"></i>
                <span>Documentation</span>
              </li>
              <li className="mb-2">
                <i className="fas fa-phone me-2"></i>
                <span>Support technique</span>
              </li>
            </ul>
          </Col>
        </Row>
        <hr className="my-4" />
        <Row>
          <Col md={6}>
            <p className="mb-0 text-muted">
              © {currentYear} ONDA Inventory System. Tous droits réservés.
            </p>
          </Col>
          <Col md={6} className="text-md-end">
            <p className="mb-0 text-muted">
              Version 1.0.0 | 
              <span className="ms-2">
                <i className="fas fa-shield-alt me-1"></i>
                Sécurisé
              </span>
            </p>
          </Col>
        </Row>
      </Container>
    </footer>
  );
};

export default Footer;
