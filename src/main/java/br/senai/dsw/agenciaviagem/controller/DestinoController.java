package br.senai.dsw.agenciaviagem.controller;

import br.senai.dsw.agenciaviagem.dto.AvaliacaoDTO;
import br.senai.dsw.agenciaviagem.dto.DestinoRequestDTO;
import br.senai.dsw.agenciaviagem.dto.DestinoResponseDTO;
import br.senai.dsw.agenciaviagem.dto.ReservaRequestDTO;
import br.senai.dsw.agenciaviagem.dto.ReservaResponseDTO;
import br.senai.dsw.agenciaviagem.service.DestinoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
 * Mantem os endpoints do desafio anterior; a logica de negocio e a persistencia
 * ficam no service (Spring Data JPA). O acesso e protegido por Spring Security
 * (ver SecurityConfig: mutacoes de destino sao restritas ao perfil ADMIN).
 */
@RestController
@RequestMapping("/api/destinos")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Destinos", description = "Operacoes sobre destinos de viagem, avaliacoes e reservas de pacotes")
public class DestinoController {

    private final DestinoService destinoService;

    public DestinoController(DestinoService destinoService) {
        this.destinoService = destinoService;
    }

    /**
     * 1) Cadastro de destino. Restrito a ADMIN.
     */
    @Operation(
            summary = "Cadastrar um novo destino de viagem (ADMIN)",
            description = "Cria um novo destino com nome, localizacao, descricao e preco. "
                    + "Retorna 201 Created com o destino salvo (incluindo o id gerado) "
                    + "e o cabecalho Location apontando para o recurso recem-criado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Destino cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos (validacao falhou)"),
            @ApiResponse(responseCode = "401", description = "Nao autenticado"),
            @ApiResponse(responseCode = "403", description = "Sem permissao (necessario perfil ADMIN)")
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
     * 2) Listagem e 3) Pesquisa de destinos, com paginacao (Pageable).
     * Disponivel para ADMIN e USER.
     */
    @Operation(
            summary = "Listar e/ou pesquisar destinos (ADMIN ou USER)",
            description = "Sem parametros, retorna todos os destinos paginados. "
                    + "Com `nome` e/ou `localizacao`, filtra por substring (case-insensitive). "
                    + "Suporta paginacao via `page`, `size` e `sort` (ex.: `?page=0&size=10&sort=nome,asc`)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pagina de destinos retornada"),
            @ApiResponse(responseCode = "401", description = "Nao autenticado")
    })
    @GetMapping
    public ResponseEntity<Page<DestinoResponseDTO>> listar(
            @Parameter(description = "Filtrar por nome (busca parcial, case-insensitive)")
            @RequestParam(required = false) String nome,
            @Parameter(description = "Filtrar por localizacao (busca parcial, case-insensitive)")
            @RequestParam(required = false) String localizacao,
            Pageable pageable) {

        return ResponseEntity.ok(destinoService.listar(nome, localizacao, pageable));
    }

    /**
     * 4) Visualizacao de informacoes detalhadas. ADMIN ou USER.
     */
    @Operation(
            summary = "Buscar destino por id (ADMIN ou USER)",
            description = "Retorna as informacoes detalhadas de um destino especifico, "
                    + "incluindo a media de avaliacoes e a quantidade de avaliacoes recebidas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Destino encontrado"),
            @ApiResponse(responseCode = "401", description = "Nao autenticado"),
            @ApiResponse(responseCode = "404", description = "Destino nao encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DestinoResponseDTO> buscarPorId(
            @Parameter(description = "Id do destino", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(destinoService.buscarPorId(id));
    }

    /**
     * Atualizacao completa de um destino (PUT). Restrito a ADMIN.
     */
    @Operation(
            summary = "Atualizar destino completo (ADMIN)",
            description = "Substitui completamente os dados de um destino existente. "
                    + "Os contadores de avaliacao sao preservados."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Destino atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "401", description = "Nao autenticado"),
            @ApiResponse(responseCode = "403", description = "Sem permissao (necessario perfil ADMIN)"),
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
     * 5) Avaliacao de destino (nota 1 a 10). ADMIN ou USER.
     */
    @Operation(
            summary = "Avaliar destino, nota de 1 a 10 (ADMIN ou USER)",
            description = "Adiciona uma nova nota ao destino e recalcula a media de avaliacoes."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Avaliacao registrada e media recalculada"),
            @ApiResponse(responseCode = "400", description = "Nota fora do intervalo permitido (1 a 10)"),
            @ApiResponse(responseCode = "401", description = "Nao autenticado"),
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
     * Reservar um pacote de viagem para um destino. ADMIN ou USER.
     */
    @Operation(
            summary = "Reservar pacote de viagem para o destino (ADMIN ou USER)",
            description = "Cria uma nova reserva vinculada ao destino informado. "
                    + "Requer nome do cliente, data da viagem (futura) e quantidade de pessoas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Reserva criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "401", description = "Nao autenticado"),
            @ApiResponse(responseCode = "404", description = "Destino nao encontrado")
    })
    @PostMapping("/{id}/reservas")
    public ResponseEntity<ReservaResponseDTO> reservarPacote(
            @Parameter(description = "Id do destino", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ReservaRequestDTO dto) {

        ReservaResponseDTO reserva = destinoService.reservarPacote(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(reserva);
    }

    /**
     * Lista as reservas associadas a um destino. ADMIN ou USER.
     */
    @Operation(
            summary = "Listar reservas de um destino (ADMIN ou USER)",
            description = "Retorna todas as reservas de pacotes vinculadas ao destino informado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de reservas retornada"),
            @ApiResponse(responseCode = "401", description = "Nao autenticado"),
            @ApiResponse(responseCode = "404", description = "Destino nao encontrado")
    })
    @GetMapping("/{id}/reservas")
    public ResponseEntity<List<ReservaResponseDTO>> listarReservas(
            @Parameter(description = "Id do destino", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(destinoService.listarReservasPorDestino(id));
    }

    /**
     * 6) Exclusao de destino. Restrito a ADMIN.
     */
    @Operation(
            summary = "Excluir destino (ADMIN)",
            description = "Remove um destino de viagem."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Destino excluido com sucesso"),
            @ApiResponse(responseCode = "401", description = "Nao autenticado"),
            @ApiResponse(responseCode = "403", description = "Sem permissao (necessario perfil ADMIN)"),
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
