# 💳 Fintech — Gestão Financeira Pessoal (Full Stack)

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?logo=springboot&logoColor=white)
![Oracle](https://img.shields.io/badge/Oracle-Database-F80000?logo=oracle&logoColor=white)
![Next.js](https://img.shields.io/badge/Next.js-16-000000?logo=nextdotjs&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript&logoColor=white)
![Tailwind](https://img.shields.io/badge/Tailwind-4-06B6D4?logo=tailwindcss&logoColor=white)

Aplicação web completa de finanças pessoais: **API REST em Java/Spring Boot** com banco **Oracle**
e **front-end em Next.js/React**. O usuário cria uma conta, registra receitas e despesas por categoria,
controla dívidas, contas bancárias e investimentos, e acompanha tudo em um painel.

Projeto desenvolvido em grupo no curso da **FIAP**.

![Visão geral](docs/img/dashboard.png)

<p align="center">
  <img src="docs/img/login.png" width="49%" alt="Login">
  <img src="docs/img/despesas.png" width="49%" alt="Despesas">
</p>

> Telas capturadas com dados fictícios.

---

## ✨ Funcionalidades

- Cadastro, login e logout com **token Bearer** e senhas com **hash PBKDF2 + salt**
- CRUD completo de **receitas, despesas, categorias, bancos, dívidas externas e investimentos**
- **Dashboard**: saldo disponível, total de receitas, despesas pagas, contas a pagar e total investido
- Despesas pagas/pendentes e vinculadas a dívidas
- Validação de dados no back-end com mensagens de erro em português
- Layout responsivo (desktop e celular), tratamento de erros e estados de carregamento

## 🧱 Arquitetura

```
fintech-gestao-financeira/
├── backend/                 API REST — Java 21 + Spring Boot 4 + Spring Data JPA + Oracle
│   ├── controller/          endpoints /api/*
│   ├── service/             regras de negócio, token e hash de senhas
│   ├── repository/          Spring Data JPA
│   ├── model/ · dto/        entidades JPA e DTOs (records) de entrada/saída
│   ├── exception/           tratamento global de erros e validações
│   └── sql/                 scripts de criação das tabelas Oracle
└── frontend/                Next.js 16 (App Router) + React 19 + TypeScript + Tailwind 4
    ├── src/app/(autenticado)/   rotas protegidas (receitas, despesas, bancos...)
    ├── src/app/(components)/    componentes React da interface
    └── src/app/api/[...caminho] proxy server-side para a API Java
```

O front-end nunca chama o Java direto do navegador: um **route handler do Next.js** encaminha as
requisições `/api/*` para o back-end, evitando problemas de CORS e escondendo o endereço da API.

### Endpoints principais

| Recurso | Rotas |
|---|---|
| Autenticação | `POST /api/auth/login` · `GET /api/auth/sessao` · `POST /api/auth/logout` |
| Usuários | `GET/POST /api/usuarios` · `GET/PUT/DELETE /api/usuarios/{id}` |
| Receitas / Despesas | `GET/POST /api/receitas` · `/api/despesas` · `GET/PUT/DELETE .../{id}` |
| Categorias, Bancos, Dívidas, Investimentos | CRUD em `/api/categorias`, `/api/bancos`, `/api/dividas`, `/api/investimentos` |
| Dashboard | `GET /api/dashboard` |

## 🚀 Como executar

### 1. Banco de dados

Crie as tabelas em um Oracle com `backend/sql/01_criar_tabelas.sql`.

### 2. Back-end (porta 8080)

Requisitos: JDK 21. Informe as credenciais do banco por variáveis de ambiente (veja `backend/.env.example`):

```bash
cd backend
export DB_URL=jdbc:oracle:thin:@localhost:1521:orcl
export DB_USERNAME=seu_usuario
export DB_PASSWORD=sua_senha
./mvnw spring-boot:run
```

No Windows (PowerShell): `$env:DB_USERNAME="seu_usuario"` etc. e depois `.\mvnw.cmd spring-boot:run`.

### 3. Front-end (porta 3000)

Requisitos: Node.js 22.12+.

```bash
cd frontend
npm install
npm run dev
```

Acesse http://localhost:3000 e crie uma conta na tela inicial.
Se a API estiver em outro endereço, crie `frontend/.env.local` com `BACKEND_URL=http://...`.

---

Projeto acadêmico em grupo — FIAP · Repositório mantido por **Pedro Henrique Romeu** · [GitHub](https://github.com/PedroRomeu77)
