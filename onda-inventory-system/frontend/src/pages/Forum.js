import React, { useState, useEffect, useRef } from 'react';
import { Container, Row, Col, Card, Form, Button, ListGroup, Spinner, Alert } from 'react-bootstrap';
import { useParams, Link } from 'react-router-dom';
import apiService from '../services/apiService';
import { toast } from 'react-toastify';
import { useAuth } from '../contexts/AuthContext';

const Forum = () => {
    const { id } = useParams();
    const { user } = useAuth();
    const [forum, setForum] = useState(null);
    const [messages, setMessages] = useState([]);
    const [newMessage, setNewMessage] = useState('');
    const [loading, setLoading] = useState(true);
    const [posting, setPosting] = useState(false);
    const messagesEndRef = useRef(null);

    const scrollToBottom = () => {
        messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
    }

    useEffect(() => {
        fetchForumAndMessages();
    }, [id]);

    useEffect(() => {
        scrollToBottom();
    }, [messages]);

    const fetchForumAndMessages = async () => {
        try {
            setLoading(true);
            const forumRes = await apiService.forums.getById(id);
            setForum(forumRes.data);
            // Assuming the messages are nested in the forum response
            setMessages(forumRes.data.messages || []);
        } catch (error) {
            console.error('Error fetching forum:', error);
            toast.error('Failed to load forum details.');
        } finally {
            setLoading(false);
        }
    };

    const handlePostReply = async (e) => {
        e.preventDefault();
        if (!newMessage.trim()) return;

        try {
            setPosting(true);
            const replyData = { message: newMessage, userId: user.id };
            const response = await apiService.forums.postReply(id, replyData);
            setMessages([...messages, response.data]);
            setNewMessage('');
        } catch (error) {
            console.error('Error posting reply:', error);
            toast.error('Failed to post reply.');
        } finally {
            setPosting(false);
        }
    };

    if (loading) {
        return <Container className="d-flex justify-content-center align-items-center" style={{ minHeight: '400px' }}><Spinner animation="border" /></Container>;
    }

    if (!forum) {
        return <Container><Alert variant="danger">Forum not found.</Alert></Container>;
    }

    return (
        <Container fluid>
            <Row className="mb-4">
                <Col>
                    <Link to="/messagerie">{'<'} Retour à la liste</Link>
                    <h2 className="mt-2">{forum.title}</h2>
                    <p className="text-muted">Sujet créé par {forum.createdByTechnicien.firstName} {forum.createdByTechnicien.lastName} le {new Date(forum.createdAt).toLocaleString()}</p>
                </Col>
            </Row>

            <Card>
                <Card.Body style={{ maxHeight: '60vh', overflowY: 'auto' }}>
                    <ListGroup variant="flush">
                        {messages.map(msg => (
                            <ListGroup.Item key={msg.id} className="mb-3 border-0">
                                <div className={`d-flex ${msg.technicien.id === user.id ? 'justify-content-end' : ''}`}>
                                    <Card style={{ maxWidth: '70%' }} bg={msg.technicien.id === user.id ? 'primary' : 'light'} text={msg.technicien.id === user.id ? 'white' : 'dark'}>
                                        <Card.Body>
                                            <Card.Title as="h6">{msg.technicien.firstName} {msg.technicien.lastName}</Card.Title>
                                            <Card.Text>{msg.message}</Card.Text>
                                            <small className="text-end d-block">{new Date(msg.createdAt).toLocaleTimeString()}</small>
                                        </Card.Body>
                                    </Card>
                                </div>
                            </ListGroup.Item>
                        ))}
                         <div ref={messagesEndRef} />
                    </ListGroup>
                </Card.Body>
                <Card.Footer>
                    <Form onSubmit={handlePostReply}>
                        <Row>
                            <Col>
                                <Form.Control 
                                    as="textarea" 
                                    rows={2}
                                    value={newMessage}
                                    onChange={e => setNewMessage(e.target.value)}
                                    placeholder="Écrire un message..."
                                    required
                                />
                            </Col>
                            <Col xs="auto">
                                <Button type="submit" disabled={posting}>
                                    {posting ? <Spinner as="span" animation="border" size="sm" /> : 'Envoyer'}
                                </Button>
                            </Col>
                        </Row>
                    </Form>
                </Card.Footer>
            </Card>
        </Container>
    );
};

export default Forum;
