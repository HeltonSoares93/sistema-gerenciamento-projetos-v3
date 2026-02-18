import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { Container, Row, Col, Card, Form, Button, Alert, Spinner } from 'react-bootstrap';
import { authService } from '../services/api';

const RecuperarSenha = () => {
  const [email, setEmail] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [enviado, setEnviado] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setMessage('');
    setLoading(true);

    try {
      await authService.recuperarSenha({ email });
      setMessage('Email de recuperação enviado! Verifique sua caixa de entrada.');
      setEnviado(true);
    } catch (err) {
      setError(err.response?.data?.message || 'Erro ao solicitar recuperação de senha.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Container className="mt-5">
      <Row className="justify-content-center">
        <Col md={6} lg={5}>
          <Card className="shadow">
            <Card.Body className="p-5">
              <div className="text-center mb-4">
                <i className="bi bi-key display-4 text-primary"></i>
                <h2 className="mt-3">Recuperar Senha</h2>
                <p className="text-muted">
                  Informe seu email para receber instruções de recuperação
                </p>
              </div>

              {error && (
                <Alert variant="danger" dismissible onClose={() => setError('')}>
                  {error}
                </Alert>
              )}

              {message && (
                <Alert variant="success" dismissible onClose={() => setMessage('')}>
                  {message}
                </Alert>
              )}

              {!enviado ? (
                <Form onSubmit={handleSubmit}>
                  <Form.Group className="mb-4">
                    <Form.Label>Email</Form.Label>
                    <Form.Control
                      type="email"
                      placeholder="seu@email.com"
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      required
                    />
                  </Form.Group>

                  <Button
                    variant="primary"
                    type="submit"
                    className="w-100 mb-3"
                    disabled={loading}
                  >
                    {loading ? (
                      <>
                        <Spinner animation="border" size="sm" className="me-2" />
                        Enviando...
                      </>
                    ) : (
                      'Enviar Email'
                    )}
                  </Button>
                </Form>
              ) : (
                <div className="text-center">
                  <p className="text-muted">
                    Se o email informado estiver cadastrado, você receberá as instruções em breve.
                  </p>
                </div>
              )}

              <hr className="my-4" />

              <div className="text-center">
                <Link to="/login" className="text-decoration-none">
                  <i className="bi bi-arrow-left me-2"></i>
                  Voltar para login
                </Link>
              </div>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </Container>
  );
};

export default RecuperarSenha;
