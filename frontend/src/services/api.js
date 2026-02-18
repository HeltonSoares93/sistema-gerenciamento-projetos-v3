import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Interceptor para adicionar token em todas as requisições
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Interceptor para tratar erros de autenticação
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 || error.response?.status === 403) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Autenticação
export const authService = {
  login: (data) => api.post('/auth/login', data),
  getMe: () => api.get('/auth/me'),
  logout: () => api.post('/auth/logout'),
  ativarConta: (data) => api.post('/auth/ativar', data),
  recuperarSenha: (data) => api.post('/auth/recuperar-senha', data),
  redefinirSenha: (data) => api.post('/auth/redefinir-senha', data),
};

// Usuários
export const usuarioService = {
  getAll: () => api.get('/usuarios'),
  getById: (id) => api.get(`/usuarios/${id}`),
  create: (data) => api.post('/usuarios', data),
  update: (id, data) => api.put(`/usuarios/${id}`, data),
  delete: (id) => api.delete(`/usuarios/${id}`),
};

// Projetos
export const projetoService = {
  getAll: () => api.get('/projetos'),
  getById: (id) => api.get(`/projetos/${id}`),
  getByStatus: (status) => api.get(`/projetos?status=${status}`),
  create: (data) => api.post('/projetos', data),
  update: (id, data) => api.put(`/projetos/${id}`, data),
  delete: (id) => api.delete(`/projetos/${id}`),
};

// Tarefas
export const tarefaService = {
  getAll: () => api.get('/tarefas'),
  getById: (id) => api.get(`/tarefas/${id}`),
  getByProjeto: (projetoId) => api.get(`/tarefas?projetoId=${projetoId}`),
  getByStatus: (status) => api.get(`/tarefas?status=${status}`),
  create: (data) => api.post('/tarefas', data),
  update: (id, data) => api.put(`/tarefas/${id}`, data),
  delete: (id) => api.delete(`/tarefas/${id}`),
};

// Dashboard
export const dashboardService = {
  getData: () => api.get('/dashboard'),
};

// Admin
export const adminService = {
  getAllUsuarios: () => api.get('/admin/usuarios'),
  getUsuarioById: (id) => api.get(`/admin/usuarios/${id}`),
  createUsuario: (data) => api.post('/admin/usuarios', data),
  updateUsuario: (id, data) => api.put(`/admin/usuarios/${id}`, data),
  deleteUsuario: (id) => api.delete(`/admin/usuarios/${id}`),
  toggleStatus: (id) => api.put(`/admin/usuarios/${id}/toggle-status`),
  resetarSenha: (id, data) => api.put(`/admin/usuarios/${id}/resetar-senha`, data),
  reenviarAtivacao: (id) => api.post(`/admin/usuarios/${id}/reenviar-ativacao`),
};

// Auditoria
export const auditoriaService = {
  getRecentes: () => api.get('/auditoria/recentes'),
  getByUsuario: (usuarioId) => api.get(`/auditoria/usuario/${usuarioId}`),
  getByEntidade: (entidade, entidadeId) => api.get(`/auditoria/entidade/${entidade}/${entidadeId}`),
};

export default api;
