import React, { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Alert, Spinner, Badge } from 'react-bootstrap';
import { tarefaService, projetoService, usuarioService } from '../../services/api';
import { useAuth } from '../../contexts/AuthContext';

const TarefaList = () => {
  const { canEditTarefa, canDeleteTarefa } = useAuth();
  const [tarefas, setTarefas] = useState([]);
  const [projetos, setProjetos] = useState([]);
  const [usuarios, setUsuarios] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [editingTarefa, setEditingTarefa] = useState(null);
  const [formData, setFormData] = useState({
    titulo: '',
    descricao: '',
    responsavelId: '',
    projetoId: '',
    status: 'PLANEJAMENTO',
    justificativaPendencia: '',
    executoresIds: []
  });
  const [formErrors, setFormErrors] = useState({});
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [tarefaToDelete, setTarefaToDelete] = useState(null);
  const [statusFilter, setStatusFilter] = useState('');
  const [projetoFilter, setProjetoFilter] = useState('');

  useEffect(() => {
    loadData();
  }, [statusFilter, projetoFilter]);

  const loadData = async () => {
    try {
      setLoading(true);
      const [projetosRes, usuariosRes] = await Promise.all([
        projetoService.getAll(),
        usuarioService.getAll()
      ]);
      setProjetos(projetosRes.data);
      setUsuarios(usuariosRes.data);
      
      let tarefasRes;
      if (projetoFilter) {
        tarefasRes = await tarefaService.getByProjeto(projetoFilter);
      } else if (statusFilter) {
        tarefasRes = await tarefaService.getByStatus(statusFilter);
      } else {
        tarefasRes = await tarefaService.getAll();
      }
      setTarefas(tarefasRes.data);
    } catch (err) {
      setError('Erro ao carregar dados');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleShowModal = (tarefa = null) => {
    if (tarefa) {
      setEditingTarefa(tarefa);
      setFormData({
        titulo: tarefa.titulo,
        descricao: tarefa.descricao || '',
        responsavelId: tarefa.responsavel?.id || '',
        projetoId: tarefa.projeto?.id || '',
        status: tarefa.status,
        justificativaPendencia: tarefa.justificativaPendencia || '',
        executoresIds: tarefa.executores?.map(e => e.id) || []
      });
    } else {
      setEditingTarefa(null);
      setFormData({
        titulo: '',
        descricao: '',
        responsavelId: '',
        projetoId: '',
        status: 'PLANEJAMENTO',
        justificativaPendencia: '',
        executoresIds: []
      });
    }
    setFormErrors({});
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingTarefa(null);
    setFormErrors({});
  };

  const validateForm = () => {
    const errors = {};
    if (!formData.titulo.trim()) errors.titulo = 'Título é obrigatório';
    if (formData.titulo.length > 100) errors.titulo = 'Título deve ter no máximo 100 caracteres';
    if (formData.descricao.length > 45) errors.descricao = 'Descrição deve ter no máximo 45 caracteres';
    if (!formData.responsavelId) errors.responsavelId = 'Responsável é obrigatório';
    if (!formData.projetoId) errors.projetoId = 'Projeto é obrigatório';
    if (formData.status === 'PENDENTE' && !formData.justificativaPendencia.trim()) {
      errors.justificativaPendencia = 'Justificativa é obrigatória quando status é PENDENTE';
    }
    return errors;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const errors = validateForm();
    if (Object.keys(errors).length > 0) {
      setFormErrors(errors);
      return;
    }

    const data = {
      ...formData,
      responsavelId: parseInt(formData.responsavelId),
      projetoId: parseInt(formData.projetoId),
      executoresIds: formData.executoresIds.map(id => parseInt(id))
    };

    try {
      if (editingTarefa) {
        await tarefaService.update(editingTarefa.id, data);
      } else {
        await tarefaService.create(data);
      }
      handleCloseModal();
      loadData();
    } catch (err) {
      if (err.response?.status === 403) {
        setError('Você não tem permissão para realizar esta ação');
      } else if (err.response?.data?.message) {
        setError(err.response.data.message);
      } else {
        setError('Erro ao salvar tarefa');
      }
    }
  };

  const handleExecutorChange = (usuarioId) => {
    const executoresIds = formData.executoresIds.includes(usuarioId)
      ? formData.executoresIds.filter(id => id !== usuarioId)
      : [...formData.executoresIds, usuarioId];
    setFormData({ ...formData, executoresIds });
  };

  const handleDelete = (tarefa) => {
    setTarefaToDelete(tarefa);
    setShowDeleteModal(true);
  };

  const confirmDelete = async () => {
    try {
      await tarefaService.delete(tarefaToDelete.id);
      setShowDeleteModal(false);
      setTarefaToDelete(null);
      loadData();
    } catch (err) {
      if (err.response?.status === 403) {
        setError('Você não tem permissão para excluir esta tarefa');
      } else {
        setError('Erro ao excluir tarefa');
      }
      setShowDeleteModal(false);
    }
  };

  const getStatusColor = (status) => {
    const colors = {
      PLANEJAMENTO: 'secondary',
      EM_ANDAMENTO: 'primary',
      SUSPENSO: 'warning',
      FINALIZADO: 'success',
      CANCELADO: 'danger',
      PENDENTE: 'info'
    };
    return colors[status] || 'secondary';
  };

  const getProjetoUsuarios = () => {
    const projeto = projetos.find(p => p.id === parseInt(formData.projetoId));
    return projeto ? [projeto.responsavel, ...(projeto.integrantes || [])] : usuarios;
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

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2>
          <i className="bi bi-list-check me-2"></i>
          Tarefas
        </h2>
        <Button variant="primary" onClick={() => handleShowModal()}>
          <i className="bi bi-plus-lg me-2"></i>
          Nova Tarefa
        </Button>
      </div>

      {error && (
        <Alert variant="danger" dismissible onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      <div className="row mb-3">
        <div className="col-md-3">
          <Form.Group>
            <Form.Label>Filtrar por Status</Form.Label>
            <Form.Select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
              <option value="">Todos</option>
              <option value="PLANEJAMENTO">Planejamento</option>
              <option value="EM_ANDAMENTO">Em Andamento</option>
              <option value="SUSPENSO">Suspenso</option>
              <option value="FINALIZADO">Finalizado</option>
              <option value="CANCELADO">Cancelado</option>
              <option value="PENDENTE">Pendente</option>
            </Form.Select>
          </Form.Group>
        </div>
        <div className="col-md-3">
          <Form.Group>
            <Form.Label>Filtrar por Projeto</Form.Label>
            <Form.Select value={projetoFilter} onChange={(e) => setProjetoFilter(e.target.value)}>
              <option value="">Todos</option>
              {projetos.map((projeto) => (
                <option key={projeto.id} value={projeto.id}>{projeto.titulo}</option>
              ))}
            </Form.Select>
          </Form.Group>
        </div>
      </div>

      <Table striped hover responsive>
        <thead>
          <tr>
            <th>ID</th>
            <th>Título</th>
            <th>Projeto</th>
            <th>Responsável</th>
            <th>Status</th>
            <th>Ações</th>
          </tr>
        </thead>
        <tbody>
          {tarefas.map((tarefa) => (
            <tr key={tarefa.id}>
              <td>{tarefa.id}</td>
              <td>{tarefa.titulo}</td>
              <td>{tarefa.projeto?.titulo}</td>
              <td>{tarefa.responsavel?.nome}</td>
              <td>
                <Badge bg={getStatusColor(tarefa.status)}>
                  {tarefa.status.replace('_', ' ')}
                </Badge>
                {tarefa.status === 'PENDENTE' && tarefa.justificativaPendencia && (
                  <div className="mt-1">
                    <small className="text-muted">{tarefa.justificativaPendencia}</small>
                  </div>
                )}
              </td>
              <td className="table-actions">
                <Button variant="warning" size="sm" className="me-2" onClick={() => handleShowModal(tarefa)} disabled={!canEditTarefa(tarefa)}>
                  <i className="bi bi-pencil"></i>
                </Button>
                <Button variant="danger" size="sm" onClick={() => handleDelete(tarefa)} disabled={!canDeleteTarefa(tarefa)}>
                  <i className="bi bi-trash"></i>
                </Button>
              </td>
            </tr>
          ))}
        </tbody>
      </Table>

      {/* Modal de Cadastro/Edição */}
      <Modal show={showModal} onHide={handleCloseModal} size="lg">
        <Modal.Header closeButton>
          <Modal.Title>{editingTarefa ? 'Editar Tarefa' : 'Nova Tarefa'}</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Form>
            <Form.Group className="mb-3">
              <Form.Label>Título *</Form.Label>
              <Form.Control
                type="text"
                value={formData.titulo}
                onChange={(e) => setFormData({ ...formData, titulo: e.target.value })}
                isInvalid={!!formErrors.titulo}
                maxLength={100}
              />
              <Form.Control.Feedback type="invalid">{formErrors.titulo}</Form.Control.Feedback>
            </Form.Group>

            <Form.Group className="mb-3">
              <Form.Label>Descrição <small className="text-muted">({formData.descricao.length}/45)</small></Form.Label>
              <Form.Control
                type="text"
                value={formData.descricao}
                onChange={(e) => setFormData({ ...formData, descricao: e.target.value })}
                isInvalid={!!formErrors.descricao}
                maxLength={45}
              />
              <Form.Control.Feedback type="invalid">{formErrors.descricao}</Form.Control.Feedback>
            </Form.Group>

            <Form.Group className="mb-3">
              <Form.Label>Projeto *</Form.Label>
              <Form.Select
                value={formData.projetoId}
                onChange={(e) => setFormData({ ...formData, projetoId: e.target.value, responsavelId: '', executoresIds: [] })}
                isInvalid={!!formErrors.projetoId}
              >
                <option value="">Selecione um projeto</option>
                {projetos.map((projeto) => (
                  <option key={projeto.id} value={projeto.id}>{projeto.titulo}</option>
                ))}
              </Form.Select>
              <Form.Control.Feedback type="invalid">{formErrors.projetoId}</Form.Control.Feedback>
            </Form.Group>

            <Form.Group className="mb-3">
              <Form.Label>Responsável *</Form.Label>
              <Form.Select
                value={formData.responsavelId}
                onChange={(e) => setFormData({ ...formData, responsavelId: e.target.value })}
                isInvalid={!!formErrors.responsavelId}
                disabled={!formData.projetoId}
              >
                <option value="">Selecione um responsável</option>
                {getProjetoUsuarios().map((usuario) => (
                  <option key={usuario.id} value={usuario.id}>{usuario.nome}</option>
                ))}
              </Form.Select>
              <Form.Control.Feedback type="invalid">{formErrors.responsavelId}</Form.Control.Feedback>
            </Form.Group>

            <Form.Group className="mb-3">
              <Form.Label>Status</Form.Label>
              <Form.Select
                value={formData.status}
                onChange={(e) => setFormData({ ...formData, status: e.target.value })}
              >
                <option value="PLANEJAMENTO">Planejamento</option>
                <option value="EM_ANDAMENTO">Em Andamento</option>
                <option value="SUSPENSO">Suspenso</option>
                <option value="FINALIZADO">Finalizado</option>
                <option value="CANCELADO">Cancelado</option>
                <option value="PENDENTE">Pendente</option>
              </Form.Select>
            </Form.Group>

            {formData.status === 'PENDENTE' && (
              <Form.Group className="mb-3">
                <Form.Label>Justificativa *</Form.Label>
                <Form.Control
                  as="textarea"
                  rows={3}
                  value={formData.justificativaPendencia}
                  onChange={(e) => setFormData({ ...formData, justificativaPendencia: e.target.value })}
                  isInvalid={!!formErrors.justificativaPendencia}
                  maxLength={255}
                />
                <Form.Control.Feedback type="invalid">{formErrors.justificativaPendencia}</Form.Control.Feedback>
                <Form.Text className="text-muted">{formData.justificativaPendencia.length}/255 caracteres</Form.Text>
              </Form.Group>
            )}

            {formData.projetoId && (
              <Form.Group className="mb-3">
                <Form.Label>Executores</Form.Label>
                <div className="border rounded p-3">
                  {getProjetoUsuarios()
                    .filter(u => u.id !== parseInt(formData.responsavelId))
                    .map((usuario) => (
                      <Form.Check
                        key={usuario.id}
                        type="checkbox"
                        id={`executor-${usuario.id}`}
                        label={usuario.nome}
                        checked={formData.executoresIds.includes(usuario.id)}
                        onChange={() => handleExecutorChange(usuario.id)}
                      />
                    ))}
                </div>
              </Form.Group>
            )}
          </Form>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={handleCloseModal}>
            Cancelar
          </Button>
          <Button variant="primary" onClick={handleSubmit}>
            Salvar
          </Button>
        </Modal.Footer>
      </Modal>

      {/* Modal de Confirmação de Exclusão */}
      <Modal show={showDeleteModal} onHide={() => setShowDeleteModal(false)}>
        <Modal.Header closeButton>
          <Modal.Title>Confirmar Exclusão</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          Tem certeza que deseja excluir a tarefa <strong>{tarefaToDelete?.titulo}</strong>?
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={() => setShowDeleteModal(false)}>
            Cancelar
          </Button>
          <Button variant="danger" onClick={confirmDelete}>
            Excluir
          </Button>
        </Modal.Footer>
      </Modal>
    </div>
  );
};

export default TarefaList;
