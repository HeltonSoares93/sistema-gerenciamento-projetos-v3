package com.gerenciamento.dto;

import com.gerenciamento.entity.StatusProjeto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public class ProjetoRequestDTO {
    
    @NotBlank(message = "Título é obrigatório")
    @Size(max = 100, message = "Título deve ter no máximo 100 caracteres")
    private String titulo;
    
    @Size(max = 45, message = "Descrição deve ter no máximo 45 caracteres")
    private String descricao;
    
    @NotNull(message = "Responsável é obrigatório")
    private Long responsavelId;
    
    private StatusProjeto status;
    
    private Set<Long> integrantesIds;
    
    public ProjetoRequestDTO() {}
    
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public Long getResponsavelId() { return responsavelId; }
    public void setResponsavelId(Long responsavelId) { this.responsavelId = responsavelId; }
    
    public StatusProjeto getStatus() { return status; }
    public void setStatus(StatusProjeto status) { this.status = status; }
    
    public Set<Long> getIntegrantesIds() { return integrantesIds; }
    public void setIntegrantesIds(Set<Long> integrantesIds) { this.integrantesIds = integrantesIds; }
}
