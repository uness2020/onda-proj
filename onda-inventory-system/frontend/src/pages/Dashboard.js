import React, { useState, useEffect } from 'react';
import { Container, Row, Col, Card, Alert, Table, Badge, Spinner } from 'react-bootstrap';
import { Chart as ChartJS, CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend, ArcElement } from 'chart.js';
import { Bar, Doughnut } from 'react-chartjs-2';
import apiService from '../services/apiService';
import { toast } from 'react-toastify';

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend, ArcElement);

const Dashboard = () => {
  const [stats, setStats] = useState(null);
  const [alerts, setAlerts] = useState({});

  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      const [statsRes, alertsRes] = await Promise.all([
        apiService.dashboard.getStats(),
        apiService.dashboard.getAlerts()
      ]);

      setStats(statsRes.data);
      setAlerts(alertsRes.data);
    } catch (error) {
      console.error('Error fetching dashboard data:', error);
      toast.error('Failed to load dashboard data');
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadgeVariant = (status) => {
    switch (status?.toLowerCase()) {
      case 'new': return 'primary';
      case 'in_progress': return 'warning';
      case 'resolved': return 'success';
      case 'closed': return 'secondary';
      case 'critical': return 'danger';
      case 'high': return 'warning';
      case 'medium': return 'info';
      case 'low': return 'light';
      default: return 'secondary';
    }
  };

  const equipmentChartData = stats ? {
    labels: ['Available', 'Assigned', 'In Repair', 'Obsolete', 'Disposed'],
    datasets: [{
      label: 'Equipment Status',
      data: [
        stats.equipment.available,
        stats.equipment.assigned,
        stats.equipment.in_repair,
        stats.equipment.obsolete,
        stats.equipment.disposed
      ],
      backgroundColor: [
        '#28a745',
        '#17a2b8',
        '#ffc107',
        '#6c757d',
        '#dc3545'
      ]
    }]
  } : null;



  if (loading) {
    return (
      <Container className="d-flex justify-content-center align-items-center" style={{ minHeight: '400px' }}>
        <Spinner animation="border" role="status">
          <span className="visually-hidden">Loading...</span>
        </Spinner>
      </Container>
    );
  }

  return (
    <Container fluid>
      <Row className="mb-4">
        <Col>
          <h2>Dashboard</h2>
          <p className="text-muted">Overview of your IT inventory system</p>
        </Col>
      </Row>

      {/* System Alerts */}
      {Object.keys(alerts).length > 0 && (
        <Row className="mb-4">
          <Col>
            <h5>System Alerts</h5>
            {Object.entries(alerts).map(([key, alert]) => (
              <Alert key={key} variant="warning" className="d-flex align-items-center">
                <i className="bi bi-exclamation-triangle-fill me-2"></i>
                <div>
                  <strong>{alert.count}</strong> - {alert.message}
                </div>
              </Alert>
            ))}
          </Col>
        </Row>
      )}

      {/* Statistics Cards */}
      <Row className="mb-4">
        <Col md={3}>
          <Card className="text-center h-100">
            <Card.Body>
              <i className="bi bi-laptop display-4 text-primary"></i>
              <h3 className="mt-2">{stats?.equipment?.total || 0}</h3>
              <p className="text-muted">Total Equipment</p>
              <small className="text-success">
                {stats?.equipment?.available || 0} Available
              </small>
            </Card.Body>
          </Card>
        </Col>
        <Col md={3}>
          <Card className="text-center h-100">
            <Card.Body>
              <i className="bi bi-ticket-perforated display-4 text-warning"></i>
              <h3 className="mt-2">{stats?.tickets?.total || 0}</h3>
              <p className="text-muted">Total Tickets</p>
              <small className="text-danger">
                {(stats?.tickets?.new || 0) + (stats?.tickets?.in_progress || 0)} Open
              </small>
            </Card.Body>
          </Card>
        </Col>
        <Col md={3}>
          <Card className="text-center h-100">
            <Card.Body>
              <i className="bi bi-people display-4 text-info"></i>
              <h3 className="mt-2">{stats?.users?.total || 0}</h3>
              <p className="text-muted">Total Techniciens</p>
              <small className="text-success">
                {stats?.users?.active || 0} Techniciens actifs
              </small>
            </Card.Body>
          </Card>
        </Col>
        <Col md={3}>
          <Card className="text-center h-100">
            <Card.Body>
              <i className="bi bi-tags display-4 text-secondary"></i>
              <h3 className="mt-2">{stats?.categories || 0}</h3>
              <p className="text-muted">Categories</p>
              <small className="text-muted">Equipment types</small>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      {/* Charts */}
      <Row className="mb-4">
        <Col md={6}>
          <Card>
            <Card.Header>
              <h5>Equipment Status Distribution</h5>
            </Card.Header>
            <Card.Body>
              {equipmentChartData && (
                <Doughnut 
                  data={equipmentChartData}
                  options={{
                    responsive: true,
                    plugins: {
                      legend: {
                        position: 'bottom',
                      },
                    },
                  }}
                />
              )}
            </Card.Body>
          </Card>
        </Col>

      </Row>


    </Container>
  );
};

export default Dashboard;
