import React, { useState, useEffect } from 'react';
import { Container, Row, Col, Card, Button, Form, Table, Spinner } from 'react-bootstrap';
import { toast } from 'react-toastify';
import apiService from '../services/apiService';

const Reports = () => {
  const [loading, setLoading] = useState(false);
  const [equipmentStats, setEquipmentStats] = useState(null);
  const [ticketStats, setTicketStats] = useState(null);
  const [reportData, setReportData] = useState([]);
  const [reportType, setReportType] = useState('equipment');
  const [dateRange, setDateRange] = useState({
    startDate: '',
    endDate: ''
  });

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = async () => {
    try {
      setLoading(true);
      const equipmentRes = await apiService.equipment.getStats();
      
      setEquipmentStats(equipmentRes.data);
      // setTicketStats(ticketRes.data); // Commented out until tickets API is implemented
    } catch (error) {
      console.error('Error fetching stats:', error);
      toast.error('Failed to load report data');
    } finally {
      setLoading(false);
    }
  };

  const generateReport = async () => {
    try {
      setLoading(true);
      let response;
      
      switch (reportType) {
        case 'equipment':
          response = await apiService.equipment.getAll();
          setReportData(response.data.content || response.data);
          break;
        case 'tickets':
          response = await apiService.tickets.getAll();
          setReportData(response.data.content || response.data);
          break;
        case 'warranty':
          response = await apiService.equipment.getWarrantyExpiring(30);
          setReportData(response.data);
          break;
        default:
          break;
      }
      
      toast.success('Report generated successfully');
    } catch (error) {
      console.error('Error generating report:', error);
      toast.error('Failed to generate report');
    } finally {
      setLoading(false);
    }
  };

  const exportToCSV = () => {
    if (reportData.length === 0) {
      toast.warning('No data to export');
      return;
    }

    let csvContent = '';
    let headers = [];
    
    if (reportType === 'equipment') {
      headers = ['Asset Tag', 'Name', 'Category', 'Brand', 'Model', 'Status', 'Location'];
      csvContent = headers.join(',') + '\n';
      
      reportData.forEach(item => {
        const row = [
          item.assetTag,
          item.name,
          item.category?.name || '',
          item.brand || '',
          item.model || '',
          item.status,
          item.location || ''
        ];
        csvContent += row.join(',') + '\n';
      });
    } else if (reportType === 'tickets') {
      headers = ['Ticket Number', 'Title', 'Priority', 'Status', 'Created Date'];
      csvContent = headers.join(',') + '\n';
      
      reportData.forEach(item => {
        const row = [
          item.ticketNumber,
          item.title,
          item.priority,
          item.status,
          new Date(item.createdAt).toLocaleDateString()
        ];
        csvContent += row.join(',') + '\n';
      });
    }

    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    link.setAttribute('href', url);
    link.setAttribute('download', `${reportType}_report_${new Date().toISOString().split('T')[0]}.csv`);
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    
    toast.success('Report exported successfully');
  };

  return (
    <Container fluid>
      <Row className="mb-4">
        <Col>
          <h2>Reports & Analytics</h2>
          <p className="text-muted">Generate and export system reports</p>
        </Col>
      </Row>

      {/* Statistics Cards */}
      <Row className="mb-4">
        <Col md={6}>
          <Card>
            <Card.Header>
              <h5>Equipment Statistics</h5>
            </Card.Header>
            <Card.Body>
              {equipmentStats ? (
                <Row>
                  <Col xs={6}>
                    <div className="text-center">
                      <h3 className="text-success">{equipmentStats.available}</h3>
                      <small>Available</small>
                    </div>
                  </Col>
                  <Col xs={6}>
                    <div className="text-center">
                      <h3 className="text-info">{equipmentStats.assigned}</h3>
                      <small>Assigned</small>
                    </div>
                  </Col>
                  <Col xs={6}>
                    <div className="text-center">
                      <h3 className="text-warning">{equipmentStats.in_repair}</h3>
                      <small>In Repair</small>
                    </div>
                  </Col>
                  <Col xs={6}>
                    <div className="text-center">
                      <h3 className="text-secondary">{equipmentStats.obsolete}</h3>
                      <small>Obsolete</small>
                    </div>
                  </Col>
                </Row>
              ) : (
                <Spinner animation="border" size="sm" />
              )}
            </Card.Body>
          </Card>
        </Col>

      </Row>

      {/* Report Generation */}
      <Card className="mb-4">
        <Card.Header>
          <h5>Generate Reports</h5>
        </Card.Header>
        <Card.Body>
          <Row className="mb-3">
            <Col md={4}>
              <Form.Group>
                <Form.Label>Report Type</Form.Label>
                <Form.Select
                  value={reportType}
                  onChange={(e) => setReportType(e.target.value)}
                >
                  <option value="equipment">Equipment Report</option>
                  <option value="tickets">Tickets Report</option>
                  <option value="warranty">Warranty Expiring Report</option>
                </Form.Select>
              </Form.Group>
            </Col>
            <Col md={3}>
              <Form.Group>
                <Form.Label>Start Date</Form.Label>
                <Form.Control
                  type="date"
                  value={dateRange.startDate}
                  onChange={(e) => setDateRange({...dateRange, startDate: e.target.value})}
                />
              </Form.Group>
            </Col>
            <Col md={3}>
              <Form.Group>
                <Form.Label>End Date</Form.Label>
                <Form.Control
                  type="date"
                  value={dateRange.endDate}
                  onChange={(e) => setDateRange({...dateRange, endDate: e.target.value})}
                />
              </Form.Group>
            </Col>
            <Col md={2} className="d-flex align-items-end">
              <Button
                variant="primary"
                onClick={generateReport}
                disabled={loading}
                className="w-100"
              >
                {loading ? <Spinner animation="border" size="sm" /> : 'Generate'}
              </Button>
            </Col>
          </Row>
          
          {reportData.length > 0 && (
            <div className="d-flex justify-content-between align-items-center mb-3">
              <span>Found {reportData.length} records</span>
              <Button variant="success" onClick={exportToCSV}>
                <i className="bi bi-download me-2"></i>
                Export CSV
              </Button>
            </div>
          )}
        </Card.Body>
      </Card>

      {/* Report Data Table */}
      {reportData.length > 0 && (
        <Card>
          <Card.Header>
            <h5>Report Data</h5>
          </Card.Header>
          <Card.Body>
            <Table responsive hover>
              <thead>
                <tr>
                  {reportType === 'equipment' && (
                    <>
                      <th>Asset Tag</th>
                      <th>Name</th>
                      <th>Category</th>
                      <th>Status</th>
                      <th>Location</th>
                    </>
                  )}
                  {reportType === 'tickets' && (
                    <>
                      <th>Ticket #</th>
                      <th>Title</th>
                      <th>Priority</th>
                      <th>Status</th>
                      <th>Created</th>
                    </>
                  )}
                  {reportType === 'warranty' && (
                    <>
                      <th>Asset Tag</th>
                      <th>Name</th>
                      <th>Warranty Expiry</th>
                      <th>Days Remaining</th>
                    </>
                  )}
                </tr>
              </thead>
              <tbody>
                {reportData.slice(0, 50).map((item, index) => (
                  <tr key={index}>
                    {reportType === 'equipment' && (
                      <>
                        <td>{item.assetTag}</td>
                        <td>{item.name}</td>
                        <td>{item.category?.name}</td>
                        <td>{item.status}</td>
                        <td>{item.location}</td>
                      </>
                    )}
                    {reportType === 'tickets' && (
                      <>
                        <td>{item.ticketNumber}</td>
                        <td>{item.title}</td>
                        <td>{item.priority}</td>
                        <td>{item.status}</td>
                        <td>{new Date(item.createdAt).toLocaleDateString()}</td>
                      </>
                    )}
                    {reportType === 'warranty' && (
                      <>
                        <td>{item.assetTag}</td>
                        <td>{item.name}</td>
                        <td>{item.warrantyExpiry}</td>
                        <td>
                          {Math.ceil((new Date(item.warrantyExpiry) - new Date()) / (1000 * 60 * 60 * 24))} days
                        </td>
                      </>
                    )}
                  </tr>
                ))}
              </tbody>
            </Table>
            {reportData.length > 50 && (
              <div className="text-center mt-3">
                <small className="text-muted">Showing first 50 records. Export CSV for complete data.</small>
              </div>
            )}
          </Card.Body>
        </Card>
      )}
    </Container>
  );
};

export default Reports;
