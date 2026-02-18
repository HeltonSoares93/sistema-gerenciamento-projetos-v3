import React, { useState, useEffect } from 'react';
import { Row, Col, Card, Table, Spinner, Badge } from 'react-bootstrap';
import { dashboardService } from '../../services/api';

const Dashboard = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    loadDashboard();
  }, []);

  const loadDashboard = async () => {
    try {
      setLoading(true);
      const response = await dashboardService.getData();
      setData(response.data);
    } catch (err) {
      setError('Erro ao carregar dados do dashboard');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const getStatusColor = (status) => {
    const colors = {
      PLANEJAMENTO: 'secondary',
      EM_ANDAMENTO: 'primary',
      SUSPENSO: 'warning',
      FINALIZADO: 'success',
      CANCELADO: 'danger',
      PENDENTE: 'info',
    };
    return colors[status] || 'secondary';
  };

  if (loading) {
    return (
      <div className="text-center py-5">
        <Spinner animation="border" role="status">
          <span className="visually-hidden">Carregando...</span>
        </Spinner>
      </div>
    );
  }

  if (error) {
    return (
      <div className="alert alert-danger" role="alert">
        {error}
      </div>
    );
  }

  return (
    <div>
      <h2 className="mb-4">
        <i className="bi bi-speedometer2 me-2"></i>
        Dashboard
      </h2>

      {/* Total de Usuários */}
      <Row className="mb-4">
        <Col md={3}>
          <Card className="card-dashboard h-100 border-primary">
            <Card.Body className="text-center">
              <i className="bi bi-people display-4 text-primary"></i>
              <h3 className="mt-2">{data?.totalUsuarios || 0}</h3>
              <Card.Text className="text-muted">Total de Usuários</Card.Text>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      {/* Projetos por Status */}
      <h4 className="mb-3">
        <i className="bi bi-folder me-2"></i>
        Projetos por Status
      </h4>
      <Row className="mb-4">
        {data?.projetosPorStatus && Object.entries(data.projetosPorStatus).map(([status, count]) => (
          <Col md={2} key={status} className="mb-3">
            <Card className="card-dashboard h-100">
              <Card.Body className="text-center">
                <Badge bg={getStatusColor(status)} className="mb-2">
                  {status.replace('_', ' ')}
                </Badge>
                <h3>{count}</h3>
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>

      {/* Tarefas por Status */}
      <h4 className="mb-3">
        <i className="bi bi-list-check me-2"></i>
        Tarefas por Status
      </h4>
      <Row className="mb-4">
        {data?.tarefasPorStatus && Object.entries(data.tarefasPorStatus).map(([status, count]) => (
          <Col md={2} key={status} className="mb-3">
            <Card className="card-dashboard h-100">
              <Card.Body className="text-center">
                <Badge bg={getStatusColor(status)} className="mb-2">
                  {status.replace('_', ' ')}
                </Badge>
                <h3>{count}</h3>
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>

      <Row>
        {/* Últimos Projetos */}
        <Col md={6} className="mb-4">
          <Card>
            <Card.Header className="bg-primary text-white">
              <i className="bi bi-folder-plus me-2"></i>
              Últimos 5 Projetos Criados
            </Card.Header>
            <Card.Body className="p-0">
              <Table striped hover className="mb-0">
                <thead>
                  <tr>
                    <th>Título</th>
                    <th>Status</th>
                    <th>Tarefas</th>
                  </tr>
                </thead>
                <tbody>
                  {data?.ultimosProjetos?.map((projeto) => (
                    <tr key={projeto.id}>
                      <td>{projeto.titulo}</td>
                      <td>
                        <Badge bg={getStatusColor(projeto.status)}>
                          {projeto.status.replace('_', ' ')}
                        </Badge>
                      </td>
                      <td>{projeto.totalTarefas}</td>
                    </tr>
                  ))}
                </tbody>
              </Table>
            </Card.Body>
          </Card>
        </Col>

        {/* Últimas Tarefas */}
        <Col md={6} className="mb-4">
          <Card>
            <Card.Header className="bg-success text-white">
              <i className="bi bi-clock-history me-2"></i>
              Últimas 5 Tarefas Atualizadas
            </Card.Header>
            <Card.Body className="p-0">
              <Table striped hover className="mb-0">
                <thead>
                  <tr>
                    <th>Título</th>
                    <th>Status</th>
                    <th>Projeto</th>
                  </tr>
                </thead>
                <tbody>
                  {data?.ultimasTarefas?.map((tarefa) => (
                    <tr key={tarefa.id}>
                      <td>{tarefa.titulo}</td>
                      <td>
                        <Badge bg={getStatusColor(tarefa.status)}>
                          {tarefa.status.replace('_', ' ')}
                        </Badge>
                      </td>
                      <td>{tarefa.projeto?.titulo}</td>
                    </tr>
                  ))}
                </tbody>
              </Table>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default Dashboard;
