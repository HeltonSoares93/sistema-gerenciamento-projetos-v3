package com.gerenciamento.controller;

import com.gerenciamento.dto.*;
import com.gerenciamento.service.AdminService;
import com.gerenciamento.config.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioResponseDTO>> findAll() {
        return ResponseEntity.ok(adminService.findAll());
    }
    
    @GetMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.findById(id));
    }
    
    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponseDTO> create(
            @Valid @RequestBody AdminUsuarioRequestDTO dto,
            @RequestHeader("Authorization") String authHeader) {
        Long adminId = getUserIdFromToken(authHeader);
        return ResponseEntity.ok(adminService.create(dto, adminId));
    }
    
    @PutMapping("/usuarios/{id}")
    public ResponseEntity<UsuarioResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody AdminUsuarioRequestDTO dto,
            @RequestHeader("Authorization") String authHeader) {
        Long adminId = getUserIdFromToken(authHeader);
        return ResponseEntity.ok(adminService.update(id, dto, adminId));
    }
    
    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        Long adminId = getUserIdFromToken(authHeader);
        adminService.delete(id, adminId);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/usuarios/{id}/toggle-status")
    public ResponseEntity<Void> toggleStatus(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        Long adminId = getUserIdFromToken(authHeader);
        adminService.toggleStatus(id, adminId);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/usuarios/{id}/resetar-senha")
    public ResponseEntity<Void> resetarSenha(
            @PathVariable Long id,
            @Valid @RequestBody AdminResetSenhaDTO dto,
            @RequestHeader("Authorization") String authHeader) {
        Long adminId = getUserIdFromToken(authHeader);
        adminService.resetarSenha(id, dto, adminId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/usuarios/{id}/reenviar-ativacao")
    public ResponseEntity<Void> reenviarEmailAtivacao(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        Long adminId = getUserIdFromToken(authHeader);
        adminService.reenviarEmailAtivacao(id, adminId);
        return ResponseEntity.ok().build();
    }
    
    private Long getUserIdFromToken(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtUtil.getUserIdFromToken(token);
    }
}
