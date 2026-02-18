import React, { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Alert, Spinner, Badge } from 'react-bootstrap';
import { adminService } from '../../services/api';

const GerenciarUsuarios = () => {
  const [usuarios, setUsuarios] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [editingUsuario, setEditingUsuario] = useState(null);
  const [formData, setFormData] = useState({
    nome: '',
    email: '',
    telefone: '',
    perfil: 'USUARIO'
  });
  const [formErrors, setFormErrors] = useState({});
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [usuarioToDelete, setUsuarioToDelete] = useState(null);
  const [showResetSenhaModal, setShowResetSenhaModal] = useState(false);
  const [novaSenha, setNovaSenha] = useState('');
  const [usuarioToReset, setUsuarioToReset] = useState(null);
  const [message, setMessage] = useState('');

  useEffect(() => {
    loadUsuarios();
  }, []);

  const loadUsuarios = async () => {
    try {
      setLoading(true);
      const response = await adminService.getAllUsuarios();
      setUsuarios(response.data);
    } catch (err) {
      setError('Erro ao carregar usuários');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const handleShowModal = (usuario = null) => {
    if (usuario) {
      setEditingUsuario(usuario);
      setFormData({
        nome: usuario.nome,
        email: usuario.email,
        telefone: usuario.telefone || '',
        perfil: usuario.perfil
      });
    } else {
      setEditingUsuario(null);
      setFormData({ nome: '', email: '', telefone: '', perfil: 'USUARIO' });
    }
    setFormErrors({});
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingUsuario(null);
    setFormErrors({});
  };

  const validateForm = () => {
    const errors = {};
    if (!formData.nome.trim()) errors.nome = 'Nome é obrigatório';
    if (formData.nome.length > 100) errors.nome = 'Nome deve ter no máximo 100 caracteres';
    if (!formData.email.trim()) errors.email = 'Email é obrigatório';
    if (formData.email.length > 100) errors.email = 'Email deve ter no máximo 100 caracteres';
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (formData.email && !emailRegex.test(formData.email)) errors.email = 'Email inválido';
    if (formData.telefone.length > 20) errors.telefone = 'Telefone deve ter no máximo 20 caracteres';
    return errors;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    const errors = validateForm();
    if (Object.keys(errors).length > 0) {
      setFormErrors(errors);
      return;
    }

    try {
      if (editingUsuario) {
        await adminService.updateUsuario(editingUsuario.id, formData);
        setMessage('Usuário atualizado com sucesso!');
      } else {
        await adminService.createUsuario(formData);
        setMessage('Usuário criado com sucesso! (Se o email não for enviado, use o botão de reenviar)');
      }
      handleCloseModal();
      loadUsuarios();
    } catch (err) {
      if (err.response?.data?.message) {
        setError(err.response.data.message);
      } else {
        setError('Erro ao salvar usuário');
      }
    }
  };

  const handleToggleStatus = async (usuario) => {
    try {
      await adminService.toggleStatus(usuario.id);
      setMessage(`Usuário ${usuario.ativo ? 'bloqueado' : 'ativado'} com sucesso!`);
      loadUsuarios();
    } catch (err) {
      setError(err.response?.data?.message || 'Erro ao alterar status do usuário');
    }
  };

  const handleReenviarAtivacao = async (usuario) => {
    try {
      await adminService.reenviarAtivacao(usuario.id);
      setMessage('Email de ativação reenviado com sucesso!');
    } catch (err) {
      setError(err.response?.data?.message || 'Erro ao reenviar email de ativação');
    }
  };

  const handleShowResetSenha = (usuario) => {
    setUsuarioToReset(usuario);
    setNovaSenha('');
    setShowResetSenhaModal(true);
  };

  const handleResetSenha = async () => {
    if (!novaSenha || novaSenha.length < 8) {
      setError('A senha deve ter no mínimo 8 caracteres');
      return;
    }

    try {
      await adminService.resetarSenha(usuarioToReset.id, { novaSenha });
      setMessage('Senha resetada com sucesso!');
      setShowResetSenhaModal(false);
      setUsuarioToReset(null);
      setNovaSenha('');
    } catch (err) {
      setError(err.response?.data?.message || 'Erro ao resetar senha');
    }
  };

  const handleDelete = (usuario) => {
    setUsuarioToDelete(usuario);
    setShowDeleteModal(true);
  };

  const confirmDelete = async () => {
    try {
      await adminService.deleteUsuario(usuarioToDelete.id);
      setMessage('Usuário excluído com sucesso!');
      setShowDeleteModal(false);
      setUsuarioToDelete(null);
      loadUsuarios();
    } catch (err) {
      setError(err.response?.data?.message || 'Erro ao excluir usuário');
      setShowDeleteModal(false);
    }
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
          <i className="bi bi-people-gear me-2"></i>
          Gerenciar Usuários
        </h2>
        <Button variant="primary" onClick={() => handleShowModal()}>
          <i className="bi bi-plus-lg me-2"></i>
          Novo Usuário
        </Button>
      </div>

      {message && (
        <Alert variant="success" dismissible onClose={() => setMessage('')}>
          {message}
        </Alert>
      )}

      {error && (
        <Alert variant="danger" dismissible onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      <Table striped hover responsive>
        <thead>
          <tr>
            <th>ID</th>
            <th>Nome</th>
            <th>Email</th>
            <th>Perfil</th>
            <th>Status</th>
            <th>Ações</th>
          </tr>
        </thead>
        <tbody>
          {usuarios.map((usuario) => (
            <tr key={usuario.id}>
              <td>{usuario.id}</td>
              <td>{usuario.nome}</td>
              <td>{usuario.email}</td>
              <td>
                <Badge bg={usuario.perfil === 'SUPER_ADMIN' ? 'danger' : 'info'}>
                  {usuario.perfil === 'SUPER_ADMIN' ? 'Admin' : 'Usuário'}
                </Badge>
              </td>
              <td>
                <Badge bg={usuario.ativo ? 'success' : 'secondary'}>
                  {usuario.ativo ? 'Ativo' : 'Bloqueado'}
                </Badge>
                {!usuario.ativo && !usuario.primeiroAcesso && (
                  <Badge bg="warning" className="ms-1">Não Ativado</Badge>
                )}
              </td>
              <td className="table-actions">
                <Button variant="warning" size="sm" className="me-1" onClick={() => handleShowModal(usuario)}>
                  <i className="bi bi-pencil"></i>
                </Button>
                <Button 
                  variant={usuario.ativo ? 'secondary' : 'success'} 
                  size="sm" 
                  className="me-1"
                  onClick={() => handleToggleStatus(usuario)}
                  disabled={usuario.perfil === 'SUPER_ADMIN' && usuario.id === 1}
                  title={usuario.ativo ? 'Bloquear' : 'Ativar'}
                >
                  <i className={`bi bi-${usuario.ativo ? 'lock' : 'unlock'}`}></i>
                </Button>
                <Button 
                  variant="info" 
                  size="sm" 
                  className="me-1"
                  onClick={() => handleShowResetSenha(usuario)}
                  title="Resetar Senha"
                >
                  <i className="bi bi-key"></i>
                </Button>
                {!usuario.ativo && (
                  <Button 
                    variant="primary" 
                    size="sm" 
                    className="me-1"
                    onClick={() => handleReenviarAtivacao(usuario)}
                    title="Reenviar Email"
                  >
                    <i className="bi bi-envelope"></i>
                  </Button>
                )}
                <Button 
                  variant="danger" 
                  size="sm" 
                  onClick={() => handleDelete(usuario)}
                  disabled={usuario.perfil === 'SUPER_ADMIN' && usuario.id === 1}
                >
                  <i className="bi bi-trash"></i>
                </Button>
              </td>
            </tr>
          ))}
        </tbody>
      </Table>

      {/* Modal de Cadastro/Edição */}
      <Modal show={showModal} onHide={handleCloseModal}>
        <Modal.Header closeButton>
          <Modal.Title>{editingUsuario ? 'Editar Usuário' : 'Novo Usuário'}</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Form onSubmit={handleSubmit}>
            <Form.Group className="mb-3">
              <Form.Label>Nome *</Form.Label>
              <Form.Control
                type="text"
                value={formData.nome}
                onChange={(e) => setFormData({ ...formData, nome: e.target.value })}
                isInvalid={!!formErrors.nome}
                maxLength={100}
              />
              <Form.Control.Feedback type="invalid">{formErrors.nome}</Form.Control.Feedback>
            </Form.Group>
            <Form.Group className="mb-3">
              <Form.Label>Email *</Form.Label>
              <Form.Control
                type="email"
                value={formData.email}
                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                isInvalid={!!formErrors.email}
                maxLength={100}
                disabled={editingUsuario}
              />
              <Form.Control.Feedback type="invalid">{formErrors.email}</Form.Control.Feedback>
            </Form.Group>
            <Form.Group className="mb-3">
              <Form.Label>Telefone</Form.Label>
              <Form.Control
                type="text"
                value={formData.telefone}
                onChange={(e) => setFormData({ ...formData, telefone: e.target.value })}
                isInvalid={!!formErrors.telefone}
                maxLength={20}
              />
              <Form.Control.Feedback type="invalid">{formErrors.telefone}</Form.Control.Feedback>
            </Form.Group>
            <Form.Group className="mb-3">
              <Form.Label>Perfil</Form.Label>
              <Form.Select
                value={formData.perfil}
                onChange={(e) => setFormData({ ...formData, perfil: e.target.value })}
                disabled={editingUsuario?.id === 1}
              >
                <option value="USUARIO">Usuário</option>
                <option value="SUPER_ADMIN">Administrador</option>
              </Form.Select>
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

      {/* Modal de Reset de Senha */}
      <Modal show={showResetSenhaModal} onHide={() => setShowResetSenhaModal(false)}>
        <Modal.Header closeButton>
          <Modal.Title>Resetar Senha</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <p>Usuário: <strong>{usuarioToReset?.nome}</strong></p>
          <Form.Group>
            <Form.Label>Nova Senha</Form.Label>
            <Form.Control
              type="password"
              value={novaSenha}
              onChange={(e) => setNovaSenha(e.target.value)}
              placeholder="Mínimo 8 caracteres"
              minLength={8}
            />
            <Form.Text className="text-muted">
              O usuário será obrigado a trocar a senha no próximo login.
            </Form.Text>
          </Form.Group>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={() => setShowResetSenhaModal(false)}>
            Cancelar
          </Button>
          <Button variant="primary" onClick={handleResetSenha}>
            Resetar Senha
          </Button>
        </Modal.Footer>
      </Modal>

      {/* Modal de Confirmação de Exclusão */}
      <Modal show={showDeleteModal} onHide={() => setShowDeleteModal(false)}>
        <Modal.Header closeButton>
          <Modal.Title>Confirmar Exclusão</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          Tem certeza que deseja excluir o usuário <strong>{usuarioToDelete?.nome}</strong>?
          <br /><br />
          <strong className="text-danger">Esta ação não pode ser desfeita!</strong>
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

export default GerenciarUsuarios;
