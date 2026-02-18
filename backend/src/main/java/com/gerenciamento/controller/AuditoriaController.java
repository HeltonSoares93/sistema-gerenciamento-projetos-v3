package com.gerenciamento.controller;

import com.gerenciamento.entity.Auditoria;
import com.gerenciamento.service.AuditoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
@CrossOrigin(origins = "http://localhost:3000")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AuditoriaController {
    
    @Autowired
    private AuditoriaService auditoriaService;
    
    @GetMapping("/recentes")
    public ResponseEntity<List<Auditoria>> findRecentes() {
        return ResponseEntity.ok(auditoriaService.findRecentes());
    }
    
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Auditoria>> findByUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(auditoriaService.findByUsuario(usuarioId));
    }
    
    @GetMapping("/entidade/{entidade}/{entidadeId}")
    public ResponseEntity<List<Auditoria>> findByEntidade(
            @PathVariable String entidade,
            @PathVariable Long entidadeId) {
        return ResponseEntity.ok(auditoriaService.findByEntidade(entidade, entidadeId));
    }
}
