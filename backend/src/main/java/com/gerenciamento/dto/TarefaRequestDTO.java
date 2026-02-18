package com.gerenciamento.dto;

import com.gerenciamento.entity.StatusTarefa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public class TarefaRequestDTO {
    
    @NotBlank(message = "Título é obrigatório")
    @Size(max = 100, message = "Título deve ter no máximo 100 caracteres")
    private String titulo;
    
    @Size(max = 45, message = "Descrição deve ter no máximo 45 caracteres")
    private String descricao;
    
    @NotNull(message = "Responsável é obrigatório")
    private Long responsavelId;
    
    @NotNull(message = "Projeto é obrigatório")
    private Long projetoId;
    
    private StatusTarefa status;
    
    @Size(max = 255, message = "Justificativa deve ter no máximo 255 caracteres")
    private String justificativaPendencia;
    
    private Set<Long> executoresIds;
    
    public TarefaRequestDTO() {}
    
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public Long getResponsavelId() { return responsavelId; }
    public void setResponsavelId(Long responsavelId) { this.responsavelId = responsavelId; }
    
    public Long getProjetoId() { return projetoId; }
    public void setProjetoId(Long projetoId) { this.projetoId = projetoId; }
    
    public StatusTarefa getStatus() { return status; }
    public void setStatus(StatusTarefa status) { this.status = status; }
    
    public String getJustificativaPendencia() { return justificativaPendencia; }
    public void setJustificativaPendencia(String justificativaPendencia) { this.justificativaPendencia = justificativaPendencia; }
    
    public Set<Long> getExecutoresIds() { return executoresIds; }
    public void setExecutoresIds(Set<Long> executoresIds) { this.executoresIds = executoresIds; }
}
