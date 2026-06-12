package br.senai.dsw.agenciaviagem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dados de entrada para registro de um novo usuario (perfil USER por padrao).
 */
public class RegisterRequestDTO {

    @NotBlank(message = "O username e obrigatorio")
    @Size(min = 3, max = 100, message = "O username deve ter entre 3 e 100 caracteres")
    private String username;

    @NotBlank(message = "A senha e obrigatoria")
    @Size(min = 6, message = "A senha deve ter no minimo 6 caracteres")
    private String password;

    @Email(message = "Email invalido")
    private String email;

    public RegisterRequestDTO() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
