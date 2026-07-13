# OpenBank — Sistema de Gestão Bancária

> Read this in [English](README.md).

Sistema full-stack de gestão bancária construído com **Java 21 / Spring Boot** no backend e **HTML/CSS/JS** puro no frontend. O OpenBank simula as operações centrais de um banco de varejo: gestão de clientes e contas, depósitos/levantamentos/transferências, histórico de transações e relatórios administrativos, com acesso por perfil para clientes e funcionários.

Projeto originalmente desenvolvido como trabalho final da disciplina de Desenvolvimento de Projeto de Tecnologias e Programação de Sistemas de Informação; organizado e documentado aqui como peça de portfólio.

## Funcionalidades

- **Dois fluxos de autenticação** — login separado para clientes e funcionários/administradores, protegido com JWT.
- **Gestão de clientes (CRUD)** — criar, listar, pesquisar, atualizar e eliminar clientes (eliminação bloqueada enquanto existirem contas associadas).
- **Gestão de contas** — tipos de conta configuráveis e criação de contas por cliente.
- **Saldo e histórico de transações** — extratos por conta, com filtros.
- **Operações** — depósitos, levantamentos e transferências, com registo do funcionário responsável nas operações administrativas.
- **Relatórios** — listagem e consulta administrativa de relatórios.
- **Validações e autorização** — validação de pedidos, proteção de rotas por perfil e respostas de erro em JSON consistentes.

## Tecnologias

| Camada     | Tecnologia |
|------------|------------|
| Backend    | Java 21, Spring Boot, Spring Web, Spring Data JPA, Spring Security, JWT |
| Base de dados | MySQL 8 |
| Frontend   | HTML5, CSS3, JavaScript puro |
| Build      | Maven (wrapper incluído) |

## Arquitetura

```mermaid
flowchart LR
    Browser["Navegador<br/>(frontend estático)"] -->|fetch / JSON| API["API Spring Boot<br/>(REST + JWT)"]
    API -->|Spring Data JPA| DB[(MySQL)]
    API -->|acesso por perfil| Auth["Camada de Segurança<br/>(cliente / funcionário)"]
```

## Estrutura do projeto

```
openbank/
├── README.md
├── base_de_dados/
│   └── openbank.sql          # Esquema + dados de demonstração
├── documentacao/
│   └── Documentacao_Openbank.pdf
└── projeto/
    ├── api/                    # API REST em Spring Boot
    │   ├── .env.example
    │   ├── pom.xml
    │   └── src/
    └── frontend/                # Cliente estático HTML/CSS/JS
        ├── index.html
        ├── css/
        ├── js/
        └── pages/
```

## Como executar

### Requisitos

- Java 21
- MySQL 8 ou compatível
- Navegador atualizado
- Qualquer servidor estático para o frontend (ex.: Live Server do VS Code)

### 1. Base de dados

Executar `base_de_dados/openbank.sql` no MySQL para criar o esquema e carregar os dados de demonstração.

### 2. Configuração da API

```bash
cd projeto/api
cp .env.example .env
```

Editar o `.env` e definir pelo menos `DB_USERNAME`, `DB_PASSWORD` e `JWT_SECRET` com valores locais. O `.env` está no `.gitignore` e nunca deve ser submetido com credenciais reais.

### 3. Executar a API

```bash
./mvnw spring-boot:run       # Linux/macOS
mvnw.cmd spring-boot:run     # Windows
```

A API fica disponível em `http://localhost:8080`.

### 4. Executar o frontend

Abrir a pasta `projeto/frontend` no VS Code e iniciar com Live Server (ou outro servidor estático), depois abrir `index.html` no navegador.

## Contas de demonstração

Estas contas existem apenas no conjunto de dados local semeado por `openbank.sql` — não são credenciais reais e só funcionam contra uma base de dados que você mesmo criou.

| Perfil       | Email                     | Senha |
|--------------|----------------------------|-------|
| Cliente      | `luan@email.com`           | `123456` |
| Funcionário/Admin | `admin@openbank.local`  | `123456` |

## Licença

Distribuído sob a [Licença MIT](LICENSE).

## Autor

**Luan Cabral** — [luancabralcon@gmail.com](mailto:luancabralcon@gmail.com)
