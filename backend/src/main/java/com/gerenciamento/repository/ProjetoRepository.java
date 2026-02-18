package com.gerenciamento.repository;

import com.gerenciamento.entity.Projeto;
import com.gerenciamento.entity.StatusProjeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjetoRepository extends JpaRepository<Projeto, Long> {
    List<Projeto> findByStatus(StatusProjeto status);
    
    @Query("SELECT COUNT(p) FROM Projeto p WHERE p.status = :status")
    long countByStatus(StatusProjeto status);
    
    @Query("SELECT p FROM Projeto p ORDER BY p.createdAt DESC")
    List<Projeto> findTop5ByOrderByCreatedAtDesc();
}
