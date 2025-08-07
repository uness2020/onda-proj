import React, { useState, useEffect } from 'react';
import { Container, Row, Col, Card, Table, Badge, Alert, Spinner, OverlayTrigger, Tooltip } from 'react-bootstrap';
import { toast } from 'react-toastify';
import apiService from '../services/apiService';
import { useAuth } from '../contexts/AuthContext';

const MyEquipment = () => {
  const [equipment, setEquipment] = useState([]);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();

  useEffect(() => {
    fetchEquipment();
  }, []);

  const fetchEquipment = async () => {
    try {
      setLoading(true);
      const response = await apiService.equipment.getAll();
      // If technicien, show all equipment; else, show only assigned
      setEquipment(response.data.content || response.data);
    } catch (error) {
      console.error('Error fetching equipment:', error);
      toast.error('Failed to load equipment');
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadge = (status) => {
    const variants = {
      AVAILABLE: 'success',
      ASSIGNED: 'primary',
      IN_REPAIR: 'warning',
      OBSOLETE: 'secondary',
      DISPOSED: 'dark'
    };
    return <Badge bg={variants[status] || 'secondary'}>{status}</Badge>;
  };

  const getConditionBadge = (condition) => {
    const variants = {
      EXCELLENT: 'success',
      GOOD: 'primary',
      FAIR: 'warning',
      POOR: 'danger'
    };
    return <Badge bg={variants[condition] || 'secondary'}>{condition}</Badge>;
  };

  const renderEquipmentTooltip = (equipment) => (
    <Tooltip id={`tooltip-${equipment.id}`} className="equipment-tooltip">
      <div className="p-2">
        {equipment.imageUrl && (
          <div className="mb-2 text-center">
            <img
              src={equipment.imageUrl}
              alt={equipment.name}
              style={{ maxWidth: '120px', maxHeight: '80px', objectFit: 'cover' }}
              className="rounded"
            />
          </div>
        )}
        <div className="mb-2">
          <strong>{equipment.name}</strong>
          <br />
          <small className="text-muted">Asset Tag: {equipment.assetTag}</small>
        </div>
        <div className="mb-2">
          <strong>Détails:</strong>
          <br />
          <small>
            📱 Marque: {equipment.brand || 'N/A'}<br />
            🏷️ Modèle: {equipment.model || 'N/A'}<br />
            🔢 Série: {equipment.serialNumber || 'N/A'}<br />
            📍 Emplacement: {equipment.location || 'N/A'}
          </small>
        </div>
        <div className="mb-2">
          <strong>État & Statut:</strong>
          <br />
          <small>
            ✅ Statut: {equipment.status}<br />
            🔧 Condition: {equipment.conditionStatus}<br />
            👤 Affecté à: {equipment.assignedToName || equipment.assignedTo?.fullName || 'Non affecté'}
          </small>
        </div>
        {equipment.description && (
          <div>
            <strong>Description:</strong>
            <br />
            <small>{equipment.description}</small>
          </div>
        )}
      </div>
    </Tooltip>
  );

  if (loading) {
    return (
      <Container className="mt-4">
        <div className="text-center">
          <Spinner animation="border" role="status">
            <span className="visually-hidden">Loading...</span>
          </Spinner>
          <p className="mt-2">Loading your assigned equipment...</p>
        </div>
      </Container>
    );
  }

  return (
    <Container className="mt-4">
      <Row>
        <Col>
          <Card>
            <Card.Header>
              <h4 className="mb-0">
                <i className="fas fa-laptop me-2"></i>
                Tous les équipements
              </h4>
              <small className="text-muted">Liste de tout l'équipement dans l'inventaire</small>
            </Card.Header>
            <Card.Body>
              {equipment.length === 0 ? (
                <Alert variant="info">
                  <i className="fas fa-info-circle me-2"></i>
                  Aucun équipement trouvé dans l'inventaire.
                </Alert>
              ) : (
                <>
                  <div className="mb-3">
                    <Badge bg="primary" className="me-2">
                      {equipment.length} équipements
                    </Badge>
                  </div>
                  <div className="table-responsive">
                    <Table striped bordered hover>
                      <thead>
                        <tr>
                          <th>Asset Tag</th>
                          <th>Nom</th>
                          <th>Catégorie</th>
                          <th>Marque/Modèle</th>
                          <th>Numéro de série</th>
                          <th>Statut</th>
                          <th>État</th>
                          <th>Emplacement</th>
                          <th>Affecté à</th>
                        </tr>
                      </thead>
                      <tbody>
                        {equipment.map((item) => (
                          <OverlayTrigger
                            key={item.id}
                            placement="top"
                            delay={{ show: 250, hide: 400 }}
                            overlay={renderEquipmentTooltip(item)}
                          >
                            <tr style={{ cursor: 'pointer' }}>
                              <td><strong>{item.assetTag}</strong></td>
                              <td>{item.name}</td>
                              <td><Badge bg="outline-secondary">{item.categoryName || item.category?.name || 'N/A'}</Badge></td>
                              <td>{item.brand && item.model ? (<span>{item.brand} {item.model}</span>) : (<span className="text-muted">N/A</span>)}</td>
                              <td><code>{item.serialNumber || 'N/A'}</code></td>
                              <td>{getStatusBadge(item.status)}</td>
                              <td>{getConditionBadge(item.conditionStatus)}</td>
                              <td>{item.location || 'N/A'}</td>
                              <td>{item.assignedToName || item.assignedTo?.fullName || item.assignedToId || <span className="text-muted">Non affecté</span>}</td>
                            </tr>
                          </OverlayTrigger>
                        ))}
                      </tbody>
                    </Table>
                  </div>
                </>
              )}
            </Card.Body>
          </Card>
        </Col>
      </Row>


    </Container>
  );
};

export default MyEquipment;
