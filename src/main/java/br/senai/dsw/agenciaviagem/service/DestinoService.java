package br.senai.dsw.agenciaviagem.service;

import br.senai.dsw.agenciaviagem.dto.AvaliacaoDTO;
import br.senai.dsw.agenciaviagem.dto.DestinoRequestDTO;
import br.senai.dsw.agenciaviagem.dto.DestinoResponseDTO;
import br.senai.dsw.agenciaviagem.dto.ReservaRequestDTO;
import br.senai.dsw.agenciaviagem.exception.ResourceNotFoundException;
import br.senai.dsw.agenciaviagem.model.Destino;
import br.senai.dsw.agenciaviagem.model.Reserva;
import br.senai.dsw.agenciaviagem.repository.DestinoRepository;
import br.senai.dsw.agenciaviagem.repository.ReservaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Camada de servico responsavel pelas regras de negocio relacionadas
 * a destinos de viagem, avaliacoes e reservas. Mantem a logica fora
 * dos controladores REST.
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
    public DestinoResponseDTO cadastrar(DestinoRequestDTO dto) {
        Destino destino = new Destino();
        destino.setNome(dto.getNome());
        destino.setLocalizacao(dto.getLocalizacao());
        destino.setDescricao(dto.getDescricao());
        destino.setPreco(dto.getPreco());

        Destino salvo = destinoRepository.salvar(destino);
        return new DestinoResponseDTO(salvo);
    }

    /**
     * Lista todos os destinos de viagem disponiveis.
     */
    public List<DestinoResponseDTO> listarTodos() {
        return destinoRepository.listarTodos().stream()
                .map(DestinoResponseDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Pesquisa destinos por nome e/ou localizacao.
     */
    public List<DestinoResponseDTO> pesquisar(String nome, String localizacao) {
        return destinoRepository.pesquisar(nome, localizacao).stream()
                .map(DestinoResponseDTO::new)
                .collect(Collectors.toList());
    }

    /**
     * Retorna informacoes detalhadas de um destino especifico.
     */
    public DestinoResponseDTO buscarPorId(Long id) {
        Destino destino = obterOuFalhar(id);
        return new DestinoResponseDTO(destino);
    }

    /**
     * Atualiza completamente os dados de um destino (PUT).
     */
    public DestinoResponseDTO atualizar(Long id, DestinoRequestDTO dto) {
        Destino destino = obterOuFalhar(id);
        destino.setNome(dto.getNome());
        destino.setLocalizacao(dto.getLocalizacao());
        destino.setDescricao(dto.getDescricao());
        destino.setPreco(dto.getPreco());
        Destino salvo = destinoRepository.salvar(destino);
        return new DestinoResponseDTO(salvo);
    }

    /**
     * Recebe uma nova avaliacao para um destino e recalcula a media com
     * base nas notas ja recebidas.
     */
    public DestinoResponseDTO avaliar(Long id, AvaliacaoDTO avaliacao) {
        Destino destino = obterOuFalhar(id);

        if (avaliacao.getNota() < 1 || avaliacao.getNota() > 10) {
            throw new IllegalArgumentException("A nota deve estar entre 1 e 10");
        }

        destino.adicionarAvaliacao(avaliacao.getNota());
        Destino salvo = destinoRepository.salvar(destino);
        return new DestinoResponseDTO(salvo);
    }

    /**
     * Reserva um pacote de viagem para um destino.
     */
    public Reserva reservarPacote(Long destinoId, ReservaRequestDTO dto) {
        Destino destino = obterOuFalhar(destinoId);

        Reserva reserva = new Reserva();
        reserva.setDestinoId(destino.getId());
        reserva.setNomeCliente(dto.getNomeCliente());
        reserva.setDataViagem(dto.getDataViagem());
        reserva.setQuantidadePessoas(dto.getQuantidadePessoas());

        return reservaRepository.salvar(reserva);
    }

    /**
     * Lista todas as reservas vinculadas a um destino especifico.
     */
    public List<Reserva> listarReservasPorDestino(Long destinoId) {
        obterOuFalhar(destinoId);
        return reservaRepository.listarPorDestino(destinoId);
    }

    /**
     * Exclui um destino de viagem.
     */
    public void excluir(Long id) {
        if (!destinoRepository.existePorId(id)) {
            throw new ResourceNotFoundException(
                    "Destino com id " + id + " nao encontrado");
        }
        destinoRepository.excluir(id);
    }

    private Destino obterOuFalhar(Long id) {
        return destinoRepository.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Destino com id " + id + " nao encontrado"));
    }
}
