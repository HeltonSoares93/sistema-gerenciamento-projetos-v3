package com.gerenciamento.dto;

import java.util.Map;

public class DashboardDTO {
    private long totalUsuarios;
    private Map<String, Long> projetosPorStatus;
    private Map<String, Long> tarefasPorStatus;
    private java.util.List<ProjetoResponseDTO> ultimosProjetos;
    private java.util.List<TarefaResponseDTO> ultimasTarefas;
    
    public DashboardDTO() {}
    
    public long getTotalUsuarios() { return totalUsuarios; }
    public void setTotalUsuarios(long totalUsuarios) { this.totalUsuarios = totalUsuarios; }
    
    public Map<String, Long> getProjetosPorStatus() { return projetosPorStatus; }
    public void setProjetosPorStatus(Map<String, Long> projetosPorStatus) { this.projetosPorStatus = projetosPorStatus; }
    
    public Map<String, Long> getTarefasPorStatus() { return tarefasPorStatus; }
    public void setTarefasPorStatus(Map<String, Long> tarefasPorStatus) { this.tarefasPorStatus = tarefasPorStatus; }
    
    public java.util.List<ProjetoResponseDTO> getUltimosProjetos() { return ultimosProjetos; }
    public void setUltimosProjetos(java.util.List<ProjetoResponseDTO> ultimosProjetos) { this.ultimosProjetos = ultimosProjetos; }
    
    public java.util.List<TarefaResponseDTO> getUltimasTarefas() { return ultimasTarefas; }
    public void setUltimasTarefas(java.util.List<TarefaResponseDTO> ultimasTarefas) { this.ultimasTarefas = ultimasTarefas; }
}
