package com.gerenciamento.service;

import com.gerenciamento.config.JwtUtil;
import com.gerenciamento.dto.*;
import com.gerenciamento.entity.PerfilUsuario;
import com.gerenciamento.entity.Usuario;
import com.gerenciamento.exception.BusinessException;
import com.gerenciamento.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private AuditoriaService auditoriaService;
    
    public LoginResponseDTO login(LoginRequestDTO dto, String ipAddress) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getSenha())
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            Usuario usuario = usuarioRepository.findByEmail(dto.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("Credenciais inválidas"));
            
            // Atualiza data do último acesso
            usuario.setDataUltimoAcesso(LocalDateTime.now());
            usuarioRepository.save(usuario);
            
            // Registra auditoria
            auditoriaService.registrarLogin(usuario.getId(), usuario.getNome(), ipAddress);
            
            String token = jwtUtil.generateToken(
                    usuario.getEmail(), 
                    usuario.getPerfil().name(), 
                    usuario.getId()
            );
            
            return new LoginResponseDTO(
                    token,
                    usuario.getId(),
                    usuario.getNome(),
                    usuario.getEmail(),
                    usuario.getPerfil().name(),
                    usuario.isPrimeiroAcesso()
            );
            
        } catch (BadCredentialsException e) {
            throw new BusinessException("Email ou senha inválidos");
        }
    }
    
    @Transactional
    public void ativarConta(AtivacaoRequestDTO dto) {
        if (!dto.getSenha().equals(dto.getConfirmarSenha())) {
            throw new BusinessException("As senhas não coincidem");
        }
        
        Usuario usuario = usuarioRepository.findByTokenAtivacao(dto.getToken())
                .orElseThrow(() -> new BusinessException("Token de ativação inválido"));
        
        if (usuario.getTokenAtivacaoExpiracao().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Token de ativação expirado. Solicite um novo cadastro ao administrador.");
        }
        
        if (usuario.isAtivo()) {
            throw new BusinessException("Conta já está ativa");
        }
        
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuario.setAtivo(true);
        usuario.setPrimeiroAcesso(false);
        usuario.setTokenAtivacao(null);
        usuario.setTokenAtivacaoExpiracao(null);
        
        usuarioRepository.save(usuario);
        
        // Registra auditoria
        auditoriaService.registrar(
                usuario.getId(), 
                usuario.getNome(), 
                "ATIVAR", 
                "USUARIO", 
                usuario.getId(), 
                "Usuário ativou conta via link de ativação"
        );
    }
    
    @Transactional
    public void solicitarRecuperacaoSenha(RecuperarSenhaRequestDTO dto) {
        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new BusinessException("Email não encontrado"));
        
        if (!usuario.isAtivo()) {
            throw new BusinessException("Conta bloqueada ou não ativada");
        }
        
        // Gera token de recuperação
        String token = UUID.randomUUID().toString();
        usuario.setTokenRecuperacao(token);
        usuario.setTokenRecuperacaoExpiracao(LocalDateTime.now().plusHours(24));
        
        usuarioRepository.save(usuario);
        
        // Envia email
        emailService.enviarEmailRecuperacaoSenha(usuario.getEmail(), usuario.getNome(), token);
        
        // Registra auditoria
        auditoriaService.registrar(
                usuario.getId(), 
                usuario.getNome(), 
                "SOLICITAR_RECUPERACAO_SENHA", 
                "USUARIO", 
                usuario.getId(), 
                "Solicitou recuperação de senha"
        );
    }
    
    @Transactional
    public void redefinirSenha(RedefinirSenhaRequestDTO dto) {
        if (!dto.getSenha().equals(dto.getConfirmarSenha())) {
            throw new BusinessException("As senhas não coincidem");
        }
        
        Usuario usuario = usuarioRepository.findByTokenRecuperacao(dto.getToken())
                .orElseThrow(() -> new BusinessException("Token de recuperação inválido"));
        
        if (usuario.getTokenRecuperacaoExpiracao().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Token de recuperação expirado. Solicite uma nova recuperação.");
        }
        
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuario.setTokenRecuperacao(null);
        usuario.setTokenRecuperacaoExpiracao(null);
        
        usuarioRepository.save(usuario);
        
        // Envia email confirmando alteração
        emailService.enviarEmailSenhaAlterada(usuario.getEmail(), usuario.getNome());
        
        // Registra auditoria
        auditoriaService.registrar(
                usuario.getId(), 
                usuario.getNome(), 
                "REDEFINIR_SENHA", 
                "USUARIO", 
                usuario.getId(), 
                "Redefiniu senha via link de recuperação"
        );
    }
    
    public UsuarioResponseDTO getUsuarioLogado(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
        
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
