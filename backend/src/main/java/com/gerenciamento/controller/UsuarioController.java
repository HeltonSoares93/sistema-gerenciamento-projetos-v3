package com.gerenciamento.controller;

import com.gerenciamento.dto.UsuarioRequestDTO;
import com.gerenciamento.dto.UsuarioResponseDTO;
import com.gerenciamento.service.UsuarioService;
import com.gerenciamento.config.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "http://localhost:3000")
public class UsuarioController {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> findAll() {
        return ResponseEntity.ok(usuarioService.findAllAtivos());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.findById(id));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> update(
            @PathVariable Long id, 
            @Valid @RequestBody UsuarioRequestDTO dto,
            @RequestHeader("Authorization") String authHeader) {
        Long usuarioId = getUserIdFromToken(authHeader);
        // Usuário só pode editar seu próprio perfil (exceto admin)
        boolean isAdmin = isAdmin(authHeader);
        if (!isAdmin && !id.equals(usuarioId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(usuarioService.update(id, dto));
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
