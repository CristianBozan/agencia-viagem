package br.senai.dsw.agenciaviagem.repository;

import br.senai.dsw.agenciaviagem.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio Spring Data JPA para Usuarios.
 * Usado pelo Spring Security para carregar o usuario durante a autenticacao.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);
}
