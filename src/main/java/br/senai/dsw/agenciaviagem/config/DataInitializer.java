package br.senai.dsw.agenciaviagem.config;

import br.senai.dsw.agenciaviagem.model.Perfil;
import br.senai.dsw.agenciaviagem.model.Usuario;
import br.senai.dsw.agenciaviagem.repository.PerfilRepository;
import br.senai.dsw.agenciaviagem.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Cria os dados iniciais de seguranca no banco (perfis e usuarios de teste)
 * na primeira execucao. As senhas sao sempre gravadas criptografadas (BCrypt).
 *
 * Usuarios de teste criados:
 *   admin   / admin123    -> ROLE_ADMIN
 *   cliente / cliente123  -> ROLE_USER
 */
@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initData(PerfilRepository perfilRepository,
                                      UsuarioRepository usuarioRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            Perfil roleAdmin = perfilRepository.findByNome("ROLE_ADMIN")
                    .orElseGet(() -> perfilRepository.save(new Perfil("ROLE_ADMIN")));
            Perfil roleUser = perfilRepository.findByNome("ROLE_USER")
                    .orElseGet(() -> perfilRepository.save(new Perfil("ROLE_USER")));

            if (!usuarioRepository.existsByUsername("admin")) {
                Usuario admin = new Usuario(
                        "admin",
                        passwordEncoder.encode("admin123"),
                        "admin@agenciaviagem.com",
                        true);
                admin.adicionarPerfil(roleAdmin);
                usuarioRepository.save(admin);
                log.info("Usuario de teste criado: admin / admin123 (ROLE_ADMIN)");
            }

            if (!usuarioRepository.existsByUsername("cliente")) {
                Usuario cliente = new Usuario(
                        "cliente",
                        passwordEncoder.encode("cliente123"),
                        "cliente@agenciaviagem.com",
                        true);
                cliente.adicionarPerfil(roleUser);
                usuarioRepository.save(cliente);
                log.info("Usuario de teste criado: cliente / cliente123 (ROLE_USER)");
            }
        };
    }
}
