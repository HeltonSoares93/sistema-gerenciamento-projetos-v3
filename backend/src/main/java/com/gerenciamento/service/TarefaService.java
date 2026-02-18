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
public class TarefaService {
    
    @Autowired
    private TarefaRepository tarefaRepository;
    
    @Autowired
    private ProjetoRepository projetoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private AuditoriaService auditoriaService;
    
    public List<TarefaResponseDTO> findAll() {
        return tarefaRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
    
    public List<TarefaResponseDTO> findByStatus(StatusTarefa status) {
        return tarefaRepository.findByStatus(status).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
    
    public List<TarefaResponseDTO> findByProjetoId(Long projetoId) {
        return tarefaRepository.findByProjetoId(projetoId).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
    
    public TarefaResponseDTO findById(Long id) {
        Tarefa tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada com ID: " + id));
        return toResponseDTO(tarefa);
    }
    
    @Transactional
    public TarefaResponseDTO create(TarefaRequestDTO dto, Long usuarioId) {
        Projeto projeto = projetoRepository.findById(dto.getProjetoId())
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado"));
        
        Usuario responsavel = usuarioRepository.findById(dto.getResponsavelId())
                .orElseThrow(() -> new ResourceNotFoundException("Responsável não encontrado"));
        
        Usuario criador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        
        Tarefa tarefa = new Tarefa();
        tarefa.setTitulo(dto.getTitulo());
        tarefa.setDescricao(dto.getDescricao());
        tarefa.setResponsavel(responsavel);
        tarefa.setProjeto(projeto);
        tarefa.setStatus(dto.getStatus() != null ? dto.getStatus() : StatusTarefa.PLANEJAMENTO);
        
        // Validação: justificativa obrigatória se status = PENDENTE
        if (tarefa.getStatus() == StatusTarefa.PENDENTE) {
            if (dto.getJustificativaPendencia() == null || dto.getJustificativaPendencia().trim().isEmpty()) {
                throw new BusinessException("Justificativa é obrigatória quando o status é PENDENTE");
            }
            tarefa.setJustificativaPendencia(dto.getJustificativaPendencia());
        }
        
        if (dto.getExecutoresIds() != null && !dto.getExecutoresIds().isEmpty()) {
            Set<Usuario> executores = new HashSet<>();
            for (Long uid : dto.getExecutoresIds()) {
                Usuario executor = usuarioRepository.findById(uid)
                        .orElseThrow(() -> new ResourceNotFoundException("Executor não encontrado: " + uid));
                executores.add(executor);
            }
            tarefa.setExecutores(executores);
        }
        
        Tarefa saved = tarefaRepository.save(tarefa);
        
        // Registra auditoria
        auditoriaService.registrarCriacao(
                usuarioId,
                criador.getNome(),
                "TAREFA",
                saved.getId(),
                "Criou tarefa: " + saved.getTitulo() + " no projeto: " + projeto.getTitulo()
        );
        
        return toResponseDTO(saved);
    }
    
    @Transactional
    public TarefaResponseDTO update(Long id, TarefaRequestDTO dto, Long usuarioId, boolean isAdmin) {
        Tarefa tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada com ID: " + id));
        
        // Verifica permissão: só responsável ou admin pode editar
        if (!isAdmin && !tarefa.getResponsavel().getId().equals(usuarioId)) {
            throw new BusinessException("Você não tem permissão para editar esta tarefa. Somente o responsável pode editar.");
        }
        
        Projeto projeto = projetoRepository.findById(dto.getProjetoId())
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado"));
        
        Usuario responsavel = usuarioRepository.findById(dto.getResponsavelId())
                .orElseThrow(() -> new ResourceNotFoundException("Responsável não encontrado"));
        
        Usuario editor = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        
        tarefa.setTitulo(dto.getTitulo());
        tarefa.setDescricao(dto.getDescricao());
        tarefa.setResponsavel(responsavel);
        tarefa.setProjeto(projeto);
        
        if (dto.getStatus() != null) {
            tarefa.setStatus(dto.getStatus());
        }
        
        // Validação: justificativa obrigatória se status = PENDENTE
        if (tarefa.getStatus() == StatusTarefa.PENDENTE) {
            if (dto.getJustificativaPendencia() == null || dto.getJustificativaPendencia().trim().isEmpty()) {
                throw new BusinessException("Justificativa é obrigatória quando o status é PENDENTE");
            }
            tarefa.setJustificativaPendencia(dto.getJustificativaPendencia());
        } else {
            tarefa.setJustificativaPendencia(null);
        }
        
        if (dto.getExecutoresIds() != null) {
            Set<Usuario> executores = new HashSet<>();
            for (Long uid : dto.getExecutoresIds()) {
                Usuario executor = usuarioRepository.findById(uid)
                        .orElseThrow(() -> new ResourceNotFoundException("Executor não encontrado: " + uid));
                executores.add(executor);
            }
            tarefa.setExecutores(executores);
        }
        
        Tarefa updated = tarefaRepository.save(tarefa);
        
        // Registra auditoria
        auditoriaService.registrarEdicao(
                usuarioId,
                editor.getNome(),
                "TAREFA",
                updated.getId(),
                "Editou tarefa: " + updated.getTitulo()
        );
        
        return toResponseDTO(updated);
    }
    
    @Transactional
    public void delete(Long id, Long usuarioId, boolean isAdmin) {
        Tarefa tarefa = tarefaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada com ID: " + id));
        
        // Verifica permissão: só responsável ou admin pode excluir
        if (!isAdmin && !tarefa.getResponsavel().getId().equals(usuarioId)) {
            throw new BusinessException("Você não tem permissão para excluir esta tarefa. Somente o responsável pode excluir.");
        }
        
        Usuario excluidor = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        
        // Registra auditoria antes de excluir
        auditoriaService.registrarExclusao(
                usuarioId,
                excluidor.getNome(),
                "TAREFA",
                tarefa.getId(),
                "Excluiu tarefa: " + tarefa.getTitulo()
        );
        
        tarefaRepository.delete(tarefa);
    }
    
    private TarefaResponseDTO toResponseDTO(Tarefa tarefa) {
        TarefaResponseDTO dto = new TarefaResponseDTO();
        dto.setId(tarefa.getId());
        dto.setTitulo(tarefa.getTitulo());
        dto.setDescricao(tarefa.getDescricao());
        dto.setResponsavel(toUsuarioDTO(tarefa.getResponsavel()));
        dto.setProjeto(new ProjetoSimpleDTO(tarefa.getProjeto().getId(), tarefa.getProjeto().getTitulo()));
        dto.setStatus(tarefa.getStatus());
        dto.setJustificativaPendencia(tarefa.getJustificativaPendencia());
        dto.setExecutores(tarefa.getExecutores().stream()
                .map(this::toUsuarioDTO)
                .collect(Collectors.toSet()));
        dto.setCreatedAt(tarefa.getCreatedAt());
        dto.setUpdatedAt(tarefa.getUpdatedAt());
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
