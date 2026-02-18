package com.gerenciamento.service;

import com.gerenciamento.entity.Auditoria;
import com.gerenciamento.repository.AuditoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditoriaService {
    
    @Autowired
    private AuditoriaRepository auditoriaRepository;
    
    @Transactional
    public void registrar(Long usuarioId, String usuarioNome, String acao, String entidade, Long entidadeId, String descricao) {
        Auditoria auditoria = new Auditoria(usuarioId, usuarioNome, acao, entidade, entidadeId, descricao);
        auditoriaRepository.save(auditoria);
    }
    
    @Transactional
    public void registrarLogin(Long usuarioId, String usuarioNome, String ipAddress) {
        Auditoria auditoria = new Auditoria();
        auditoria.setUsuarioId(usuarioId);
        auditoria.setUsuarioNome(usuarioNome);
        auditoria.setAcao("LOGIN");
        auditoria.setDescricao("Usuário realizou login no sistema");
        auditoria.setIpAddress(ipAddress);
        auditoriaRepository.save(auditoria);
    }
    
    @Transactional
    public void registrarLogout(Long usuarioId, String usuarioNome) {
        Auditoria auditoria = new Auditoria();
        auditoria.setUsuarioId(usuarioId);
        auditoria.setUsuarioNome(usuarioNome);
        auditoria.setAcao("LOGOUT");
        auditoria.setDescricao("Usuário realizou logout do sistema");
        auditoriaRepository.save(auditoria);
    }
    
    @Transactional
    public void registrarCriacao(Long usuarioId, String usuarioNome, String entidade, Long entidadeId, String descricao) {
        registrar(usuarioId, usuarioNome, "CRIAR", entidade, entidadeId, descricao);
    }
    
    @Transactional
    public void registrarEdicao(Long usuarioId, String usuarioNome, String entidade, Long entidadeId, String descricao) {
        registrar(usuarioId, usuarioNome, "EDITAR", entidade, entidadeId, descricao);
    }
    
    @Transactional
    public void registrarExclusao(Long usuarioId, String usuarioNome, String entidade, Long entidadeId, String descricao) {
        registrar(usuarioId, usuarioNome, "EXCLUIR", entidade, entidadeId, descricao);
    }
    
    public List<Auditoria> findByUsuario(Long usuarioId) {
        return auditoriaRepository.findByUsuarioIdOrderByDataHoraDesc(usuarioId);
    }
    
    public List<Auditoria> findByEntidade(String entidade, Long entidadeId) {
        return auditoriaRepository.findByEntidadeAndEntidadeIdOrderByDataHoraDesc(entidade, entidadeId);
    }
    
    public List<Auditoria> findRecentes() {
        return auditoriaRepository.findTop50ByOrderByDataHoraDesc();
    }
}
