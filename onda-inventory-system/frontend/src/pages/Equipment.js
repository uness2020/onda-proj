import React, { useState, useEffect } from 'react';
import { Container, Row, Col, Card, Table, Button, Form, Modal, Badge, Spinner, InputGroup } from 'react-bootstrap';
import { toast } from 'react-toastify';
import apiService from '../services/apiService';
import { useAuth } from '../contexts/AuthContext';

const Equipment = () => {
  const [equipment, setEquipment] = useState([]);
  const [categories, setCategories] = useState([]);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [editingEquipment, setEditingEquipment] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [categoryFilter, setCategoryFilter] = useState('');
  
  const { hasRole } = useAuth();

  const [formData, setFormData] = useState({
    assetTag: '',
    name: '',
    description: '',
    categoryId: '',
    brand: '',
    model: '',
    serialNumber: '',
    purchaseDate: '',
    purchasePrice: '',
    warrantyExpiry: '',
    status: 'AVAILABLE',
    conditionStatus: 'GOOD',
    location: '',
    assignedToId: '',
    notes: ''
  });

  const [selectedImage, setSelectedImage] = useState(null);
  const [imagePreview, setImagePreview] = useState(null);

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      setLoading(true);
      const [equipmentRes, categoriesRes, usersRes] = await Promise.all([
        apiService.equipment.getAll(),
        apiService.categories.getAll(),
        hasRole('TECHNICIAN') ? apiService.users.getAll() : Promise.resolve({ data: [] })
      ]);
      
      setEquipment(equipmentRes.data.content || equipmentRes.data);
      setCategories(categoriesRes.data);
      setUsers(usersRes.data.content || usersRes.data);
    } catch (error) {
      console.error('Error fetching data:', error);
      toast.error('Failed to load equipment data');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const equipmentData = {
        ...formData,
        category: formData.categoryId ? { id: formData.categoryId } : null,
        purchasePrice: formData.purchasePrice ? parseFloat(formData.purchasePrice) : null
      };

      let savedEquipment;
      if (editingEquipment) {
        savedEquipment = await apiService.equipment.update(editingEquipment.id, equipmentData);
        toast.success('Equipment updated successfully');
      } else {
        savedEquipment = await apiService.equipment.create(equipmentData);
        toast.success('Equipment created successfully');
      }
      
      // Upload image if selected
      if (selectedImage && savedEquipment.data) {
        try {
          const formData = new FormData();
          formData.append('file', selectedImage);
          formData.append('entityType', 'EQUIPMENT');
          formData.append('entityId', savedEquipment.data.id);
          formData.append('description', 'Equipment Image');
          
          await apiService.attachments.upload(formData);
          toast.success('Equipment image uploaded successfully');
        } catch (imageError) {
          console.error('Error uploading image:', imageError);
          toast.warning('Equipment saved but image upload failed');
        }
      }
      
      setShowModal(false);
      resetForm();
      fetchData();
    } catch (error) {
      console.error('Error saving equipment:', error);
      toast.error(error.response?.data?.message || 'Failed to save equipment');
    }
  };

  const handleEdit = (item) => {
    setEditingEquipment(item);
    setFormData({
      assetTag: item.assetTag || '',
      name: item.name || '',
      description: item.description || '',
      categoryId: item.category?.id || '',
      brand: item.brand || '',
      model: item.model || '',
      serialNumber: item.serialNumber || '',
      purchaseDate: item.purchaseDate || '',
      purchasePrice: item.purchasePrice || '',
      warrantyExpiry: item.warrantyExpiry || '',
      status: item.status || 'AVAILABLE',
      conditionStatus: item.conditionStatus || 'GOOD',
      location: item.location || '',
      assignedToId: item.assignedToId || '',
      notes: item.notes || ''
    });
    setShowModal(true);
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this equipment?')) {
      try {
        await apiService.equipment.delete(id);
        toast.success('Equipment deleted successfully');
        fetchData();
      } catch (error) {
        console.error('Error deleting equipment:', error);
        toast.error('Failed to delete equipment');
      }
    }
  };

  const handleAssign = async (equipmentId, userId) => {
    try {
      await apiService.equipment.assign(equipmentId, userId);
      toast.success('Equipment assigned successfully');
      fetchData();
    } catch (error) {
      console.error('Error assigning equipment:', error);
      toast.error('Failed to assign equipment');
    }
  };

  const handleImageChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      // Validate file type
      if (!file.type.startsWith('image/')) {
        toast.error('Please select a valid image file');
        return;
      }
      
      // Validate file size (max 5MB)
      if (file.size > 5 * 1024 * 1024) {
        toast.error('Image size should be less than 5MB');
        return;
      }
      
      setSelectedImage(file);
      
      // Create preview
      const reader = new FileReader();
      reader.onload = (e) => {
        setImagePreview(e.target.result);
      };
      reader.readAsDataURL(file);
    }
  };

  const removeImage = () => {
    setSelectedImage(null);
    setImagePreview(null);
    // Reset file input
    const fileInput = document.getElementById('equipmentImage');
    if (fileInput) fileInput.value = '';
  };

  const resetForm = () => {
    setFormData({
      assetTag: '',
      name: '',
      description: '',
      categoryId: '',
      brand: '',
      model: '',
      serialNumber: '',
      purchaseDate: '',
      purchasePrice: '',
      warrantyExpiry: '',
      status: 'AVAILABLE',
      conditionStatus: 'GOOD',
      location: '',
      assignedToId: '',
      notes: ''
    });
    setEditingEquipment(null);
    setSelectedImage(null);
    setImagePreview(null);
  };

  const getStatusBadge = (status) => {
    const variants = {
      AVAILABLE: 'success',
      ASSIGNED: 'info',
      IN_REPAIR: 'warning',
      OBSOLETE: 'secondary',
      DISPOSED: 'danger'
    };
    return <Badge bg={variants[status] || 'secondary'}>{status}</Badge>;
  };

  const filteredEquipment = equipment.filter(item => {
    const matchesSearch = !searchTerm || 
      item.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      item.assetTag.toLowerCase().includes(searchTerm.toLowerCase()) ||
      item.brand?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      item.model?.toLowerCase().includes(searchTerm.toLowerCase());
    
    const matchesStatus = !statusFilter || item.status === statusFilter;
    const matchesCategory = !categoryFilter || item.category?.id.toString() === categoryFilter;
    
    return matchesSearch && matchesStatus && matchesCategory;
  });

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
          <div className="d-flex justify-content-between align-items-center">
            <div>
              <h2>Equipment Management</h2>
              <p className="text-muted">Manage your IT equipment inventory</p>
            </div>
            {hasRole('TECHNICIAN') && (
              <Button variant="primary" onClick={() => setShowModal(true)}>
                <i className="bi bi-plus-circle me-2"></i>
                Add Equipment
              </Button>
            )}
          </div>
        </Col>
      </Row>

      {/* Filters */}
      <Row className="mb-4">
        <Col md={4}>
          <InputGroup>
            <InputGroup.Text><i className="bi bi-search"></i></InputGroup.Text>
            <Form.Control
              type="text"
              placeholder="Search equipment..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />
          </InputGroup>
        </Col>
        <Col md={3}>
          <Form.Select
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
          >
            <option value="">All Status</option>
            <option value="AVAILABLE">Available</option>
            <option value="ASSIGNED">Assigned</option>
            <option value="IN_REPAIR">In Repair</option>
            <option value="OBSOLETE">Obsolete</option>
            <option value="DISPOSED">Disposed</option>
          </Form.Select>
        </Col>
        <Col md={3}>
          <Form.Select
            value={categoryFilter}
            onChange={(e) => setCategoryFilter(e.target.value)}
          >
            <option value="">All Categories</option>
            {categories.map(category => (
              <option key={category.id} value={category.id}>
                {category.name}
              </option>
            ))}
          </Form.Select>
        </Col>
      </Row>

      {/* Equipment Table */}
      <Card>
        <Card.Body>
          <Table responsive hover>
            <thead>
              <tr>
                <th>Asset Tag</th>
                <th>Name</th>
                <th>Category</th>
                <th>Brand/Model</th>
                <th>Status</th>
                <th>Assigned To</th>
                <th>Location</th>
                {hasRole('TECHNICIAN') && <th>Actions</th>}
              </tr>
            </thead>
            <tbody>
              {filteredEquipment.map((item) => (
                <tr key={item.id}>
                  <td><strong>{item.assetTag}</strong></td>
                  <td>{item.name}</td>
                  <td>{item.category?.name}</td>
                  <td>{item.brand} {item.model}</td>
                  <td>{getStatusBadge(item.status)}</td>
                  <td>{item.assignedTo?.fullName || '-'}</td>
                  <td>{item.location || '-'}</td>
                  {hasRole('TECHNICIAN') && (
                    <td>
                      <Button
                        variant="outline-primary"
                        size="sm"
                        className="me-2"
                        onClick={() => handleEdit(item)}
                      >
                        <i className="bi bi-pencil"></i>
                      </Button>
                      {hasRole('ADMIN') && (
                        <Button
                          variant="outline-danger"
                          size="sm"
                          onClick={() => handleDelete(item.id)}
                        >
                          <i className="bi bi-trash"></i>
                        </Button>
                      )}
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </Table>
          
          {filteredEquipment.length === 0 && (
            <div className="text-center py-4">
              <p className="text-muted">No equipment found</p>
            </div>
          )}
        </Card.Body>
      </Card>

      {/* Add/Edit Modal */}
      <Modal show={showModal} onHide={() => setShowModal(false)} size="lg">
        <Modal.Header closeButton>
          <Modal.Title>
            {editingEquipment ? 'Edit Equipment' : 'Add New Equipment'}
          </Modal.Title>
        </Modal.Header>
        <Form onSubmit={handleSubmit}>
          <Modal.Body>
            <Row>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Asset Tag *</Form.Label>
                  <Form.Control
                    type="text"
                    value={formData.assetTag}
                    onChange={(e) => setFormData({...formData, assetTag: e.target.value})}
                    required
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Name *</Form.Label>
                  <Form.Control
                    type="text"
                    value={formData.name}
                    onChange={(e) => setFormData({...formData, name: e.target.value})}
                    required
                  />
                </Form.Group>
              </Col>
            </Row>
            
            <Row>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Category</Form.Label>
                  <Form.Select
                    value={formData.categoryId}
                    onChange={(e) => setFormData({...formData, categoryId: e.target.value})}
                  >
                    <option value="">Select Category</option>
                    {categories.map(category => (
                      <option key={category.id} value={category.id}>
                        {category.name}
                      </option>
                    ))}
                  </Form.Select>
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Status</Form.Label>
                  <Form.Select
                    value={formData.status}
                    onChange={(e) => setFormData({...formData, status: e.target.value})}
                  >
                    <option value="AVAILABLE">Available</option>
                    <option value="ASSIGNED">Assigned</option>
                    <option value="IN_REPAIR">In Repair</option>
                    <option value="OBSOLETE">Obsolete</option>
                    <option value="DISPOSED">Disposed</option>
                  </Form.Select>
                </Form.Group>
              </Col>
            </Row>

            <Row>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Assigned To</Form.Label>
                  <Form.Select
                    value={formData.assignedToId}
                    onChange={(e) => setFormData({...formData, assignedToId: e.target.value})}
                  >
                    <option value="">Unassigned</option>
                    {users.map(user => (
                      <option key={user.id} value={user.id}>
                        {user.firstName} {user.lastName} ({user.username})
                      </option>
                    ))}
                  </Form.Select>
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Condition</Form.Label>
                  <Form.Select
                    value={formData.conditionStatus}
                    onChange={(e) => setFormData({...formData, conditionStatus: e.target.value})}
                  >
                    <option value="GOOD">Good</option>
                    <option value="FAIR">Fair</option>
                    <option value="POOR">Poor</option>
                    <option value="BROKEN">Broken</option>
                  </Form.Select>
                </Form.Group>
              </Col>
            </Row>

            <Row>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Brand</Form.Label>
                  <Form.Control
                    type="text"
                    value={formData.brand}
                    onChange={(e) => setFormData({...formData, brand: e.target.value})}
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Model</Form.Label>
                  <Form.Control
                    type="text"
                    value={formData.model}
                    onChange={(e) => setFormData({...formData, model: e.target.value})}
                  />
                </Form.Group>
              </Col>
            </Row>

            <Form.Group className="mb-3">
              <Form.Label>Description</Form.Label>
              <Form.Control
                as="textarea"
                rows={3}
                value={formData.description}
                onChange={(e) => setFormData({...formData, description: e.target.value})}
              />
            </Form.Group>

            {/* Equipment Image Upload */}
            <Form.Group className="mb-3">
              <Form.Label>
                <i className="fas fa-camera me-2"></i>
                Equipment Image
              </Form.Label>
              <div className="d-flex flex-column">
                <Form.Control
                  id="equipmentImage"
                  type="file"
                  accept="image/*"
                  onChange={handleImageChange}
                  className="mb-2"
                />
                <small className="text-muted mb-2">
                  Supported formats: JPG, PNG, GIF. Max size: 5MB
                </small>
                
                {imagePreview && (
                  <div className="position-relative d-inline-block" style={{ maxWidth: '200px' }}>
                    <img
                      src={imagePreview}
                      alt="Equipment preview"
                      className="img-thumbnail"
                      style={{ maxWidth: '100%', maxHeight: '150px', objectFit: 'cover' }}
                    />
                    <Button
                      variant="danger"
                      size="sm"
                      className="position-absolute top-0 end-0 m-1"
                      onClick={removeImage}
                      style={{ padding: '2px 6px' }}
                    >
                      <i className="fas fa-times"></i>
                    </Button>
                  </div>
                )}
              </div>
            </Form.Group>

            <Form.Group className="mb-3">
              <Form.Label>Location</Form.Label>
              <Form.Control
                type="text"
                value={formData.location}
                onChange={(e) => setFormData({...formData, location: e.target.value})}
              />
            </Form.Group>
          </Modal.Body>
          <Modal.Footer>
            <Button variant="secondary" onClick={() => setShowModal(false)}>
              Cancel
            </Button>
            <Button variant="primary" type="submit">
              {editingEquipment ? 'Update' : 'Create'}
            </Button>
          </Modal.Footer>
        </Form>
      </Modal>
    </Container>
  );
};

export default Equipment;
