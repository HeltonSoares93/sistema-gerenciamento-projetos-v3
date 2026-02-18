package com.gerenciamento.repository;

import com.gerenciamento.entity.StatusTarefa;
import com.gerenciamento.entity.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
    List<Tarefa> findByProjetoId(Long projetoId);
    List<Tarefa> findByStatus(StatusTarefa status);
    long countByProjetoId(Long projetoId);
    
    @Query("SELECT COUNT(t) FROM Tarefa t WHERE t.status = :status")
    long countByStatus(StatusTarefa status);
    
    @Query("SELECT t FROM Tarefa t ORDER BY t.updatedAt DESC")
    List<Tarefa> findTop5ByOrderByUpdatedAtDesc();
}
