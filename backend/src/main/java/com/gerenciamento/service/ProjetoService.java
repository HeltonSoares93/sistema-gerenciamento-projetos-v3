package com.gerenciamento.service;

import com.gerenciamento.dto.*;
import com.gerenciamento.entity.*;
import com.gerenciamento.exception.BusinessException;
import com.gerenciamento.exception.ResourceNotFoundException;
import com.gerenciamento.repository.ProjetoRepository;
import com.gerenciamento.repository.TarefaRepository;
import com.gerenciamento.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProjetoService {
    
    @Autowired
    private ProjetoRepository projetoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private TarefaRepository tarefaRepository;
    
    @Autowired
    private AuditoriaService auditoriaService;
    
    public List<ProjetoResponseDTO> findAll() {
        return projetoRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
    
    public List<ProjetoResponseDTO> findByStatus(StatusProjeto status) {
        return projetoRepository.findByStatus(status).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
    
    public ProjetoResponseDTO findById(Long id) {
        Projeto projeto = projetoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado com ID: " + id));
        return toResponseDTO(projeto);
    }
    
    @Transactional
    public ProjetoResponseDTO create(ProjetoRequestDTO dto, Long usuarioId) {
        Usuario responsavel = usuarioRepository.findById(dto.getResponsavelId())
                .orElseThrow(() -> new ResourceNotFoundException("Responsável não encontrado"));
        
        Usuario criador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        
        Projeto projeto = new Projeto();
        projeto.setTitulo(dto.getTitulo());
        projeto.setDescricao(dto.getDescricao());
        projeto.setResponsavel(responsavel);
        projeto.setStatus(StatusProjeto.PLANEJAMENTO);
        
        if (dto.getIntegrantesIds() != null && !dto.getIntegrantesIds().isEmpty()) {
            Set<Usuario> integrantes = new HashSet<>();
            for (Long uid : dto.getIntegrantesIds()) {
                Usuario integrante = usuarioRepository.findById(uid)
                        .orElseThrow(() -> new ResourceNotFoundException("Integrante não encontrado: " + uid));
                integrantes.add(integrante);
            }
            projeto.setIntegrantes(integrantes);
        }
        
        Projeto saved = projetoRepository.save(projeto);
        
        // Registra auditoria
        auditoriaService.registrarCriacao(
                usuarioId,
                criador.getNome(),
                "PROJETO",
                saved.getId(),
                "Criou projeto: " + saved.getTitulo()
        );
        
        return toResponseDTO(saved);
    }
    
    @Transactional
    public ProjetoResponseDTO update(Long id, ProjetoRequestDTO dto, Long usuarioId, boolean isAdmin) {
        Projeto projeto = projetoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado com ID: " + id));
        
        // Verifica permissão: só responsável ou admin pode editar
        if (!isAdmin && !projeto.getResponsavel().getId().equals(usuarioId)) {
            throw new BusinessException("Você não tem permissão para editar este projeto. Somente o responsável pode editar.");
        }
        
        StatusProjeto statusAnterior = projeto.getStatus();
        
        Usuario responsavel = usuarioRepository.findById(dto.getResponsavelId())
                .orElseThrow(() -> new ResourceNotFoundException("Responsável não encontrado"));
        
        Usuario editor = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        
        projeto.setTitulo(dto.getTitulo());
        projeto.setDescricao(dto.getDescricao());
        projeto.setResponsavel(responsavel);
        
        if (dto.getStatus() != null) {
            projeto.setStatus(dto.getStatus());
        }
        
        if (dto.getIntegrantesIds() != null) {
            Set<Usuario> integrantes = new HashSet<>();
            for (Long uid : dto.getIntegrantesIds()) {
                Usuario integrante = usuarioRepository.findById(uid)
                        .orElseThrow(() -> new ResourceNotFoundException("Integrante não encontrado: " + uid));
                integrantes.add(integrante);
            }
            projeto.setIntegrantes(integrantes);
        }
        
        Projeto updated = projetoRepository.save(projeto);
        
        // Regra: Se projeto foi cancelado, cancelar tarefas não-finalizadas
        if (dto.getStatus() == StatusProjeto.CANCELADO && statusAnterior != StatusProjeto.CANCELADO) {
            cancelarTarefasNaoFinalizadas(projeto, usuarioId, editor.getNome());
        }
        
        // Registra auditoria
        auditoriaService.registrarEdicao(
                usuarioId,
                editor.getNome(),
                "PROJETO",
                updated.getId(),
                "Editou projeto: " + updated.getTitulo()
        );
        
        return toResponseDTO(updated);
    }
    
    @Transactional
    public void delete(Long id, Long usuarioId, boolean isAdmin) {
        Projeto projeto = projetoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado com ID: " + id));
        
        // Verifica permissão: só responsável ou admin pode excluir
        if (!isAdmin && !projeto.getResponsavel().getId().equals(usuarioId)) {
            throw new BusinessException("Você não tem permissão para excluir este projeto. Somente o responsável pode excluir.");
        }
        
        long totalTarefas = tarefaRepository.countByProjetoId(id);
        if (totalTarefas > 0) {
            throw new BusinessException("Não é possível excluir o projeto pois existem " + totalTarefas + " tarefa(s) vinculada(s).");
        }
        
        Usuario excluidor = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        
        // Registra auditoria antes de excluir
        auditoriaService.registrarExclusao(
                usuarioId,
                excluidor.getNome(),
                "PROJETO",
                projeto.getId(),
                "Excluiu projeto: " + projeto.getTitulo()
        );
        
        projetoRepository.delete(projeto);
    }
    
    private void cancelarTarefasNaoFinalizadas(Projeto projeto, Long usuarioId, String usuarioNome) {
        List<Tarefa> tarefas = tarefaRepository.findByProjetoId(projeto.getId());
        for (Tarefa tarefa : tarefas) {
            if (tarefa.getStatus() != StatusTarefa.FINALIZADO) {
                tarefa.setStatus(StatusTarefa.CANCELADO);
                tarefaRepository.save(tarefa);
                
                // Registra auditoria
                auditoriaService.registrarEdicao(
                        usuarioId,
                        usuarioNome,
                        "TAREFA",
                        tarefa.getId(),
                        "Tarefa cancelada automaticamente por cancelamento do projeto: " + projeto.getTitulo()
                );
            }
        }
    }
    
    private ProjetoResponseDTO toResponseDTO(Projeto projeto) {
        ProjetoResponseDTO dto = new ProjetoResponseDTO();
        dto.setId(projeto.getId());
        dto.setTitulo(projeto.getTitulo());
        dto.setDescricao(projeto.getDescricao());
        dto.setResponsavel(toUsuarioDTO(projeto.getResponsavel()));
        dto.setStatus(projeto.getStatus());
        dto.setIntegrantes(projeto.getIntegrantes().stream()
                .map(this::toUsuarioDTO)
                .collect(Collectors.toSet()));
        dto.setTotalTarefas(tarefaRepository.countByProjetoId(projeto.getId()));
        dto.setCreatedAt(projeto.getCreatedAt());
        dto.setUpdatedAt(projeto.getUpdatedAt());
        return dto;
    }
    
    private UsuarioResponseDTO toUsuarioDTO(Usuario usuario) {
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setEmail(usuario.getEmail());
        dto.setTelefone(usuario.getTelefone());
        dto.setPerfil(usuario.getPerfil().name());
        dto.setAtivo(usuario.isAtivo());
        return dto;
    }
}
