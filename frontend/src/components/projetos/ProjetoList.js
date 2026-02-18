import React, { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Alert, Spinner, Badge } from 'react-bootstrap';
import { projetoService, usuarioService } from '../../services/api';
import { useAuth } from '../../contexts/AuthContext';

const ProjetoList = () => {
  const { canEditProjeto, canDeleteProjeto } = useAuth();
  const [projetos, setProjetos] = useState([]);
  const [usuarios, setUsuarios] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [editingProjeto, setEditingProjeto] = useState(null);
  const [formData, setFormData] = useState({
    titulo: '',
    descricao: '',
    responsavelId: '',
    status: 'PLANEJAMENTO',
    integrantesIds: []
  });
  const [formErrors, setFormErrors] = useState({});
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [projetoToDelete, setProjetoToDelete] = useState(null);
  const [statusFilter, setStatusFilter] = useState('');

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setLoading(true);
      const [projetosRes, usuariosRes] = await Promise.all([
        statusFilter ? projetoService.getByStatus(statusFilter) : projetoService.getAll(),
        usuarioService.getAll()
      ]);
      setProjetos(projetosRes.data);
      setUsuarios(usuariosRes.data);
    } catch (err) {
      setError('Erro ao carregar dados');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleShowModal = (projeto = null) => {
    if (projeto) {
      setEditingProjeto(projeto);
      setFormData({
        titulo: projeto.titulo,
        descricao: projeto.descricao || '',
        responsavelId: projeto.responsavel?.id || '',
        status: projeto.status,
        integrantesIds: projeto.integrantes?.map(i => i.id) || []
      });
    } else {
      setEditingProjeto(null);
      setFormData({
        titulo: '',
        descricao: '',
        responsavelId: '',
        status: 'PLANEJAMENTO',
        integrantesIds: []
      });
    }
    setFormErrors({});
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingProjeto(null);
    setFormErrors({});
  };

  const validateForm = () => {
    const errors = {};
    if (!formData.titulo.trim()) errors.titulo = 'Título é obrigatório';
    if (formData.titulo.length > 100) errors.titulo = 'Título deve ter no máximo 100 caracteres';
    if (formData.descricao.length > 45) errors.descricao = 'Descrição deve ter no máximo 45 caracteres';
    if (!formData.responsavelId) errors.responsavelId = 'Responsável é obrigatório';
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
      integrantesIds: formData.integrantesIds.map(id => parseInt(id))
    };

    try {
      if (editingProjeto) {
        await projetoService.update(editingProjeto.id, data);
      } else {
        await projetoService.create(data);
      }
      handleCloseModal();
      loadData();
    } catch (err) {
      if (err.response?.status === 403) {
        setError('Você não tem permissão para realizar esta ação');
      } else if (err.response?.data?.message) {
        setError(err.response.data.message);
      } else {
        setError('Erro ao salvar projeto');
      }
    }
  };

  const handleIntegranteChange = (usuarioId) => {
    const integrantesIds = formData.integrantesIds.includes(usuarioId)
      ? formData.integrantesIds.filter(id => id !== usuarioId)
      : [...formData.integrantesIds, usuarioId];
    setFormData({ ...formData, integrantesIds });
  };

  const handleDelete = (projeto) => {
    setProjetoToDelete(projeto);
    setShowDeleteModal(true);
  };

  const confirmDelete = async () => {
    try {
      await projetoService.delete(projetoToDelete.id);
      setShowDeleteModal(false);
      setProjetoToDelete(null);
      loadData();
    } catch (err) {
      if (err.response?.status === 403) {
        setError('Você não tem permissão para excluir este projeto');
      } else {
        setError(err.response?.data?.message || 'Erro ao excluir projeto');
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
      CANCELADO: 'danger'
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

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2>
          <i className="bi bi-folder me-2"></i>
          Projetos
        </h2>
        <Button variant="primary" onClick={() => handleShowModal()}>
          <i className="bi bi-plus-lg me-2"></i>
          Novo Projeto
        </Button>
      </div>

      {error && (
        <Alert variant="danger" dismissible onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      <Form.Group className="mb-3">
        <Form.Label>Filtrar por Status</Form.Label>
        <Form.Select value={statusFilter} onChange={(e) => { setStatusFilter(e.target.value); loadData(); }}>
          <option value="">Todos</option>
          <option value="PLANEJAMENTO">Planejamento</option>
          <option value="EM_ANDAMENTO">Em Andamento</option>
          <option value="SUSPENSO">Suspenso</option>
          <option value="FINALIZADO">Finalizado</option>
          <option value="CANCELADO">Cancelado</option>
        </Form.Select>
      </Form.Group>

      <Table striped hover responsive>
        <thead>
          <tr>
            <th>ID</th>
            <th>Título</th>
            <th>Descrição</th>
            <th>Responsável</th>
            <th>Status</th>
            <th>Tarefas</th>
            <th>Ações</th>
          </tr>
        </thead>
        <tbody>
          {projetos.map((projeto) => (
            <tr key={projeto.id}>
              <td>{projeto.id}</td>
              <td>{projeto.titulo}</td>
              <td>{projeto.descricao}</td>
              <td>{projeto.responsavel?.nome}</td>
              <td>
                <Badge bg={getStatusColor(projeto.status)}>
                  {projeto.status.replace('_', ' ')}
                </Badge>
              </td>
              <td>{projeto.totalTarefas}</td>
              <td className="table-actions">
                <Button variant="warning" size="sm" className="me-2" onClick={() => handleShowModal(projeto)} disabled={!canEditProjeto(projeto)}>
                  <i className="bi bi-pencil"></i>
                </Button>
                <Button variant="danger" size="sm" onClick={() => handleDelete(projeto)} disabled={!canDeleteProjeto(projeto)}>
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
          <Modal.Title>{editingProjeto ? 'Editar Projeto' : 'Novo Projeto'}</Modal.Title>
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
              <Form.Label>Responsável *</Form.Label>
              <Form.Select
                value={formData.responsavelId}
                onChange={(e) => setFormData({ ...formData, responsavelId: e.target.value })}
                isInvalid={!!formErrors.responsavelId}
              >
                <option value="">Selecione um responsável</option>
                {usuarios.map((usuario) => (
                  <option key={usuario.id} value={usuario.id}>{usuario.nome}</option>
                ))}
              </Form.Select>
              <Form.Control.Feedback type="invalid">{formErrors.responsavelId}</Form.Control.Feedback>
            </Form.Group>

            {editingProjeto && (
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
                </Form.Select>
              </Form.Group>
            )}

            <Form.Group className="mb-3">
              <Form.Label>Integrantes</Form.Label>
              <div className="border rounded p-3">
                {usuarios.map((usuario) => (
                  <Form.Check
                    key={usuario.id}
                    type="checkbox"
                    id={`integrante-${usuario.id}`}
                    label={usuario.nome}
                    checked={formData.integrantesIds.includes(usuario.id)}
                    onChange={() => handleIntegranteChange(usuario.id)}
                    disabled={formData.responsavelId === usuario.id.toString()}
                  />
                ))}
              </div>
            </Form.Group>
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
          {projetoToDelete?.totalTarefas > 0 ? (
            <>
              <p>O projeto <strong>{projetoToDelete?.titulo}</strong> possui <strong>{projetoToDelete?.totalTarefas}</strong> tarefa(s) vinculada(s).</p>
              <p className="text-danger">Deseja realmente excluir?</p>
            </>
          ) : (
            <p>Tem certeza que deseja excluir o projeto <strong>{projetoToDelete?.titulo}</strong>?</p>
          )}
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

export default ProjetoList;
