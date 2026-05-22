package br.senai.dsw.agenciaviagem.controller;

import br.senai.dsw.agenciaviagem.dto.AvaliacaoDTO;
import br.senai.dsw.agenciaviagem.dto.DestinoRequestDTO;
import br.senai.dsw.agenciaviagem.dto.DestinoResponseDTO;
import br.senai.dsw.agenciaviagem.dto.ReservaRequestDTO;
import br.senai.dsw.agenciaviagem.model.Reserva;
import br.senai.dsw.agenciaviagem.service.DestinoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST para o recurso Destino de Viagem.
 * Disponibiliza os endpoints exigidos no Desafio 2.
 */
@RestController
@RequestMapping("/api/destinos")
public class DestinoController {

    private final DestinoService destinoService;

    public DestinoController(DestinoService destinoService) {
        this.destinoService = destinoService;
    }

    /**
     * 1) Endpoint de Cadastro de Destinos de Viagem.
     */
    @PostMapping
    public ResponseEntity<DestinoResponseDTO> cadastrar(
            @Valid @RequestBody DestinoRequestDTO dto) {

        DestinoResponseDTO destino = destinoService.cadastrar(dto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(destino.getId())
                .toUri();

        return ResponseEntity.created(location).body(destino);
    }

    /**
     * 2) Endpoint de Listagem de Destinos de Viagem.
     * 3) Endpoint de Pesquisa de Destinos (por nome e/ou localizacao via query params).
     *
     * Exemplos:
     *   GET /api/destinos
     *   GET /api/destinos?nome=praia
     *   GET /api/destinos?localizacao=brasil
     *   GET /api/destinos?nome=rio&localizacao=brasil
     */
    @GetMapping
    public ResponseEntity<List<DestinoResponseDTO>> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String localizacao) {

        boolean semFiltros = (nome == null || nome.isBlank())
                && (localizacao == null || localizacao.isBlank());

        List<DestinoResponseDTO> destinos = semFiltros
                ? destinoService.listarTodos()
                : destinoService.pesquisar(nome, localizacao);

        return ResponseEntity.ok(destinos);
    }

    /**
     * 4) Endpoint de Visualizacao de Informacoes Detalhadas.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DestinoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(destinoService.buscarPorId(id));
    }

    /**
     * Endpoint adicional para atualizacao completa de um destino (PUT).
     */
    @PutMapping("/{id}")
    public ResponseEntity<DestinoResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody DestinoRequestDTO dto) {

        return ResponseEntity.ok(destinoService.atualizar(id, dto));
    }

    /**
     * 5) Endpoint de Avaliacao de Destino de Viagens.
     * Recebe uma nota de 1 a 10 e recalcula a media do destino.
     */
    @PatchMapping("/{id}/avaliacao")
    public ResponseEntity<DestinoResponseDTO> avaliar(
            @PathVariable Long id,
            @Valid @RequestBody AvaliacaoDTO avaliacao) {

        return ResponseEntity.ok(destinoService.avaliar(id, avaliacao));
    }

    /**
     * Endpoint para reservar um pacote de viagem para um destino.
     */
    @PostMapping("/{id}/reservas")
    public ResponseEntity<Reserva> reservarPacote(
            @PathVariable Long id,
            @Valid @RequestBody ReservaRequestDTO dto) {

        Reserva reserva = destinoService.reservarPacote(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(reserva);
    }

    /**
     * Lista as reservas associadas a um destino.
     */
    @GetMapping("/{id}/reservas")
    public ResponseEntity<List<Reserva>> listarReservas(@PathVariable Long id) {
        return ResponseEntity.ok(destinoService.listarReservasPorDestino(id));
    }

    /**
     * 6) Endpoint de Exclusao de Destinos de Viagem.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        destinoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
