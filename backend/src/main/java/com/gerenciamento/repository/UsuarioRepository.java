package com.gerenciamento.repository;

import com.gerenciamento.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    Optional<Usuario> findByTokenAtivacao(String token);
    Optional<Usuario> findByTokenRecuperacao(String token);
    List<Usuario> findByAtivoTrue();
}
