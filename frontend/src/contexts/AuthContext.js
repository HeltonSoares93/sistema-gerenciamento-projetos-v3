import React, { createContext, useContext, useState, useEffect } from 'react';
import { authService } from '../services/api';

const AuthContext = createContext();

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth deve ser usado dentro de AuthProvider');
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [usuario, setUsuario] = useState(null);
  const [token, setToken] = useState(localStorage.getItem('token'));
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (token) {
      loadUsuario();
    } else {
      setLoading(false);
    }
  }, [token]);

  const loadUsuario = async () => {
    try {
      const response = await authService.getMe();
      setUsuario(response.data);
    } catch (error) {
      console.error('Erro ao carregar usuário:', error);
      logout();
    } finally {
      setLoading(false);
    }
  };

  const login = async (email, senha) => {
    try {
      const response = await authService.login({ email, senha });
      const { token, ...userData } = response.data;
      
      localStorage.setItem('token', token);
      setToken(token);
      setUsuario(userData);
      
      return { success: true, data: response.data };
    } catch (error) {
      return { 
        success: false, 
        error: error.response?.data?.message || 'Erro ao fazer login' 
      };
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    setToken(null);
    setUsuario(null);
  };

  const isAuthenticated = () => {
    return !!token;
  };

  const isAdmin = () => {
    return usuario?.perfil === 'SUPER_ADMIN';
  };

  const isResponsavelProjeto = (projeto) => {
    return usuario?.id === projeto?.responsavel?.id;
  };

  const isResponsavelTarefa = (tarefa) => {
    return usuario?.id === tarefa?.responsavel?.id;
  };

  const canEditProjeto = (projeto) => {
    return isAdmin() || isResponsavelProjeto(projeto);
  };

  const canDeleteProjeto = (projeto) => {
    return isAdmin() || isResponsavelProjeto(projeto);
  };

  const canEditTarefa = (tarefa) => {
    return isAdmin() || isResponsavelTarefa(tarefa);
  };

  const canDeleteTarefa = (tarefa) => {
    return isAdmin() || isResponsavelTarefa(tarefa);
  };

  const value = {
    usuario,
    token,
    loading,
    login,
    logout,
    isAuthenticated,
    isAdmin,
    isResponsavelProjeto,
    isResponsavelTarefa,
    canEditProjeto,
    canDeleteProjeto,
    canEditTarefa,
    canDeleteTarefa,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};
