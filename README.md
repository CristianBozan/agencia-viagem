<div align="center">

# Centro Universitario SENAI Santa Catarina
### Analise e Desenvolvimento de Sistemas

**Unidade Curricular:** Desenvolvimento de Sistemas Web
**Docente:** Julio Cezar Rutke

---

## Desafio 2 — API RESTful para Agencia de Viagem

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

API RESTful desenvolvida em **Java 17 + Spring Boot 3** para o Desafio 2 da disciplina **Desenvolvimento de Sistemas Web** (SENAI).

A API permite o gerenciamento de destinos de viagem, incluindo cadastro, listagem, pesquisa, visualizacao detalhada, avaliacao (com calculo de media), reserva de pacotes e exclusao.

## Tecnologias utilizadas

- Java 17
- Spring Boot 3.3.4 (Spring Web + Validation)
- Maven (com Maven Wrapper)
- Springdoc OpenAPI 2.5.0 (Swagger UI)
- Armazenamento em memoria (sem banco de dados, conforme exigido no desafio)

## Como executar

Pre-requisito: **JDK 17+** (nao precisa ter Maven instalado - o projeto usa Maven Wrapper).

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

> Se ja tiver o Maven instalado globalmente, pode usar `mvn spring-boot:run` no lugar.

Na primeira execucao o wrapper baixa o Apache Maven 3.9.9 automaticamente em `~/.m2/wrapper/dists/`. A API sobe em `http://localhost:8080`.

## Documentacao interativa (Swagger UI)

Com a aplicacao rodando, acesse no navegador:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

O Swagger UI permite testar todos os endpoints diretamente no navegador, sem necessidade de ferramentas externas como Postman ou Insomnia.

## Estrutura do projeto

```
src/main/java/br/senai/dsw/agenciaviagem/
 ├── AgenciaViagemApplication.java   # Classe principal Spring Boot
 ├── config/                         # Configuracoes (OpenAPI/Swagger)
 │    └── OpenApiConfig.java
 ├── controller/                     # Camada REST (endpoints)
 │    └── DestinoController.java
 ├── service/                        # Camada de servico (regras de negocio)
 │    └── DestinoService.java
 ├── repository/                     # Persistencia em memoria
 │    ├── DestinoRepository.java
 │    └── ReservaRepository.java
 ├── model/                          # Entidades
 │    ├── Destino.java
 │    └── Reserva.java
 ├── dto/                            # Objetos de transferencia de dados
 │    ├── DestinoRequestDTO.java
 │    ├── DestinoResponseDTO.java
 │    ├── AvaliacaoDTO.java
 │    └── ReservaRequestDTO.java
 └── exception/                      # Tratamento de erros
      ├── ResourceNotFoundException.java
      └── GlobalExceptionHandler.java
```

## Endpoints da API

Base URL: `http://localhost:8080/api/destinos`

| # | Metodo | Endpoint                            | Descricao                                          |
|---|--------|-------------------------------------|----------------------------------------------------|
| 1 | POST   | `/api/destinos`                     | Cadastra um novo destino                           |
| 2 | GET    | `/api/destinos`                     | Lista todos os destinos                            |
| 3 | GET    | `/api/destinos?nome=&localizacao=`  | Pesquisa por nome e/ou localizacao                 |
| 4 | GET    | `/api/destinos/{id}`                | Visualiza informacoes detalhadas de um destino     |
| 5 | PATCH  | `/api/destinos/{id}/avaliacao`      | Recebe nota de 1 a 10 e recalcula a media          |
| 6 | DELETE | `/api/destinos/{id}`                | Exclui um destino                                  |
|   | PUT    | `/api/destinos/{id}`                | Atualiza dados completos de um destino             |
|   | POST   | `/api/destinos/{id}/reservas`       | Cria uma reserva de pacote para o destino          |
|   | GET    | `/api/destinos/{id}/reservas`       | Lista as reservas associadas ao destino            |

## Exemplos de uso

### 1) Cadastrar destino

```http
POST /api/destinos
Content-Type: application/json

{
  "nome": "Rio de Janeiro",
  "localizacao": "Brasil",
  "descricao": "Cidade maravilhosa, com praias e Cristo Redentor",
  "preco": 2500.00
}
	
Response

{
  "id": 1,
  "nome": "Rio de Janeiro",
  "localizacao": "Brasil",
  "descricao": "Cidade maravilhosa, com praias e Cristo Redentor",
  "preco": 2500,
  "mediaAvaliacoes": 0,
  "quantidadeAvaliacoes": 0
}
```

### 2) Listar todos

```http
GET /api/destinos

Response

[
  {
    "id": 1,
    "nome": "Rio de Janeiro",
    "localizacao": "Brasil",
    "descricao": "Cidade maravilhosa, com praias e Cristo Redentor",
    "preco": 2500,
    "mediaAvaliacoes": 0,
    "quantidadeAvaliacoes": 0
  }
]
```

### 3) Pesquisar

```http
GET /api/destinos?nome=rio
GET /api/destinos?localizacao=brasil
GET /api/destinos?nome=rio&localizacao=brasil

Response

[
  {
    "id": 1,
    "nome": "Rio de Janeiro",
    "localizacao": "Brasil",
    "descricao": "Cidade maravilhosa, com praias e Cristo Redentor",
    "preco": 2500,
    "mediaAvaliacoes": 0,
    "quantidadeAvaliacoes": 0
  }
]
```

### 4) Visualizar detalhes

```http
GET /api/destinos/1

Response

{
  "id": 1,
  "nome": "Rio de Janeiro",
  "localizacao": "Brasil",
  "descricao": "Cidade maravilhosa, com praias e Cristo Redentor",
  "preco": 2500,
  "mediaAvaliacoes": 0,
  "quantidadeAvaliacoes": 0
}
```

### 5) Avaliar destino (1 a 10)

```http
PATCH /api/destinos/1/avaliacao
Content-Type: application/json

{
  "nota": 9
}

Response

{
  "id": 1,
  "nome": "Rio de Janeiro",
  "localizacao": "Brasil",
  "descricao": "Cidade maravilhosa, com praias e Cristo Redentor",
  "preco": 2500,
  "mediaAvaliacoes": 9,
  "quantidadeAvaliacoes": 2
}
```

Resposta inclui o campo `mediaAvaliacoes` recalculado.

### 6) Excluir destino

```http
DELETE /api/destinos/1
```

### Bonus - Reservar pacote

```http
POST /api/destinos/1/reservas
Content-Type: application/json

{
  "nomeCliente": "Cristian Bozan",
  "dataViagem": "2026-12-20",
  "quantidadePessoas": 2
}
```

## Codigos HTTP retornados

| Codigo | Quando                                         |
|--------|------------------------------------------------|
| 200    | OK (GET, PUT, PATCH bem sucedidos)             |
| 201    | Created (POST bem sucedido)                    |
| 204    | No Content (DELETE bem sucedido)               |
| 400    | Bad Request (erro de validacao nos dados)      |
| 404    | Not Found (destino nao encontrado)             |
| 500    | Internal Server Error (erro generico)          |

## Observacoes

- **Sem banco de dados:** o desafio nao exige integracao com banco; os dados sao mantidos em memoria via `ConcurrentHashMap` (perdem-se ao reiniciar a aplicacao).
- **Camada de servico:** toda a logica de negocio reside em `DestinoService`, mantendo os controllers finos.
- **Validacao:** as requisicoes sao validadas com Bean Validation (`jakarta.validation`).
- **Tratamento de erros:** o `GlobalExceptionHandler` padroniza as respostas de erro.

## Autores

Grupo 10 — Quarto Semestre — Analise e Desenvolvimento de Sistemas (SENAI SC):

- Camila Sixel Cordeiro
- Carlos Guilherme da Silva Buske
- Cristian Diego Bozan
- Michel Angelo da Silva Tuma
