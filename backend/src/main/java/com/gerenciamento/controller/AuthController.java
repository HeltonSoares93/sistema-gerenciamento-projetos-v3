package com.gerenciamento.controller;

import com.gerenciamento.dto.*;
import com.gerenciamento.service.AuthService;
import com.gerenciamento.service.AuditoriaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private AuditoriaService auditoriaService;
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto, HttpServletRequest request) {
        String ipAddress = getClientIpAddress(request);
        return ResponseEntity.ok(authService.login(dto, ipAddress));
    }
    
    @PostMapping("/ativar")
    public ResponseEntity<Void> ativarConta(@Valid @RequestBody AtivacaoRequestDTO dto) {
        authService.ativarConta(dto);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/recuperar-senha")
    public ResponseEntity<Void> solicitarRecuperacaoSenha(@Valid @RequestBody RecuperarSenhaRequestDTO dto) {
        authService.solicitarRecuperacaoSenha(dto);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/redefinir-senha")
    public ResponseEntity<Void> redefinirSenha(@Valid @RequestBody RedefinirSenhaRequestDTO dto) {
        authService.redefinirSenha(dto);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> getUsuarioLogado(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(authService.getUsuarioLogado(userDetails.getUsername()));
    }
    
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal UserDetails userDetails) {
        // Aqui você poderia invalidar o token no futuro (blacklist)
        // Por enquanto apenas registramos a auditoria
        return ResponseEntity.ok().build();
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
