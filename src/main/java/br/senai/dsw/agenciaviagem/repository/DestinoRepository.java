package br.senai.dsw.agenciaviagem.repository;

import br.senai.dsw.agenciaviagem.model.Destino;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio Spring Data JPA para Destinos.
 * Substitui o antigo repositorio em memoria (ConcurrentHashMap).
 * Os metodos de consulta sao derivados automaticamente pelo Spring Data.
 */
@Repository
public interface DestinoRepository extends JpaRepository<Destino, Long> {

    /**
     * Busca destinos cujo nome contenha o termo (case-insensitive).
     */
    List<Destino> findByNomeContainingIgnoreCase(String nome);

    /**
     * Busca destinos cuja localizacao contenha o termo (case-insensitive).
     */
    List<Destino> findByLocalizacaoContainingIgnoreCase(String localizacao);

    /**
     * Busca combinada por nome E localizacao (case-insensitive), com paginacao.
     * Passando "" (string vazia) em qualquer filtro, o LIKE %% retorna todos,
     * o que permite reutilizar este metodo tanto para listar quanto para pesquisar.
     */
    Page<Destino> findByNomeContainingIgnoreCaseAndLocalizacaoContainingIgnoreCase(
            String nome, String localizacao, Pageable pageable);
}
