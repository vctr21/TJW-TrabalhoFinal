# Sistema Acadêmico (Spring Boot 3)

Aplicação monolítica em Spring Boot para gerenciar alunos, disciplinas e matrículas com controle de acesso por perfil (ADMIN / SECRETARIA) e views em Thymeleaf.

## Stack
- Java 17, Spring Boot 3 (Web, Thymeleaf, Data JPA, Security, Validation)
- Banco local: H2 em memória (perfil padrão); Docker: PostgreSQL (perfil `docker`)
- Build Maven com Checkstyle; Docker/Docker Compose

## Estrutura de código
```
src/main/java/com/example/academiccontrol
  ├─ config/              (inicialização, seeds)
  ├─ config/exception/    (exceções e handler global)
  ├─ controllers/         (controllers MVC Thymeleaf)
  ├─ dtos/                (reservado para DTOs)
  ├─ entities/            (modelos JPA)
  ├─ repositories/        (Spring Data JPA)
  ├─ security/            (configuração Spring Security, UserDetails)
  ├─ services/            (regras de negócio)
  └─ JAcademicoApplication.java
src/main/resources/templates/ (Thymeleaf: login, home, alunos, disciplinas, matrículas)
tests/                        (testes Spring Boot)
scripts/                      (setup/run/test/lint)
docker-compose.yml            (app + PostgreSQL)
```

## Como rodar com Docker (PostgreSQL)
Pré-requisitos: Docker e Docker Compose.
```bash
docker compose build
docker compose up
```
Ou
```bash
docker compose up --build
```
- App: http://localhost:8080
- Banco: host `db`, porta 5432, db `academics`, user `academic`, senha `academicpass`
- Perfil `docker` ativo via `SPRING_PROFILES_ACTIVE=docker`

## Fluxo de navegação
- `/login`: tela de login (form POST padrão do Spring Security)
- `/`: home com botões para Alunos, Matrículas e Disciplinas (esta última só visível a ADMIN)
- `/students`, `/enrollments`: acessíveis a ADMIN e SECRETARIA
- `/disciplines`: acessível apenas a ADMIN (links ocultos para SECRETARIA)
- `/logout`: botão na navbar/home
- Em todas as listas há link de volta para `/`.

## Usuários padrão (seed)
- ADMIN: `admin` / `admin123`
- SECRETARIA: `secretaria` / `secret123`

## Regras de negócio
- Matrícula é única por (aluno, disciplina); duplicatas geram erro de validação.
- Campos `createdBy` são preenchidos com o usuário autenticado.

## Comandos úteis
- Testes: `make test`
- Lint (Checkstyle): `make lint`
- Clean: `make clean`

## Configuração
Personalize via variáveis de ambiente ou properties. `.env.example` traz os padrões; Docker Compose já exporta as credenciais do PostgreSQL. O `ddl-auto=update` é apenas para desenvolvimento.
