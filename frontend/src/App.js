import React from 'react';
import { BrowserRouter as Router, Routes, Route, Link, useNavigate } from 'react-router-dom';
import { Navbar, Nav, Container, NavDropdown, Button } from 'react-bootstrap';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import AdminRoute from './components/AdminRoute';

// Pages
import Login from './pages/Login';
import RecuperarSenha from './pages/RecuperarSenha';
import RedefinirSenha from './pages/RedefinirSenha';
import AtivarConta from './pages/AtivarConta';
import GerenciarUsuarios from './pages/admin/GerenciarUsuarios';

// Components
import Dashboard from './components/dashboard/Dashboard';
import UsuarioList from './components/usuarios/UsuarioList';
import ProjetoList from './components/projetos/ProjetoList';
import TarefaList from './components/tarefas/TarefaList';

const Navigation = () => {
  const { usuario, isAdmin, logout, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  if (!isAuthenticated()) {
    return null;
  }

  return (
    <Navbar bg="dark" variant="dark" expand="lg" className="mb-4">
      <Container>
        <Navbar.Brand as={Link} to="/">
          <i className="bi bi-kanban me-2"></i>
          Gerenciamento de Projetos
        </Navbar.Brand>
        <Navbar.Toggle aria-controls="basic-navbar-nav" />
        <Navbar.Collapse id="basic-navbar-nav">
          <Nav className="me-auto">
            <Nav.Link as={Link} to="/">
              <i className="bi bi-speedometer2 me-1"></i>
              Dashboard
            </Nav.Link>
            <Nav.Link as={Link} to="/usuarios">
              <i className="bi bi-people me-1"></i>
              Usuários
            </Nav.Link>
            <Nav.Link as={Link} to="/projetos">
              <i className="bi bi-folder me-1"></i>
              Projetos
            </Nav.Link>
            <Nav.Link as={Link} to="/tarefas">
              <i className="bi bi-list-check me-1"></i>
              Tarefas
            </Nav.Link>
            {isAdmin() && (
              <Nav.Link as={Link} to="/admin/usuarios">
                <i className="bi bi-people-gear me-1"></i>
                Gerenciar Usuários
              </Nav.Link>
            )}
          </Nav>
          <Nav>
            <NavDropdown 
              title={
                <span>
                  <i className="bi bi-person-circle me-1"></i>
                  {usuario?.nome}
                </span>
              } 
              id="user-dropdown"
              align="end"
            >
              <NavDropdown.Item disabled>
                <small className="text-muted">{usuario?.email}</small>
              </NavDropdown.Item>
              <NavDropdown.Divider />
              <NavDropdown.Item onClick={handleLogout}>
                <i className="bi bi-box-arrow-right me-2"></i>
                Sair
              </NavDropdown.Item>
            </NavDropdown>
          </Nav>
        </Navbar.Collapse>
      </Container>
    </Navbar>
  );
};

const AppContent = () => {
  const { isAuthenticated } = useAuth();

  return (
    <>
      <Navigation />
      <Container>
        <Routes>
          {/* Rotas Públicas */}
          <Route path="/login" element={isAuthenticated() ? <Dashboard /> : <Login />} />
          <Route path="/recuperar-senha" element={<RecuperarSenha />} />
          <Route path="/recuperar/:token" element={<RedefinirSenha />} />
          <Route path="/ativar/:token" element={<AtivarConta />} />
          
          {/* Rotas Protegidas */}
          <Route path="/" element={
            <ProtectedRoute>
              <Dashboard />
            </ProtectedRoute>
          } />
          <Route path="/usuarios" element={
            <ProtectedRoute>
              <UsuarioList />
            </ProtectedRoute>
          } />
          <Route path="/projetos" element={
            <ProtectedRoute>
              <ProjetoList />
            </ProtectedRoute>
          } />
          <Route path="/tarefas" element={
            <ProtectedRoute>
              <TarefaList />
            </ProtectedRoute>
          } />
          
          {/* Rotas de Admin */}
          <Route path="/admin/usuarios" element={
            <AdminRoute>
              <GerenciarUsuarios />
            </AdminRoute>
          } />
        </Routes>
      </Container>
    </>
  );
};

function App() {
  return (
    <Router>
      <AuthProvider>
        <AppContent />
      </AuthProvider>
    </Router>
  );
}

export default App;
