package com.gerenciamento.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String nome;
    
    @Column(nullable = false, length = 100, unique = true)
    private String email;
    
    @Column(length = 20)
    private String telefone;
    
    @Column(nullable = false, length = 255)
    private String senha;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PerfilUsuario perfil = PerfilUsuario.USUARIO;
    
    @Column(nullable = false)
    private boolean ativo = false; // false até ativar via email
    
    @Column(name = "primeiro_acesso", nullable = false)
    private boolean primeiroAcesso = true; // true até definir senha no primeiro acesso
    
    @Column(name = "token_ativacao", length = 255)
    private String tokenAtivacao;
    
    @Column(name = "token_ativacao_expiracao")
    private LocalDateTime tokenAtivacaoExpiracao;
    
    @Column(name = "token_recuperacao", length = 255)
    private String tokenRecuperacao;
    
    @Column(name = "token_recuperacao_expiracao")
    private LocalDateTime tokenRecuperacaoExpiracao;
    
    @Column(name = "data_ultimo_acesso")
    private LocalDateTime dataUltimoAcesso;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public Usuario() {}
    
    public Usuario(String nome, String email, String telefone) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
    }
    
    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
    
    public PerfilUsuario getPerfil() { return perfil; }
    public void setPerfil(PerfilUsuario perfil) { this.perfil = perfil; }
    
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    
    public boolean isPrimeiroAcesso() { return primeiroAcesso; }
    public void setPrimeiroAcesso(boolean primeiroAcesso) { this.primeiroAcesso = primeiroAcesso; }
    
    public String getTokenAtivacao() { return tokenAtivacao; }
    public void setTokenAtivacao(String tokenAtivacao) { this.tokenAtivacao = tokenAtivacao; }
    
    public LocalDateTime getTokenAtivacaoExpiracao() { return tokenAtivacaoExpiracao; }
    public void setTokenAtivacaoExpiracao(LocalDateTime tokenAtivacaoExpiracao) { this.tokenAtivacaoExpiracao = tokenAtivacaoExpiracao; }
    
    public String getTokenRecuperacao() { return tokenRecuperacao; }
    public void setTokenRecuperacao(String tokenRecuperacao) { this.tokenRecuperacao = tokenRecuperacao; }
    
    public LocalDateTime getTokenRecuperacaoExpiracao() { return tokenRecuperacaoExpiracao; }
    public void setTokenRecuperacaoExpiracao(LocalDateTime tokenRecuperacaoExpiracao) { this.tokenRecuperacaoExpiracao = tokenRecuperacaoExpiracao; }
    
    public LocalDateTime getDataUltimoAcesso() { return dataUltimoAcesso; }
    public void setDataUltimoAcesso(LocalDateTime dataUltimoAcesso) { this.dataUltimoAcesso = dataUltimoAcesso; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public boolean isSuperAdmin() {
        return this.perfil == PerfilUsuario.SUPER_ADMIN;
    }
}
