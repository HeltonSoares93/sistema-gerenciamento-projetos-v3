package com.gerenciamento.dto;

import com.gerenciamento.entity.StatusTarefa;
import java.time.LocalDateTime;
import java.util.Set;

public class TarefaResponseDTO {
    private Long id;
    private String titulo;
    private String descricao;
    private UsuarioResponseDTO responsavel;
    private ProjetoSimpleDTO projeto;
    private StatusTarefa status;
    private String justificativaPendencia;
    private Set<UsuarioResponseDTO> executores;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public TarefaResponseDTO() {}
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public UsuarioResponseDTO getResponsavel() { return responsavel; }
    public void setResponsavel(UsuarioResponseDTO responsavel) { this.responsavel = responsavel; }
    
    public ProjetoSimpleDTO getProjeto() { return projeto; }
    public void setProjeto(ProjetoSimpleDTO projeto) { this.projeto = projeto; }
    
    public StatusTarefa getStatus() { return status; }
    public void setStatus(StatusTarefa status) { this.status = status; }
    
    public String getJustificativaPendencia() { return justificativaPendencia; }
    public void setJustificativaPendencia(String justificativaPendencia) { this.justificativaPendencia = justificativaPendencia; }
    
    public Set<UsuarioResponseDTO> getExecutores() { return executores; }
    public void setExecutores(Set<UsuarioResponseDTO> executores) { this.executores = executores; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
