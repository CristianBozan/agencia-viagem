package br.senai.dsw.agenciaviagem.repository;

import br.senai.dsw.agenciaviagem.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio Spring Data JPA para Reservas de pacotes de viagem.
 * Substitui o antigo repositorio em memoria (ConcurrentHashMap).
 */
@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /**
     * Lista as reservas vinculadas a um destino, navegando pelo relacionamento
     * Reserva -> Destino (campo "destino", propriedade "id").
     */
    List<Reserva> findByDestino_Id(Long destinoId);
}
