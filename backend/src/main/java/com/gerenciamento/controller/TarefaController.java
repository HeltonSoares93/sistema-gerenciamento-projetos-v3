package com.gerenciamento.controller;

import com.gerenciamento.dto.TarefaRequestDTO;
import com.gerenciamento.dto.TarefaResponseDTO;
import com.gerenciamento.entity.StatusTarefa;
import com.gerenciamento.service.TarefaService;
import com.gerenciamento.config.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tarefas")
@CrossOrigin(origins = "http://localhost:3000")
public class TarefaController {
    
    @Autowired
    private TarefaService tarefaService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping
    public ResponseEntity<List<TarefaResponseDTO>> findAll(
            @RequestParam(required = false) Long projetoId,
            @RequestParam(required = false) StatusTarefa status) {
        if (projetoId != null) {
            return ResponseEntity.ok(tarefaService.findByProjetoId(projetoId));
        }
        if (status != null) {
            return ResponseEntity.ok(tarefaService.findByStatus(status));
        }
        return ResponseEntity.ok(tarefaService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TarefaResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(tarefaService.findById(id));
    }
    
    @PostMapping
    public ResponseEntity<TarefaResponseDTO> create(
            @Valid @RequestBody TarefaRequestDTO dto,
            @RequestHeader("Authorization") String authHeader) {
        Long usuarioId = getUserIdFromToken(authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaService.create(dto, usuarioId));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TarefaResponseDTO> update(
            @PathVariable Long id, 
            @Valid @RequestBody TarefaRequestDTO dto,
            @RequestHeader("Authorization") String authHeader) {
        Long usuarioId = getUserIdFromToken(authHeader);
        boolean isAdmin = isAdmin(authHeader);
        return ResponseEntity.ok(tarefaService.update(id, dto, usuarioId, isAdmin));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        Long usuarioId = getUserIdFromToken(authHeader);
        boolean isAdmin = isAdmin(authHeader);
        tarefaService.delete(id, usuarioId, isAdmin);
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
