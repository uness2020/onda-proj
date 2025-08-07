import React, { useState, useEffect } from 'react';
import { Container, Row, Col, Card, Button, ListGroup, Spinner, Alert } from 'react-bootstrap';
import { Link } from 'react-router-dom';
import apiService from '../services/apiService';
import { toast } from 'react-toastify';

const Messagerie = () => {
    const [forums, setForums] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchForums();
    }, []);

    const fetchForums = async () => {
        try {
            setLoading(true);
            const response = await apiService.forums.getAll();
            setForums(response.data);
        } catch (error) {
            console.error('Error fetching forums:', error);
            toast.error('Failed to load forums.');
        } finally {
            setLoading(false);
        }
    };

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
                    <h2>Messagerie</h2>
                    <p className="text-muted">Discussions et communications internes.</p>
                </Col>
                <Col className="text-end">
                    <Button as={Link} to="/messagerie/new">Nouveau Sujet</Button>
                </Col>
            </Row>

            <Card>
                <Card.Header>Sujets de discussion</Card.Header>
                <ListGroup variant="flush">
                    {forums.length === 0 ? (
                        <ListGroup.Item>
                            <Alert variant="info">Aucun sujet de discussion pour le moment.</Alert>
                        </ListGroup.Item>
                    ) : (
                        forums.map(forum => (
                            <ListGroup.Item key={forum.id} action as={Link} to={`/messagerie/forum/${forum.id}`}>
                                <div className="d-flex justify-content-between">
                                    <h5 className="mb-1">{forum.title}</h5>
                                    <small>{new Date(forum.createdAt).toLocaleDateString()}</small>
                                </div>
                                <p className="mb-1">Créé par: {forum.createdByTechnicien?.firstName || 'Unknown'} {forum.createdByTechnicien?.lastName || ''}</p>
                                <small>Status: {forum.status}</small>
                            </ListGroup.Item>
                        ))
                    )}
                </ListGroup>
            </Card>
        </Container>
    );
};

export default Messagerie;
