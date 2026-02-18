package com.gerenciamento.controller;

import com.gerenciamento.dto.ProjetoRequestDTO;
import com.gerenciamento.dto.ProjetoResponseDTO;
import com.gerenciamento.entity.StatusProjeto;
import com.gerenciamento.service.ProjetoService;
import com.gerenciamento.config.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projetos")
@CrossOrigin(origins = "http://localhost:3000")
public class ProjetoController {
    
    @Autowired
    private ProjetoService projetoService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping
    public ResponseEntity<List<ProjetoResponseDTO>> findAll(
            @RequestParam(required = false) StatusProjeto status) {
        if (status != null) {
            return ResponseEntity.ok(projetoService.findByStatus(status));
        }
        return ResponseEntity.ok(projetoService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProjetoResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(projetoService.findById(id));
    }
    
    @PostMapping
    public ResponseEntity<ProjetoResponseDTO> create(
            @Valid @RequestBody ProjetoRequestDTO dto,
            @RequestHeader("Authorization") String authHeader) {
        Long usuarioId = getUserIdFromToken(authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(projetoService.create(dto, usuarioId));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ProjetoResponseDTO> update(
            @PathVariable Long id, 
            @Valid @RequestBody ProjetoRequestDTO dto,
            @RequestHeader("Authorization") String authHeader) {
        Long usuarioId = getUserIdFromToken(authHeader);
        boolean isAdmin = isAdmin(authHeader);
        return ResponseEntity.ok(projetoService.update(id, dto, usuarioId, isAdmin));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        Long usuarioId = getUserIdFromToken(authHeader);
        boolean isAdmin = isAdmin(authHeader);
        projetoService.delete(id, usuarioId, isAdmin);
        return ResponseEntity.noContent().build();
    }
    
    private Long getUserIdFromToken(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return jwtUtil.getUserIdFromToken(token);
    }
    
    private boolean isAdmin(String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        String perfil = jwtUtil.getPerfilFromToken(token);
        return "SUPER_ADMIN".equals(perfil);
    }
}
