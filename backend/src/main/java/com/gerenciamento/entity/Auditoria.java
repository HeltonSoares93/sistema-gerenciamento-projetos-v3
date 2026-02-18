package com.gerenciamento.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
public class Auditoria {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "usuario_id")
    private Long usuarioId;
    
    @Column(name = "usuario_nome", length = 100)
    private String usuarioNome;
    
    @Column(name = "acao", length = 50, nullable = false)
    private String acao; // CRIAR, EDITAR, EXCLUIR, LOGIN, LOGOUT, ATIVAR, RECUPERAR_SENHA
    
    @Column(name = "entidade", length = 50)
    private String entidade; // USUARIO, PROJETO, TAREFA
    
    @Column(name = "entidade_id")
    private Long entidadeId;
    
    @Column(name = "descricao", length = 500)
    private String descricao;
    
    @Column(name = "ip_address", length = 50)
    private String ipAddress;
    
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;
    
    @PrePersist
    protected void onCreate() {
        dataHora = LocalDateTime.now();
    }
    
    public Auditoria() {}
    
    public Auditoria(Long usuarioId, String usuarioNome, String acao, String entidade, Long entidadeId, String descricao) {
        this.usuarioId = usuarioId;
        this.usuarioNome = usuarioNome;
        this.acao = acao;
        this.entidade = entidade;
        this.entidadeId = entidadeId;
        this.descricao = descricao;
    }
    
    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    
    public String getUsuarioNome() { return usuarioNome; }
    public void setUsuarioNome(String usuarioNome) { this.usuarioNome = usuarioNome; }
    
    public String getAcao() { return acao; }
    public void setAcao(String acao) { this.acao = acao; }
    
    public String getEntidade() { return entidade; }
    public void setEntidade(String entidade) { this.entidade = entidade; }
    
    public Long getEntidadeId() { return entidadeId; }
    public void setEntidadeId(Long entidadeId) { this.entidadeId = entidadeId; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}
