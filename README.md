<div align="center">

# Centro Universitario SENAI Santa Catarina
### Analise e Desenvolvimento de Sistemas

**Unidade Curricular:** Desenvolvimento de Sistemas Web
**Docente:** Julio Cezar Rutke

---

## Desafio 3 — Integracao com Banco de Dados e Seguranca

**Grupo 10 — Discentes:**

| Nome |
|------|
| Camila Sixel Cordeiro |
| Carlos Guilherme da Silva Buske |
| Cristian Diego Bozan |
| Michel Angelo da Silva Tuma |

Florianopolis - SC
2026

</div>

---

## Sobre o projeto

Evolucao da API RESTful da Agencia de Viagem (Desafio 2). Nesta etapa a API deixou de
armazenar dados em memoria e passou a:

- **Persistir tudo em PostgreSQL** via **Spring Data JPA**;
- **Autenticar** usuarios cadastrados no banco com **Spring Security + JWT**;
- **Autorizar** o acesso a cada endpoint por **perfil de acesso** (ROLE_ADMIN / ROLE_USER).

A arquitetura em camadas foi preservada: controller fino, regras no service,
persistencia nos repositories, DTOs na entrada/saida e erros tratados pelo
`GlobalExceptionHandler`.

## Tecnologias utilizadas

- Java 17
- Spring Boot 3.3.4 (Web, Validation, **Data JPA**, **Security**)
- **PostgreSQL** + driver JDBC
- **JWT** (biblioteca JJWT 0.12.6)
- Maven (com Maven Wrapper)
- Springdoc OpenAPI 2.5.0 (Swagger UI)

---

## 1. Pre-requisitos

- **JDK 17+**
- **PostgreSQL 14+** instalado e rodando localmente
- Nao precisa ter Maven instalado (o projeto usa Maven Wrapper)

## 2. Preparar o banco PostgreSQL

Crie um banco de dados chamado `agencia_viagem`. Pelo terminal:

```bash
psql -U postgres -c "CREATE DATABASE agencia_viagem;"
```

Ou via pgAdmin: clique com o botao direito em *Databases* -> *Create* -> *Database* ->
nome `agencia_viagem`.

Dados de conexao padrao usados pelo projeto:

| Parametro | Valor padrao |
|-----------|--------------|
| Host      | `localhost`  |
| Porta     | `5432`       |
| Banco     | `agencia_viagem` |
| Usuario   | `postgres`   |
| Senha     | (definida por voce em `application-local.properties`) |

> As tabelas (`destino`, `reserva`, `usuario`, `perfil`, `usuario_perfil`) sao criadas
> automaticamente pelo Hibernate na primeira execucao (`spring.jpa.hibernate.ddl-auto=update`).

## 3. Configurar as credenciais (sem expor senhas)

As configuracoes nao sensiveis ficam em `src/main/resources/application.properties`
(versionado). **A senha do banco e a chave JWT NAO sao versionadas** — ficam em
`application-local.properties`, que esta no `.gitignore`.

Copie o modelo e preencha com seus dados:

```bash
# dentro de src/main/resources/
cp application-local.properties.example application-local.properties
```

Conteudo do `application-local.properties`:

```properties
spring.datasource.password=SUA_SENHA_DO_POSTGRES
jwt.secret=UMA_CHAVE_SECRETA_COM_PELO_MENOS_32_CARACTERES
```

Se o seu usuario do PostgreSQL nao for `postgres`, ajuste tambem
`spring.datasource.username` em `application.properties`.

> Alternativa: em vez do arquivo local, voce pode exportar variaveis de ambiente
> e referencia-las nas propriedades.

## 4. Executar a aplicacao

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. Na primeira execucao, o `DataInitializer`
cria os perfis e os usuarios de teste no banco.

---

## 5. Usuarios de teste

Criados automaticamente no banco (senha sempre criptografada com BCrypt):

| Username | Senha       | Perfil      |
|----------|-------------|-------------|
| `admin`   | `admin123`   | ROLE_ADMIN |
| `cliente` | `cliente123` | ROLE_USER  |

## 6. Autenticacao (JWT)

1. Faca login para obter o token:

```http
POST /api/auth/login
Content-Type: application/json

{ "username": "admin", "password": "admin123" }
```

Resposta (token abreviado):

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "username": "admin",
  "perfis": ["ROLE_ADMIN"]
}
```

2. Envie o token em **todas** as chamadas protegidas:

```http
Authorization: Bearer <token>
```

No Swagger UI, clique em **Authorize** e cole o token.

---

## 7. Matriz de permissoes por endpoint

| Metodo | Endpoint                          | Perfil exigido |
|--------|-----------------------------------|----------------|
| POST   | `/api/auth/login`                 | publico        |
| POST   | `/api/auth/register`              | publico        |
| POST   | `/api/destinos`                   | **ADMIN**      |
| PUT    | `/api/destinos/{id}`              | **ADMIN**      |
| DELETE | `/api/destinos/{id}`              | **ADMIN**      |
| GET    | `/api/destinos`                   | ADMIN ou USER  |
| GET    | `/api/destinos?nome=&localizacao=`| ADMIN ou USER  |
| GET    | `/api/destinos/{id}`              | ADMIN ou USER  |
| PATCH  | `/api/destinos/{id}/avaliacao`    | ADMIN ou USER  |
| POST   | `/api/destinos/{id}/reservas`     | ADMIN ou USER  |
| GET    | `/api/destinos/{id}/reservas`     | ADMIN ou USER  |
| —      | Swagger UI / `v3/api-docs`        | publico        |

Respostas de seguranca padronizadas em JSON:
- **401 Unauthorized** — sem token ou token invalido/expirado;
- **403 Forbidden** — autenticado, mas sem o perfil necessario.

---

## 8. Estrutura do projeto

```
src/main/java/br/senai/dsw/agenciaviagem/
 ├── AgenciaViagemApplication.java
 ├── config/
 │    ├── OpenApiConfig.java          # Swagger + esquema JWT
 │    ├── SecurityConfig.java         # filtro de seguranca + matriz de permissoes
 │    └── DataInitializer.java        # perfis e usuarios iniciais
 ├── controller/
 │    ├── AuthController.java         # /api/auth/login e /register
 │    └── DestinoController.java      # /api/destinos
 ├── service/
 │    └── DestinoService.java
 ├── repository/                      # interfaces Spring Data JPA
 │    ├── DestinoRepository.java
 │    ├── ReservaRepository.java
 │    ├── UsuarioRepository.java
 │    └── PerfilRepository.java
 ├── model/                          # entidades JPA
 │    ├── Destino.java
 │    ├── Reserva.java               # @ManyToOne -> Destino
 │    ├── Usuario.java               # @ManyToMany -> Perfil
 │    └── Perfil.java
 ├── dto/
 │    ├── DestinoRequestDTO.java
 │    ├── DestinoResponseDTO.java
 │    ├── ReservaRequestDTO.java
 │    ├── ReservaResponseDTO.java
 │    ├── AvaliacaoDTO.java
 │    ├── LoginRequestDTO.java
 │    ├── LoginResponseDTO.java
 │    └── RegisterRequestDTO.java
 ├── security/
 │    ├── JwtService.java                  # gera/valida tokens
 │    ├── JwtAuthenticationFilter.java     # le o header Authorization
 │    ├── CustomUserDetailsService.java    # carrega usuario do banco
 │    ├── JwtAuthenticationEntryPoint.java # 401 em JSON
 │    └── CustomAccessDeniedHandler.java   # 403 em JSON
 └── exception/
      ├── ResourceNotFoundException.java
      └── GlobalExceptionHandler.java
```

## 9. Modelo de dados

- **destino** — id, nome, localizacao, descricao, preco, soma_avaliacoes, quantidade_avaliacoes
- **reserva** — id, destino_id (FK -> destino), nome_cliente, data_viagem, quantidade_pessoas
- **usuario** — id, username (unico), password (hash BCrypt), email, ativo
- **perfil** — id, nome (ROLE_ADMIN / ROLE_USER)
- **usuario_perfil** — tabela de juncao (usuario_id, perfil_id)

## 10. Documentacao interativa (Swagger UI)

Com a aplicacao rodando:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

## 11. Testes manuais

Use o arquivo [`requests.http`](./requests.http) (IntelliJ HTTP Client / VSCode REST Client).
Ele ja faz o login, captura o token e o reutiliza em todas as chamadas, alem de incluir
casos de teste de seguranca (401 sem token e 403 para USER em rota de ADMIN).

## 12. Codigos HTTP retornados

| Codigo | Quando                                         |
|--------|------------------------------------------------|
| 200    | OK (GET, PUT, PATCH, login bem-sucedidos)      |
| 201    | Created (POST de destino, reserva ou registro) |
| 204    | No Content (DELETE bem-sucedido)               |
| 400    | Bad Request (erro de validacao)                |
| 401    | Unauthorized (sem token / token invalido)      |
| 403    | Forbidden (perfil sem permissao)               |
| 404    | Not Found (destino nao encontrado)             |
| 409    | Conflict (username ja cadastrado no registro)  |
| 500    | Internal Server Error (erro generico)          |

## Autores

Grupo 10 — Quarto Semestre — Analise e Desenvolvimento de Sistemas (SENAI SC):

- Camila Sixel Cordeiro
- Carlos Guilherme da Silva Buske
- Cristian Diego Bozan
- Michel Angelo da Silva Tuma
