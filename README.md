# CuidarSystem

O CuidarSystem é uma aplicação de arquitetura monolítica desenvolvida para otimizar a rotina de equipes de enfermagem. A plataforma centraliza o gerenciamento de evoluções, a Sistematização da Assistência de Enfermagem e os cuidados assistenciais.

## Sobre o projeto

O projeto nasce diretamente da trajetória profissional de seu idealizador. Formado em Enfermagem, com pós-graduação em Enfermagem Intensivista, Rodrigo Ferreira uniu o conhecimento de domínio da área da saúde ao desenvolvimento de software para enfrentar desafios reais do ambiente hospitalar.

Mesmo hoje, diversas instituições mantêm registros manuais que consomem tempo precioso da equipe. O objetivo do CuidarSystem é transformar a burocracia assistencial em um fluxo simples, didático e ágil, devolvendo aos profissionais mais tempo para o cuidado direto e a orientação ao paciente.

## Funcionalidades atuais

### Frontend

* Tela pública de apresentação da plataforma
* Alternância entre entrada e criação de conta
* Cadastro de usuários
* Login com opção de manter a sessão ativa
* Proteção de rotas por autenticação
* Inclusão automática do token JWT nas requisições privadas
* Página de perfil para consultar e atualizar nome e e-mail
* Atualização de senha com validação da senha atual
* Exclusão da própria conta
* Logout com limpeza dos dados da sessão
* Dashboard institucional com áreas para pacientes, cuidados, plantões, equipe e relatórios
* Busca visual por paciente ou prontuário
* Interface preparada para visualização de tarefas prioritárias
* Estados vazios quando ainda não existem dados assistenciais

### Backend

* API REST construída com Spring Boot
* Persistência de usuários com PostgreSQL e Spring Data JPA
* Migração inicial do banco com Flyway
* Cadastro de usuários com senha protegida por BCrypt
* Login com autenticação Spring Security
* Autenticação stateless com JWT
* Token com validade de 30 minutos
* Interceptação de requisições protegidas por filtro de segurança
* Configuração de CORS para o frontend local
* Consulta, atualização e exclusão de usuários
* Normalização de e-mails em letras minúsculas
* Tratamento centralizado de exceções
* Validação dos dados recebidos pela API

## Estrutura do projeto

```text
cuidar/
├── cuidar-back/
│   ├── src/main/java/com/rodri/dev/cuidar/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   └── src/main/resources/
│       ├── db/migration/
│       └── application.yaml
└── cuidar-front/
    └── src/app/
        ├── account/
        ├── dashboard/
        ├── app.ts
        ├── app.routes.ts
        ├── auth.guard.ts
        ├── auth.interceptor.ts
        └── UserService.ts
```

## Tecnologias

### Frontend

* Angular 22
* TypeScript 6
* RxJS
* Angular Router
* Angular Forms
* SCSS
* Vitest

### Backend

* Java 21
* Spring Boot 4.1.2
* Spring Web MVC
* Spring Security
* Spring Data JPA
* Bean Validation
* Auth0 Java JWT
* Flyway
* PostgreSQL
* Maven

## Endpoints da API

Base URL: `http://localhost:8080`

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/user` | Público | Cadastra um usuário |
| POST | `/user/login` | Público | Autentica o usuário e retorna um JWT |
| GET | `/user` | Autenticado | Lista todos os usuários |
| GET | `/user/{id}` | Autenticado | Consulta um usuário pelo identificador |
| PUT | `/user/{id}` | Autenticado | Atualiza os dados de um usuário |
| DELETE | `/user/{id}` | Autenticado | Remove um usuário |

As requisições autenticadas devem enviar o token no cabeçalho:

```http
Authorization: Bearer seu_token_jwt
```

## Pré requisitos

* Java 21
* Maven
* PostgreSQL
* Node.js
* npm

## Configuração do backend

Crie um arquivo `.env` na raiz de `cuidar-back` ou na raiz do projeto com as seguintes variáveis:

```properties
DB_URL=jdbc:postgresql://localhost:5432/cuidar
DB_USERNAME=seu_usuario
DB_PASSWORD=sua_senha
JWT_SECRET=uma_chave_secreta_segura
```

Crie o banco PostgreSQL antes de iniciar a aplicação.

Em seguida, execute:

```bash
cd cuidar-back
./mvnw spring-boot:run
```

No Windows, o Maven Wrapper também pode ser executado por:

```powershell
cd cuidar-back
.\mvnw.cmd spring-boot:run
```

A API será iniciada em `http://localhost:8080`.

## Configuração do frontend

Instale as dependências e execute o servidor de desenvolvimento:

```bash
cd cuidar-front
npm install
npm start
```

A aplicação estará disponível em `http://localhost:4200`.

## Executando os testes

Frontend:

```bash
cd cuidar-front
npm test
```

Backend:

```bash
cd cuidar-back
./mvnw test
```

## Estado atual do desenvolvimento

A autenticação completa entre frontend e backend já está implementada, incluindo cadastro, login, JWT, proteção de rotas, consulta de perfil, atualização e exclusão de conta.

O dashboard já apresenta a identidade visual e os principais módulos previstos para a operação de enfermagem. Pacientes, evoluções, SAE, cuidados, escalas, equipe e indicadores assistenciais ainda não possuem persistência ou integração completa com o backend.

Os dados exibidos nesses módulos devem ser tratados como protótipos de interface até a implementação das entidades e endpoints correspondentes.

## Próximos passos

* Implementar cadastro e consulta de pacientes
* Criar prontuários e registros de evoluções
* Desenvolver o fluxo da Sistematização da Assistência de Enfermagem
* Disponibilizar prescrição e controle de cuidados
* Registrar medicações e horários administrativos
* Implementar passagem de plantão
* Criar escalas da equipe de enfermagem
* Adicionar indicadores operacionais e relatórios
* Implementar recuperação e alteração de senha
* Ampliar perfis e níveis de autorização
* Preparar testes de integração e segurança
* Configurar ambientes de produção

## Autor

**Rodrigo Ferreira**

Enfermeiro, especialista em Enfermagem Intensivista e desenvolvedor de software.

## Licença

Este projeto está licenciado sob a licença MIT. Consulte o arquivo `LICENSE` para mais informações.
