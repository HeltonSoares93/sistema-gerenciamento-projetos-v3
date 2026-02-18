package com.gerenciamento.dto;

import com.gerenciamento.entity.StatusProjeto;
import java.time.LocalDateTime;
import java.util.Set;

public class ProjetoResponseDTO {
    private Long id;
    private String titulo;
    private String descricao;
    private UsuarioResponseDTO responsavel;
    private StatusProjeto status;
    private Set<UsuarioResponseDTO> integrantes;
    private Long totalTarefas;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public ProjetoResponseDTO() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public UsuarioResponseDTO getResponsavel() { return responsavel; }
    public void setResponsavel(UsuarioResponseDTO responsavel) { this.responsavel = responsavel; }
    
    public StatusProjeto getStatus() { return status; }
    public void setStatus(StatusProjeto status) { this.status = status; }
    
    public Set<UsuarioResponseDTO> getIntegrantes() { return integrantes; }
    public void setIntegrantes(Set<UsuarioResponseDTO> integrantes) { this.integrantes = integrantes; }
    
    public Long getTotalTarefas() { return totalTarefas; }
    public void setTotalTarefas(Long totalTarefas) { this.totalTarefas = totalTarefas; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
