import React, { useState, useEffect } from 'react';
import { Container, Row, Col, Card, Form, Button, Spinner } from 'react-bootstrap';
import { useNavigate, Link } from 'react-router-dom';
import apiService from '../services/apiService';
import { toast } from 'react-toastify';
import { useAuth } from '../contexts/AuthContext';

const NewForum = () => {
    const navigate = useNavigate();
    const { user } = useAuth();
    const [title, setTitle] = useState('');
    const [equipment, setEquipment] = useState('');
    const [recipient, setRecipient] = useState('');
    const [details, setDetails] = useState('');
    const [loading, setLoading] = useState(false);
    const [stock, setStock] = useState([]);
    const [stockLoading, setStockLoading] = useState(true);

    useEffect(() => {
        const fetchStock = async () => {
            try {
                setStockLoading(true);
                const response = await apiService.equipment.getByStatus('AVAILABLE');
                setStock(response.data);
            } catch (error) {
                toast.error("Erreur lors du chargement du stock.");
            } finally {
                setStockLoading(false);
            }
        };
        fetchStock();
    }, []);

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!title.trim() || !equipment.trim() || !recipient.trim()) {
            toast.error('Le titre, l\'équipement et le destinataire sont requis.');
            return;
        }
        // Compose structured message
        const message = `Le technicien ${user.fullName || user.username} (ID: ${user.id}) a pris l'équipement : ${equipment} et l'a remis à : ${recipient}. ${details ? '\nDétails : ' + details : ''}`;
        try {
            setLoading(true);
            const forumData = { title, message, userId: user.id };
            const response = await apiService.forums.create(forumData);
            toast.success('Sujet créé avec succès!');
            navigate(`/messagerie/forum/${response.data.id}`);
        } catch (error) {
            console.error('Error creating forum:', error);
            toast.error('Failed to create forum.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <Container fluid>
            <Row className="mb-4">
                <Col>
                    <Link to="/messagerie">{'<'} Retour à la liste</Link>
                    <h2 className="mt-2">Créer un nouveau sujet de discussion</h2>
                </Col>
            </Row>

            <Card>
                <Card.Body>
                    <Form onSubmit={handleSubmit}>
                        <Form.Group className="mb-3">
                            <Form.Label>Titre du sujet</Form.Label>
                            <Form.Control
                                type="text"
                                value={title}
                                onChange={e => setTitle(e.target.value)}
                                placeholder="Entrez un titre clair et concis"
                                required
                            />
                        </Form.Group>

                        <Form.Group className="mb-3">
                            <Form.Label>Technicien</Form.Label>
                            <Form.Control type="text" value={user.fullName || user.username || 'N/A'} disabled readOnly />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>ID Technicien</Form.Label>
                            <Form.Control type="text" value={user.id} disabled readOnly />
                        </Form.Group>
                        <div className="mb-3">
                            <Form.Label>Stock disponible</Form.Label>
                            {stockLoading ? (
                                <div>Chargement du stock...</div>
                            ) : stock.length > 0 ? (
                                <div style={{ maxHeight: 200, overflowY: 'auto', border: '1px solid #eee', borderRadius: 4 }}>
                                    <table className="table table-sm table-bordered mb-2">
                                        <thead>
                                            <tr>
                                                <th>Nom</th>
                                                <th>Référence</th>
                                                <th>Catégorie</th>
                                                <th>Action</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            {stock.map(item => (
                                                <tr key={item.id}>
                                                    <td>{item.name}</td>
                                                    <td>{item.assetTag}</td>
                                                    <td>{item.category?.name || '-'}</td>
                                                    <td>
                                                        <Button size="sm" variant="outline-primary" onClick={() => setEquipment(item.name + ' (' + item.assetTag + ')')}>Sélectionner</Button>
                                                    </td>
                                                </tr>
                                            ))}
                                        </tbody>
                                    </table>
                                </div>
                            ) : (
                                <div>Aucun équipement disponible.</div>
                            )}
                        </div>
                        <Form.Group className="mb-3">
                            <Form.Label>Équipement sélectionné</Form.Label>
                            <Form.Control
                                type="text"
                                value={equipment}
                                onChange={e => setEquipment(e.target.value)}
                                placeholder="Nom ou référence de l'équipement"
                                required
                            />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Destinataire</Form.Label>
                            <Form.Control
                                type="text"
                                value={recipient}
                                onChange={e => setRecipient(e.target.value)}
                                placeholder="Nom ou ID du destinataire"
                                required
                            />
                        </Form.Group>
                        <Form.Group className="mb-3">
                            <Form.Label>Détails supplémentaires (optionnel)</Form.Label>
                            <Form.Control
                                as="textarea"
                                rows={3}
                                value={details}
                                onChange={e => setDetails(e.target.value)}
                                placeholder="Ajoutez des détails si nécessaire"
                            />
                        </Form.Group>

                        <Button type="submit" disabled={loading}>
                            {loading ? <Spinner as="span" animation="border" size="sm" /> : 'Créer le sujet'}
                        </Button>
                    </Form>
                </Card.Body>
            </Card>
        </Container>
    );
};

export default NewForum;
