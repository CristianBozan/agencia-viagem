package br.senai.dsw.agenciaviagem.service;

import br.senai.dsw.agenciaviagem.dto.AvaliacaoDTO;
import br.senai.dsw.agenciaviagem.dto.DestinoRequestDTO;
import br.senai.dsw.agenciaviagem.dto.DestinoResponseDTO;
import br.senai.dsw.agenciaviagem.dto.ReservaRequestDTO;
import br.senai.dsw.agenciaviagem.dto.ReservaResponseDTO;
import br.senai.dsw.agenciaviagem.exception.ResourceNotFoundException;
import br.senai.dsw.agenciaviagem.model.Destino;
import br.senai.dsw.agenciaviagem.model.Reserva;
import br.senai.dsw.agenciaviagem.repository.DestinoRepository;
import br.senai.dsw.agenciaviagem.repository.ReservaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Camada de servico responsavel pelas regras de negocio relacionadas
 * a destinos de viagem, avaliacoes e reservas. Mantem a logica fora
 * dos controladores REST e usa a API do Spring Data JPA para persistencia.
 */
@Service
public class DestinoService {

    private final DestinoRepository destinoRepository;
    private final ReservaRepository reservaRepository;

    public DestinoService(DestinoRepository destinoRepository,
                          ReservaRepository reservaRepository) {
        this.destinoRepository = destinoRepository;
        this.reservaRepository = reservaRepository;
    }

    /**
     * Cadastra um novo destino de viagem.
     */
    @Transactional
    public DestinoResponseDTO cadastrar(DestinoRequestDTO dto) {
        Destino destino = new Destino();
        destino.setNome(dto.getNome());
        destino.setLocalizacao(dto.getLocalizacao());
        destino.setDescricao(dto.getDescricao());
        destino.setPreco(dto.getPreco());

        Destino salvo = destinoRepository.save(destino);
        return new DestinoResponseDTO(salvo);
    }

    /**
     * Lista e/ou pesquisa destinos com paginacao.
     * Sem filtros (nome/localizacao em branco), retorna todos paginados.
     * Reaproveita a busca combinada passando "" para os filtros vazios
     * (o LIKE %% retorna todos os registros).
     */
    @Transactional(readOnly = true)
    public Page<DestinoResponseDTO> listar(String nome, String localizacao, Pageable pageable) {
        String filtroNome = (nome == null) ? "" : nome;
        String filtroLocalizacao = (localizacao == null) ? "" : localizacao;

        return destinoRepository
                .findByNomeContainingIgnoreCaseAndLocalizacaoContainingIgnoreCase(
                        filtroNome, filtroLocalizacao, pageable)
                .map(DestinoResponseDTO::new);
    }

    /**
     * Retorna informacoes detalhadas de um destino especifico.
     */
    @Transactional(readOnly = true)
    public DestinoResponseDTO buscarPorId(Long id) {
        Destino destino = obterOuFalhar(id);
        return new DestinoResponseDTO(destino);
    }

    /**
     * Atualiza completamente os dados de um destino (PUT).
     * Os contadores de avaliacao sao preservados.
     */
    @Transactional
    public DestinoResponseDTO atualizar(Long id, DestinoRequestDTO dto) {
        Destino destino = obterOuFalhar(id);
        destino.setNome(dto.getNome());
        destino.setLocalizacao(dto.getLocalizacao());
        destino.setDescricao(dto.getDescricao());
        destino.setPreco(dto.getPreco());
        Destino salvo = destinoRepository.save(destino);
        return new DestinoResponseDTO(salvo);
    }

    /**
     * Recebe uma nova avaliacao para um destino e recalcula a media com
     * base nas notas ja recebidas.
     */
    @Transactional
    public DestinoResponseDTO avaliar(Long id, AvaliacaoDTO avaliacao) {
        Destino destino = obterOuFalhar(id);

        if (avaliacao.getNota() < 1 || avaliacao.getNota() > 10) {
            throw new IllegalArgumentException("A nota deve estar entre 1 e 10");
        }

        destino.adicionarAvaliacao(avaliacao.getNota());
        Destino salvo = destinoRepository.save(destino);
        return new DestinoResponseDTO(salvo);
    }

    /**
     * Reserva um pacote de viagem para um destino.
     * Associa a reserva ao objeto Destino carregado do banco.
     */
    @Transactional
    public ReservaResponseDTO reservarPacote(Long destinoId, ReservaRequestDTO dto) {
        Destino destino = obterOuFalhar(destinoId);

        Reserva reserva = new Reserva();
        reserva.setDestino(destino);
        reserva.setNomeCliente(dto.getNomeCliente());
        reserva.setDataViagem(dto.getDataViagem());
        reserva.setQuantidadePessoas(dto.getQuantidadePessoas());

        Reserva salva = reservaRepository.save(reserva);
        return new ReservaResponseDTO(salva);
    }

    /**
     * Lista todas as reservas vinculadas a um destino especifico.
     */
    @Transactional(readOnly = true)
    public List<ReservaResponseDTO> listarReservasPorDestino(Long destinoId) {
        obterOuFalhar(destinoId);
        return reservaRepository.findByDestino_Id(destinoId).stream()
                .map(ReservaResponseDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Exclui um destino de viagem.
     */
    @Transactional
    public void excluir(Long id) {
        if (!destinoRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Destino com id " + id + " nao encontrado");
        }
        destinoRepository.deleteById(id);
    }

    private Destino obterOuFalhar(Long id) {
        return destinoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Destino com id " + id + " nao encontrado"));
    }
}
