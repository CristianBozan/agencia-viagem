package br.senai.dsw.agenciaviagem.controller;

import br.senai.dsw.agenciaviagem.dto.LoginRequestDTO;
import br.senai.dsw.agenciaviagem.dto.LoginResponseDTO;
import br.senai.dsw.agenciaviagem.dto.RegisterRequestDTO;
import br.senai.dsw.agenciaviagem.model.Perfil;
import br.senai.dsw.agenciaviagem.model.Usuario;
import br.senai.dsw.agenciaviagem.repository.PerfilRepository;
import br.senai.dsw.agenciaviagem.repository.UsuarioRepository;
import br.senai.dsw.agenciaviagem.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller de autenticacao. Rotas publicas em /api/auth/**.
 * - POST /api/auth/login    -> autentica e devolve um token JWT.
 * - POST /api/auth/register -> cadastra um novo usuario com perfil ROLE_USER.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacao", description = "Login e registro de usuarios (rotas publicas)")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UsuarioRepository usuarioRepository,
                          PerfilRepository perfilRepository,
                          PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(
            summary = "Autenticar usuario e obter token JWT",
            description = "Recebe username e senha. Em caso de sucesso, retorna o token JWT "
                    + "que deve ser enviado no cabecalho Authorization: Bearer <token>."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Credenciais invalidas")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);

        List<String> perfis = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return ResponseEntity.ok(new LoginResponseDTO(token, userDetails.getUsername(), perfis));
    }

    @Operation(
            summary = "Registrar novo usuario (perfil USER)",
            description = "Cria um novo usuario com a senha criptografada (BCrypt) e perfil ROLE_USER."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario criado"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "409", description = "Username ja existe")
    })
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequestDTO dto) {
        if (usuarioRepository.existsByUsername(dto.getUsername())) {
            Map<String, Object> conflito = new LinkedHashMap<>();
            conflito.put("status", HttpStatus.CONFLICT.value());
            conflito.put("mensagem", "Username ja cadastrado: " + dto.getUsername());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(conflito);
        }

        Perfil perfilUser = perfilRepository.findByNome("ROLE_USER")
                .orElseGet(() -> perfilRepository.save(new Perfil("ROLE_USER")));

        Usuario usuario = new Usuario(
                dto.getUsername(),
                passwordEncoder.encode(dto.getPassword()),
                dto.getEmail(),
                true);
        usuario.adicionarPerfil(perfilUser);
        usuarioRepository.save(usuario);

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("status", HttpStatus.CREATED.value());
        corpo.put("mensagem", "Usuario registrado com sucesso");
        corpo.put("username", usuario.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(corpo);
    }
}
