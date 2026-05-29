package br.senai.dsw.agenciaviagem.controller;

import br.senai.dsw.agenciaviagem.dto.AvaliacaoDTO;
import br.senai.dsw.agenciaviagem.dto.DestinoRequestDTO;
import br.senai.dsw.agenciaviagem.dto.DestinoResponseDTO;
import br.senai.dsw.agenciaviagem.dto.ReservaRequestDTO;
import br.senai.dsw.agenciaviagem.model.Reserva;
import br.senai.dsw.agenciaviagem.service.DestinoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Destinos", description = "Operacoes sobre destinos de viagem, avaliacoes e reservas de pacotes")
public class DestinoController {

    private final DestinoService destinoService;

    public DestinoController(DestinoService destinoService) {
        this.destinoService = destinoService;
    }

    /**
     * 1) Endpoint de Cadastro de Destinos de Viagem.
     */
    @Operation(
            summary = "Cadastrar um novo destino de viagem",
            description = "Cria um novo destino com nome, localizacao, descricao e preco. "
                    + "Retorna 201 Created com o destino salvo (incluindo o id gerado) "
                    + "e o cabecalho Location apontando para o recurso recem-criado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Destino cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos (validacao falhou)")
    })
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
     */
    @Operation(
            summary = "Listar e/ou pesquisar destinos",
            description = "Sem parametros, retorna todos os destinos cadastrados. "
                    + "Com `nome` e/ou `localizacao`, filtra os destinos por substring (case-insensitive). "
                    + "Exemplos: `/api/destinos`, `/api/destinos?nome=praia`, `/api/destinos?localizacao=brasil`."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de destinos retornada")
    })
    @GetMapping
    public ResponseEntity<List<DestinoResponseDTO>> listar(
            @Parameter(description = "Filtrar por nome (busca parcial, case-insensitive)")
            @RequestParam(required = false) String nome,
            @Parameter(description = "Filtrar por localizacao (busca parcial, case-insensitive)")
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
    @Operation(
            summary = "Buscar destino por id",
            description = "Retorna as informacoes detalhadas de um destino especifico, "
                    + "incluindo a media de avaliacoes e a quantidade de avaliacoes recebidas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Destino encontrado"),
            @ApiResponse(responseCode = "404", description = "Destino nao encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DestinoResponseDTO> buscarPorId(
            @Parameter(description = "Id do destino", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(destinoService.buscarPorId(id));
    }

    /**
     * Endpoint adicional para atualizacao completa de um destino (PUT).
     */
    @Operation(
            summary = "Atualizar destino (completo)",
            description = "Substitui completamente os dados de um destino existente. "
                    + "Os contadores de avaliacao sao preservados."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Destino atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "404", description = "Destino nao encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<DestinoResponseDTO> atualizar(
            @Parameter(description = "Id do destino", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody DestinoRequestDTO dto) {

        return ResponseEntity.ok(destinoService.atualizar(id, dto));
    }

    /**
     * 5) Endpoint de Avaliacao de Destino de Viagens.
     * Recebe uma nota de 1 a 10 e recalcula a media do destino.
     */
    @Operation(
            summary = "Avaliar destino (nota de 1 a 10)",
            description = "Adiciona uma nova nota ao destino e recalcula a media de avaliacoes. "
                    + "A media e ponderada pela quantidade total de notas ja recebidas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avaliacao registrada e media recalculada"),
            @ApiResponse(responseCode = "400", description = "Nota fora do intervalo permitido (1 a 10)"),
            @ApiResponse(responseCode = "404", description = "Destino nao encontrado")
    })
    @PatchMapping("/{id}/avaliacao")
    public ResponseEntity<DestinoResponseDTO> avaliar(
            @Parameter(description = "Id do destino", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody AvaliacaoDTO avaliacao) {

        return ResponseEntity.ok(destinoService.avaliar(id, avaliacao));
    }

    /**
     * Endpoint para reservar um pacote de viagem para um destino.
     */
    @Operation(
            summary = "Reservar pacote de viagem para o destino",
            description = "Cria uma nova reserva vinculada ao destino informado. "
                    + "Requer nome do cliente, data da viagem (futura) e quantidade de pessoas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Reserva criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "404", description = "Destino nao encontrado")
    })
    @PostMapping("/{id}/reservas")
    public ResponseEntity<Reserva> reservarPacote(
            @Parameter(description = "Id do destino", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ReservaRequestDTO dto) {

        Reserva reserva = destinoService.reservarPacote(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(reserva);
    }

    /**
     * Lista as reservas associadas a um destino.
     */
    @Operation(
            summary = "Listar reservas de um destino",
            description = "Retorna todas as reservas de pacotes vinculadas ao destino informado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de reservas retornada"),
            @ApiResponse(responseCode = "404", description = "Destino nao encontrado")
    })
    @GetMapping("/{id}/reservas")
    public ResponseEntity<List<Reserva>> listarReservas(
            @Parameter(description = "Id do destino", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(destinoService.listarReservasPorDestino(id));
    }

    /**
     * 6) Endpoint de Exclusao de Destinos de Viagem.
     */
    @Operation(
            summary = "Excluir destino",
            description = "Remove um destino de viagem. Operacao idempotente: o destino e excluido se existir."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Destino excluido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Destino nao encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Id do destino", example = "1")
            @PathVariable Long id) {
        destinoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
