package br.senai.dsw.agenciaviagem.repository;

import br.senai.dsw.agenciaviagem.model.Reserva;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Repositorio em memoria para Reservas de pacotes de viagem.
 */
@Repository
public class ReservaRepository {

    private final ConcurrentHashMap<Long, Reserva> reservas = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong(1);

    public Reserva salvar(Reserva reserva) {
        if (reserva.getId() == null) {
            reserva.setId(sequencia.getAndIncrement());
        }
        reservas.put(reserva.getId(), reserva);
        return reserva;
    }

    public List<Reserva> listarTodas() {
        return new ArrayList<>(reservas.values());
    }

    public List<Reserva> listarPorDestino(Long destinoId) {
        return reservas.values().stream()
                .filter(r -> r.getDestinoId().equals(destinoId))
                .collect(Collectors.toList());
    }
}
