package com.gerenciamento.service;

import com.gerenciamento.dto.*;
import com.gerenciamento.entity.PerfilUsuario;
import com.gerenciamento.entity.Usuario;
import com.gerenciamento.exception.BusinessException;
import com.gerenciamento.exception.ResourceNotFoundException;
import com.gerenciamento.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AdminService {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private AuditoriaService auditoriaService;
    
    public List<UsuarioResponseDTO> findAll() {
        return usuarioRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
    
    public UsuarioResponseDTO findById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        return toResponseDTO(usuario);
    }
    
    @Transactional
    public UsuarioResponseDTO create(AdminUsuarioRequestDTO dto, Long adminId) {
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Já existe um usuário com este email");
        }
        
        Usuario usuario = new Usuario();
        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        usuario.setTelefone(dto.getTelefone());
        usuario.setPerfil(PerfilUsuario.valueOf(dto.getPerfil()));
        usuario.setAtivo(false); // Inativo até ativar via email
        usuario.setPrimeiroAcesso(true);
        
        // Gera senha temporária (será substituída quando usuário ativar conta)
        String senhaTemporaria = UUID.randomUUID().toString();
        usuario.setSenha(passwordEncoder.encode(senhaTemporaria));
        
        // Gera token de ativação
        String token = UUID.randomUUID().toString();
        usuario.setTokenAtivacao(token);
        usuario.setTokenAtivacaoExpiracao(LocalDateTime.now().plusHours(48));
        
        Usuario saved = usuarioRepository.save(usuario);
        
        // Envia email de ativação (não impede criação do usuário se falhar)
        try {
            emailService.enviarEmailAtivacao(saved.getEmail(), saved.getNome(), token);
        } catch (Exception e) {
            logger.error("Erro ao enviar email de ativação para {}: {}", saved.getEmail(), e.getMessage());
            // Continua mesmo se o email falhar - usuário foi criado e pode ser ativado manualmente
        }
        
        // Busca dados do admin para auditoria
        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin não encontrado"));
        
        // Registra auditoria
        auditoriaService.registrarCriacao(
                admin.getId(),
                admin.getNome(),
                "USUARIO",
                saved.getId(),
                "Admin criou usuário: " + saved.getNome() + " (" + saved.getEmail() + ")"
        );
        
        return toResponseDTO(saved);
    }
    
    @Transactional
    public UsuarioResponseDTO update(Long id, AdminUsuarioRequestDTO dto, Long adminId) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        
        if (usuarioRepository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new BusinessException("Já existe outro usuário com este email");
        }
        
        // Não permite alterar o perfil do SUPER_ADMIN principal (ID 1)
        if (usuario.getId() == 1 && !dto.getPerfil().equals("SUPER_ADMIN")) {
            throw new BusinessException("Não é possível alterar o perfil do administrador principal");
        }
        
        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        usuario.setTelefone(dto.getTelefone());
        usuario.setPerfil(PerfilUsuario.valueOf(dto.getPerfil()));
        
        Usuario updated = usuarioRepository.save(usuario);
        
        // Busca dados do admin para auditoria
        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin não encontrado"));
        
        // Registra auditoria
        auditoriaService.registrarEdicao(
                admin.getId(),
                admin.getNome(),
                "USUARIO",
                updated.getId(),
                "Admin editou usuário: " + updated.getNome()
        );
        
        return toResponseDTO(updated);
    }
    
    @Transactional
    public void delete(Long id, Long adminId) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        
        // Não permite excluir o SUPER_ADMIN principal (ID 1)
        if (usuario.getId() == 1) {
            throw new BusinessException("Não é possível excluir o administrador principal");
        }
        
        // Busca dados do admin para auditoria
        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin não encontrado"));
        
        // Registra auditoria antes de excluir
        auditoriaService.registrarExclusao(
                admin.getId(),
                admin.getNome(),
                "USUARIO",
                usuario.getId(),
                "Admin excluiu usuário: " + usuario.getNome() + " (" + usuario.getEmail() + ")"
        );
        
        usuarioRepository.delete(usuario);
    }
    
    @Transactional
    public void toggleStatus(Long id, Long adminId) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        
        // Não permite bloquear o SUPER_ADMIN principal (ID 1)
        if (usuario.getId() == 1) {
            throw new BusinessException("Não é possível bloquear o administrador principal");
        }
        
        boolean novoStatus = !usuario.isAtivo();
        usuario.setAtivo(novoStatus);
        usuarioRepository.save(usuario);
        
        // Envia email informando sobre o bloqueio/desbloqueio
        try {
            if (!novoStatus) {
                emailService.enviarEmailContaBloqueada(usuario.getEmail(), usuario.getNome());
            } else {
                emailService.enviarEmailContaAtivada(usuario.getEmail(), usuario.getNome());
            }
        } catch (Exception e) {
            logger.error("Erro ao enviar email de notificação para {}: {}", usuario.getEmail(), e.getMessage());
        }
        
        // Busca dados do admin para auditoria
        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin não encontrado"));
        
        // Registra auditoria
        String acao = novoStatus ? "Ativou" : "Bloqueou";
        auditoriaService.registrar(
                admin.getId(),
                admin.getNome(),
                novoStatus ? "ATIVAR_CONTA" : "BLOQUEAR_CONTA",
                "USUARIO",
                usuario.getId(),
                "Admin " + acao + " conta do usuário: " + usuario.getNome()
        );
    }
    
    @Transactional
    public void resetarSenha(Long id, AdminResetSenhaDTO dto, Long adminId) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        
        usuario.setSenha(passwordEncoder.encode(dto.getNovaSenha()));
        usuario.setPrimeiroAcesso(true); // Força troca de senha no próximo login
        usuarioRepository.save(usuario);
        
        // Busca dados do admin para auditoria
        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin não encontrado"));
        
        // Registra auditoria
        auditoriaService.registrar(
                admin.getId(),
                admin.getNome(),
                "RESETAR_SENHA",
                "USUARIO",
                usuario.getId(),
                "Admin resetou senha do usuário: " + usuario.getNome()
        );
    }
    
    @Transactional
    public void reenviarEmailAtivacao(Long id, Long adminId) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        
        if (usuario.isAtivo()) {
            throw new BusinessException("Usuário já está ativo");
        }
        
        // Gera novo token
        String token = UUID.randomUUID().toString();
        usuario.setTokenAtivacao(token);
        usuario.setTokenAtivacaoExpiracao(LocalDateTime.now().plusHours(48));
        usuarioRepository.save(usuario);
        
        // Reenvia email
        try {
            emailService.enviarEmailAtivacao(usuario.getEmail(), usuario.getNome(), token);
        } catch (Exception e) {
            logger.error("Erro ao reenviar email de ativação para {}: {}", usuario.getEmail(), e.getMessage());
            // Não lança exceção - apenas loga o erro
        }
        
        // Busca dados do admin para auditoria
        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin não encontrado"));
        
        // Registra auditoria
        auditoriaService.registrar(
                admin.getId(),
                admin.getNome(),
                "REENVIAR_EMAIL_ATIVACAO",
                "USUARIO",
                usuario.getId(),
                "Admin reenviou email de ativação para: " + usuario.getNome()
        );
    }
    
    private UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setEmail(usuario.getEmail());
        dto.setTelefone(usuario.getTelefone());
        dto.setPerfil(usuario.getPerfil().name());
        dto.setAtivo(usuario.isAtivo());
        dto.setCreatedAt(usuario.getCreatedAt());
        dto.setUpdatedAt(usuario.getUpdatedAt());
        return dto;
    }
}
