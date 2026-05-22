package br.senai.dsw.agenciaviagem.repository;

import br.senai.dsw.agenciaviagem.model.Destino;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Repositorio em memoria para Destinos.
 * Simula a persistencia sem uso de banco de dados, conforme exigido no desafio.
 */
@Repository
public class DestinoRepository {

    private final ConcurrentHashMap<Long, Destino> destinos = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong(1);

    public Destino salvar(Destino destino) {
        if (destino.getId() == null) {
            destino.setId(sequencia.getAndIncrement());
        }
        destinos.put(destino.getId(), destino);
        return destino;
    }

    public List<Destino> listarTodos() {
        return new ArrayList<>(destinos.values());
    }

    public Optional<Destino> buscarPorId(Long id) {
        return Optional.ofNullable(destinos.get(id));
    }

    /**
     * Pesquisa destinos cujo nome ou localizacao contenha o termo informado
     * (busca case-insensitive). Se nenhum filtro for informado, retorna a
     * lista completa.
     */
    public List<Destino> pesquisar(String nome, String localizacao) {
        return destinos.values().stream()
                .filter(d -> nome == null || nome.isBlank()
                        || d.getNome().toLowerCase().contains(nome.toLowerCase()))
                .filter(d -> localizacao == null || localizacao.isBlank()
                        || d.getLocalizacao().toLowerCase().contains(localizacao.toLowerCase()))
                .collect(Collectors.toList());
    }

    public boolean existePorId(Long id) {
        return destinos.containsKey(id);
    }

    public void excluir(Long id) {
        destinos.remove(id);
    }
}
