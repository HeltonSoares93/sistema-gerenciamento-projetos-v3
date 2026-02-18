package com.gerenciamento.service;

import com.gerenciamento.dto.*;
import com.gerenciamento.entity.StatusProjeto;
import com.gerenciamento.entity.StatusTarefa;
import com.gerenciamento.repository.ProjetoRepository;
import com.gerenciamento.repository.TarefaRepository;
import com.gerenciamento.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private ProjetoRepository projetoRepository;
    
    @Autowired
    private TarefaRepository tarefaRepository;
    
    @Autowired
    private ProjetoService projetoService;
    
    @Autowired
    private TarefaService tarefaService;
    
    public DashboardDTO getDashboardData() {
        DashboardDTO dashboard = new DashboardDTO();
        
        // Total de usuários
        dashboard.setTotalUsuarios(usuarioRepository.count());
        
        // Projetos por status
        Map<String, Long> projetosPorStatus = new HashMap<>();
        for (StatusProjeto status : StatusProjeto.values()) {
            projetosPorStatus.put(status.name(), projetoRepository.countByStatus(status));
        }
        dashboard.setProjetosPorStatus(projetosPorStatus);
        
        // Tarefas por status
        Map<String, Long> tarefasPorStatus = new HashMap<>();
        for (StatusTarefa status : StatusTarefa.values()) {
            tarefasPorStatus.put(status.name(), tarefaRepository.countByStatus(status));
        }
        dashboard.setTarefasPorStatus(tarefasPorStatus);
        
        // Últimos 5 projetos
        List<ProjetoResponseDTO> ultimosProjetos = projetoRepository.findTop5ByOrderByCreatedAtDesc()
                .stream()
                .map(this::toProjetoDTO)
                .collect(Collectors.toList());
        dashboard.setUltimosProjetos(ultimosProjetos);
        
        // Últimas 5 tarefas atualizadas
        List<TarefaResponseDTO> ultimasTarefas = tarefaRepository.findTop5ByOrderByUpdatedAtDesc()
                .stream()
                .map(this::toTarefaDTO)
                .collect(Collectors.toList());
        dashboard.setUltimasTarefas(ultimasTarefas);
        
        return dashboard;
    }
    
    private ProjetoResponseDTO toProjetoDTO(com.gerenciamento.entity.Projeto projeto) {
        ProjetoResponseDTO dto = new ProjetoResponseDTO();
        dto.setId(projeto.getId());
        dto.setTitulo(projeto.getTitulo());
        dto.setDescricao(projeto.getDescricao());
        dto.setStatus(projeto.getStatus());
        dto.setTotalTarefas(tarefaRepository.countByProjetoId(projeto.getId()));
        dto.setCreatedAt(projeto.getCreatedAt());
        dto.setUpdatedAt(projeto.getUpdatedAt());
        return dto;
    }
    
    private TarefaResponseDTO toTarefaDTO(com.gerenciamento.entity.Tarefa tarefa) {
        TarefaResponseDTO dto = new TarefaResponseDTO();
        dto.setId(tarefa.getId());
        dto.setTitulo(tarefa.getTitulo());
        dto.setDescricao(tarefa.getDescricao());
        dto.setStatus(tarefa.getStatus());
        dto.setJustificativaPendencia(tarefa.getJustificativaPendencia());
        dto.setCreatedAt(tarefa.getCreatedAt());
        dto.setUpdatedAt(tarefa.getUpdatedAt());
        return dto;
    }
}
