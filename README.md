# Saga Detective: API (back-end)

Plataforma interativa de investigação de crimes. O jogador escolhe um caso, interroga suspeitos (cada pergunta gasta horas do relógio), reúne pistas e, no fim, acusa o **culpado**, a **arma** e a **motivação**. A pontuação premia quem acerta e quem sobra com mais horas.

Documento de análise do projeto (requisitos, casos de uso, modelo de dados, arquitetura e API): [docs/analise-saga-detective.pdf](docs/analise-saga-detective.pdf).

Projeto final da disciplina TDS (UTFPR Santa Helena). Equipe Pedro Luca, turma CC7.

O front-end Angular fica em outro repositório: `saga-detective-web` (veja o README dele).

## Tecnologias

- Java 21 e Spring Boot 4.1.2 (Spring Framework 7)
- Spring Web MVC, Spring Data JPA (Hibernate) e Bean Validation
- Spring Security 7 com OAuth2 Resource Server (JWT HS256)
- MySQL 8 e Flyway (migrações V1 a V5)
- Maven (wrapper incluído)

## Como executar

### 1. Pré-requisitos

- JDK 21
- MySQL 8 rodando em `localhost:3306`

### 2. Criar o banco

No MySQL (Workbench ou terminal):

```sql
CREATE DATABASE saga_detective;
```

Só o banco vazio: as tabelas, as permissões, os usuários e os casos de demonstração são criados pelo **Flyway** na primeira execução.

### 3. Configurar a aplicação

Copie o arquivo de exemplo e edite os valores:

```
src/main/resources/application.properties.example  ->  src/main/resources/application.properties
```

Troque principalmente:

- `spring.datasource.password`: a senha do seu MySQL
- `app.jwt.secret`: um segredo com 32 caracteres ou mais
- `app.oauth.clients[0].secret`: o segredo do cliente `angular` (sem o caractere `@`)
- `app.oauth.clients[1].secret`: o segredo do cliente `mobile` (sem o caractere `@`)

O `application.properties` está no `.gitignore` e **não vai para o GitHub**. Só o `.example` é versionado.

### 4. Rodar

```
./mvnw spring-boot:run
```

(no Windows: `mvnw.cmd spring-boot:run`). Também funciona pelo STS: botão direito no projeto, *Run As*, *Spring Boot App*.

A API sobe em `http://localhost:8080`.

## Usuários iniciais

Criados pelas migrações (contas de demonstração, apenas para este projeto):

- **Administrador:** `admin@saga.test`, senha `SagaAdmin123`
- **Jogador:** `jogador@saga.test`, senha `senha123`

Qualquer pessoa também pode se cadastrar como jogador em `POST /usuarios`.

Casos de demonstração: *O Crime na Mansão Whitmore*, *O Roubo do Diamante Estrela* e *O Último Jantar no Expresso Meridiano*.

## Autenticação

- **OAuth2 com JWT (HS256)**, no profile `oauth-security` (o padrão do `application.properties.example`).
- Login em `POST /oauth/token` com `grant_type=password` (corpo `x-www-form-urlencoded`: `username`, `password`) e autenticação **Basic** do cliente OAuth (`angular` ou `mobile`).
- O **access token** (JWT, 15 min) vai no cabeçalho `Authorization: Bearer ...`. O `subject` é o e-mail do usuário.
- O **refresh token** vai num cookie **HttpOnly** (`Path=/oauth/token`, `SameSite=Strict`) e renova o acesso com `grant_type=refresh_token`.
- Logout: `DELETE /tokens/revoke` apaga o cookie.
- Autorização: escopos (`SCOPE_read`, `SCOPE_write`) e permissões (`ROLE_*`) conferidas com `@PreAuthorize`. Só o administrador (`ROLE_CADASTRAR_CASO` e `ROLE_REMOVER_CASO`) mexe no conteúdo dos casos e vê a solução.
- CORS liberado para `http://localhost:4200` (configurável em `app.cors.allowed-origins`).

Existe também o profile `basic-security` (HTTP Basic), mantido por compatibilidade.

## Regras do jogo

- Cada sessão pertence ao usuário do token; a sessão de outra pessoa responde 404.
- Só uma sessão `EM_ANDAMENTO` por caso e usuário.
- Cada depoimento custa horas; perguntar de novo algo já ouvido não custa nada. Alguns depoimentos liberam pistas.
- A solução nunca é enviada ao jogador antes da acusação. Só se acusa uma vez.
- **Pontuação:** 50 (culpado) + 25 (arma) + 25 (motivação) + 5 por hora restante se acertou tudo, multiplicados por 1, 2 ou 3 conforme a dificuldade (FÁCIL, MÉDIO, DIFÍCIL).

## Endpoints principais

- POST `/usuarios`: público (cadastro)
- POST `/oauth/token`: público (login e refresh)
- DELETE `/tokens/revoke`: logout
- GET `/usuarios/me`: jogador
- GET `/casos`, `/casos/{id}`, `/suspeitos?casoId=`: jogador
- POST `/sessoes`: jogador (iniciar investigação)
- GET `/sessoes/minhas`, `/sessoes/{id}`: jogador
- POST `/sessoes/{id}/interrogar`: jogador
- POST `/sessoes/{id}/acusar`: jogador
- GET `/ranking`: jogador
- POST/DELETE `/casos`, `/casos/{id}`: admin
- POST `/suspeitos`: admin
- GET/POST `/casos/{id}/armas`, `/motivacoes`, `/pistas`: admin
- PUT/DELETE `/pistas/{id}`, `/armas/{id}`, `/motivacoes/{id}`: admin
- GET/POST `/suspeitos/{id}/depoimentos`: admin
- PUT/DELETE `/depoimentos/{id}`: admin
- GET/PUT `/casos/{id}/solucao`: admin

A lista completa, com exemplos e testes automáticos, está na coleção do Postman.

## Banco de dados e Flyway

As migrações ficam em `src/main/resources/db/migration`:

- `V1__criar_tabelas.sql`: 11 tabelas do domínio (usuário, caso, suspeito, arma, motivação, solução, pista, depoimento, sessão e as tabelas de ligação)
- `V2__carga_inicial_caso_teste.sql`: primeiro caso (Mansão Whitmore)
- `V3__criar_permissoes_e_usuarios.sql`: permissões e usuários iniciais
- `V4__casos_de_demonstracao.sql`: mais dois casos completos
- `V5__senhas_de_demonstracao.sql`: senhas (BCrypt) das contas de demonstração

Nunca edite uma migração já aplicada: crie a próxima (`V6`...).

## Testes (Postman)

A coleção está em `docs/postman/saga-detective.postman_collection.json`.

1. No Postman: *Import* e escolha o arquivo.
2. Abra a coleção, aba *Variables*, e preencha `clientSecret` com o segredo do cliente `angular` que você pôs no `application.properties`.
3. Com a API rodando, use *Run collection*. São 33 requisições e 39 testes automáticos, que cobrem cadastro, login, partida completa, regras de negócio, permissões (403) e painel admin.

## Estrutura do projeto

```
src/main/java/com/example/demo
  config/            segurança (OAuth/JWT), CORS
  model/             entidades JPA
  repository/        Spring Data (e consultas com Criteria API)
  service/           regras de negócio
  resource/          controllers REST
  dto/               objetos de entrada e saída
  exceptionhandler/  tratamento de erros
src/main/resources
  db/migration/      scripts Flyway
docs/postman/        coleção de testes
```

## Limitações conhecidas

- O access token não é revogado no servidor (expira sozinho em 15 minutos); o logout apaga o cookie do refresh.
- Respostas 403 saem sem corpo JSON.
- Num front SPA o segredo do cliente OAuth fica visível no navegador; em produção isso pediria o fluxo Authorization Code com PKCE.
