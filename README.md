# Sistema de Gerenciamento de Projetos

Sistema completo de gerenciamento de projetos desenvolvido com Java 17 + Spring Boot 3.x no backend e React 18 + Bootstrap 5 no frontend.

## Stack Tecnológico

### Backend
- Java 17
- Spring Boot 3.2
- Spring Data JPA
- Spring Validation
- Spring Security
- JWT (JSON Web Token)
- JavaMail (envio de emails)
- BCrypt (criptografia de senhas)
- H2 Database (desenvolvimento)
- Maven

### Frontend
- React 18
- Bootstrap 5
- React Bootstrap
- React Router DOM
- Axios
- Bootstrap Icons
- Context API (Autenticação)

## Estrutura do Projeto

```
projeto-x/
├── pom.xml                    # Maven parent (multi-módulo)
├── README.md                  # Este arquivo
├── AGENTS.md                  # Informações para agents
├── backend/                   # Módulo Spring Boot
│   ├── pom.xml
│   └── src/main/java/com/gerenciamento/
│       ├── entity/           # Entidades JPA
│       │   ├── Usuario.java
│       │   ├── Projeto.java
│       │   ├── Tarefa.java
│       │   ├── StatusProjeto.java
│       │   └── StatusTarefa.java
│       ├── repository/       # Repositories JPA
│       ├── dto/             # DTOs
│       ├── service/         # Camada de serviço
│       ├── controller/      # Controllers REST
│       ├── exception/       # Exceções customizadas
│       └── GerenciamentoApplication.java
└── frontend/                  # Módulo React
    ├── package.json
    ├── public/
    └── src/
        ├── components/
        │   ├── dashboard/
        │   ├── usuarios/
        │   ├── projetos/
        │   └── tarefas/
        ├── services/
        │   └── api.js
        ├── App.js
        ├── index.js
        └── index.css
```

## Modelo de Dados

### Entidades

#### Usuário
- id: Long (PK)
- nome: String (100)
- email: String (100) unique
- telefone: String (20)
- createdAt: LocalDateTime
- updatedAt: LocalDateTime

#### Projeto
- id: Long (PK)
- titulo: String (100)
- descricao: String (45)
- responsavel: ManyToOne (Usuário)
- status: Enum [PLANEJAMENTO, EM_ANDAMENTO, SUSPENSO, FINALIZADO, CANCELADO]
- integrantes: ManyToMany (Usuário)
- createdAt: LocalDateTime
- updatedAt: LocalDateTime

#### Tarefa
- id: Long (PK)
- titulo: String (100)
- descricao: String (45)
- responsavel: ManyToOne (Usuário)
- projeto: ManyToOne (Projeto)
- status: Enum [PLANEJAMENTO, EM_ANDAMENTO, SUSPENSO, FINALIZADO, CANCELADO, PENDENTE]
- justificativaPendencia: String (255) - obrigatória se status = PENDENTE
- executores: ManyToMany (Usuário)
- createdAt: LocalDateTime
- updatedAt: LocalDateTime

## Regras de Negócio

1. Um projeto DEVE ter um responsável no momento da criação
2. Uma tarefa só pode ser criada vinculada a um projeto existente
3. Ao cancelar projeto: tarefas não-finalizadas são canceladas automaticamente
4. Justificativa de pendência é obrigatória APENAS quando status = PENDENTE
5. Exclusão de projeto requer confirmação se houver tarefas vinculadas

## 🔐 Sistema de Autenticação

### Perfis de Usuário

#### SUPER_ADMIN (Administrador)
- ✅ Acesso total ao sistema
- ✅ Gerencia todos os usuários (criar, editar, bloquear, excluir)
- ✅ Pode editar/excluir qualquer projeto ou tarefa
- ✅ Pode resetar senhas de outros usuários
- ✅ Reenviar emails de ativação
- ✅ Acesso ao log de auditoria

#### USUARIO (Integrante)
- ✅ Visualiza todos os projetos e tarefas
- ✅ Cria novos projetos e tarefas
- ✅ Edita projetos/tarefas onde é responsável
- ❌ Só pode excluir projetos/tarefas onde é responsável
- ❌ Não pode gerenciar outros usuários

### Fluxo de Autenticação

1. **Login**: Usuário informa email e senha → recebe token JWT
2. **Ativação**: Novos usuários recebem email com link de ativação (válido por 48h)
3. **Recuperação**: Esqueceu a senha? Solicita recuperação por email (válido por 24h)
4. **Bloqueio**: Admin pode bloquear/desbloquear acessos sem perder dados
5. **Auditoria**: Todas as ações são registradas (login, criação, edição, exclusão)

### Configuração de Email (Gmail)

Para envio de emails funcionar, configure no `application.properties`:

```properties
spring.mail.username=seu-email@gmail.com
spring.mail.password=sua-senha-de-app
```

**Importante**: Não use sua senha do Gmail! Crie uma "Senha de App":
1. Acesse: https://myaccount.google.com/security
2. Ative a verificação em duas etapas
3. Vá em "Senhas de app" e crie uma nova senha

## Login de Teste

```
Email: admin@empresa.com
Senha: admin123
Perfil: SUPER_ADMIN
```

## Pré-requisitos

- Java 17 ou superior
- Maven 3.8 ou superior
- Node.js 18 ou superior
- NPM ou Yarn

## Como Executar

### Opção 1: Executar Backend e Frontend Separadamente

#### 1. Compilar o Projeto

```bash
# Na raiz do projeto
mvn clean install
```

#### 2. Executar o Backend

```bash
# Opção 1: Via Maven
mvn spring-boot:run -pl backend

# Opção 2: Via Java (após compilar)
java -jar backend/target/backend-1.0.0.jar
```

O backend estará disponível em: http://localhost:8080

Endpoints disponíveis:
- API REST: http://localhost:8080/api
- Console H2: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:gerenciamentodb`
  - Username: `sa`
  - Password: (vazio)

#### 3. Executar o Frontend

```bash
# Entrar na pasta do frontend
cd frontend

# Instalar dependências
npm install

# Iniciar servidor de desenvolvimento
npm start
```

O frontend estará disponível em: http://localhost:3000

### Opção 2: Build Completo (Produção)

```bash
# Na raiz do projeto
mvn clean install

# Executar backend
cd backend
docker build -t gerenciamento-backend .
docker run -p 8080:8080 gerenciamento-backend
```

## API Endpoints

### Autenticação (Público)
- `POST /api/auth/login` - Login (retorna JWT)
- `POST /api/auth/ativar` - Ativar conta com token
- `POST /api/auth/recuperar-senha` - Solicitar recuperação
- `POST /api/auth/redefinir-senha` - Redefinir senha com token
- `GET /api/auth/me` - Dados do usuário logado

### Usuários (Autenticado)
- `GET /api/usuarios` - Listar usuários ativos
- `GET /api/usuarios/{id}` - Buscar usuário por ID
- `PUT /api/usuarios/{id}` - Atualizar próprio perfil

### Projetos
- `GET /api/projetos` - Listar todos os projetos
- `GET /api/projetos?status={status}` - Filtrar por status
- `GET /api/projetos/{id}` - Buscar projeto por ID
- `POST /api/projetos` - Criar novo projeto
- `PUT /api/projetos/{id}` - Atualizar projeto
- `DELETE /api/projetos/{id}` - Excluir projeto

### Tarefas
- `GET /api/tarefas` - Listar todas as tarefas
- `GET /api/tarefas?projetoId={id}` - Filtrar por projeto
- `GET /api/tarefas?status={status}` - Filtrar por status
- `GET /api/tarefas/{id}` - Buscar tarefa por ID
- `POST /api/tarefas` - Criar nova tarefa
- `PUT /api/tarefas/{id}` - Atualizar tarefa
- `DELETE /api/tarefas/{id}` - Excluir tarefa

### Dashboard
- `GET /api/dashboard` - Dados estatísticos do dashboard

### Admin (SUPER_ADMIN apenas)
- `GET /api/admin/usuarios` - Listar todos os usuários
- `GET /api/admin/usuarios/{id}` - Buscar usuário
- `POST /api/admin/usuarios` - Criar usuário (envia email de ativação)
- `PUT /api/admin/usuarios/{id}` - Editar usuário
- `DELETE /api/admin/usuarios/{id}` - Excluir usuário
- `PUT /api/admin/usuarios/{id}/toggle-status` - Bloquear/Desbloquear usuário
- `PUT /api/admin/usuarios/{id}/resetar-senha` - Resetar senha
- `POST /api/admin/usuarios/{id}/reenviar-ativacao` - Reenviar email de ativação

### Auditoria (SUPER_ADMIN apenas)
- `GET /api/auditoria/recentes` - Últimas 50 ações
- `GET /api/auditoria/usuario/{id}` - Auditoria por usuário
- `GET /api/auditoria/entidade/{tipo}/{id}` - Auditoria por entidade

## Funcionalidades

### Módulo Usuários
- [x] Listar usuários em tabela
- [x] Criar usuário com validação
- [x] Editar usuário
- [x] Excluir usuário com confirmação
- [x] Validação de email único
- [x] Campos obrigatórios

### Módulo Projetos
- [x] Listar projetos com filtro por status
- [x] Criar projeto com responsável e integrantes
- [x] Status inicia como PLANEJAMENTO
- [x] Editar projeto (inclusive status)
- [x] Excluir projeto com confirmação se houver tarefas
- [x] Contador de tarefas na listagem

### Módulo Tarefas
- [x] Listar tarefas com filtros (status e projeto)
- [x] Criar tarefa vinculada a projeto
- [x] Selecionar responsável e executores
- [x] Editar tarefa
- [x] Campo justificativa obrigatório quando status = PENDENTE
- [x] Excluir tarefa

### Dashboard
- [x] Cards com estatísticas
- [x] Total de usuários
- [x] Projetos por status
- [x] Tarefas por status
- [x] Últimos 5 projetos criados
- [x] Últimas 5 tarefas atualizadas

### Autenticação e Segurança
- [x] Login com JWT
- [x] Perfis: SUPER_ADMIN e USUARIO
- [x] Controle de acesso baseado em perfil
- [x] Somente responsável pode editar/excluir próprio projeto/tarefa
- [x] Admin pode editar/excluir tudo
- [x] Ativação de conta via email (token de 48h)
- [x] Recuperação de senha via email (token de 24h)
- [x] Bloqueio/Desbloqueio de usuários
- [x] Log de auditoria (quem fez o quê e quando)

### Admin
- [x] Gestão completa de usuários
- [x] Cadastrar novos usuários (envia email automático)
- [x] Editar usuários existentes
- [x] Bloquear/Desbloquear acessos
- [x] Resetar senhas
- [x] Reenviar emails de ativação
- [x] Excluir usuários
- [x] Visualizar log de auditoria

## Validações

### Backend
- Campos obrigatórios (nome, email, título, etc.)
- Tamanho máximo de campos (100 caracteres para títulos, 45 para descrições)
- Email válido (regex)
- Email único
- Justificativa obrigatória para status PENDENTE
- Projeto obrigatório para tarefa
- Responsável obrigatório

### Frontend
- Validação de formulários antes de enviar
- Contador de caracteres para campos limitados
- Máscaras e formatação
- Feedback visual de erros

## Dados de Teste

O sistema inicia com dados de exemplo:
- 1 SUPER_ADMIN (admin@empresa.com / admin123)
- 5 usuários comuns (João, Maria, Pedro, Ana, Carlos)
- 5 projetos em diferentes status
- 11 tarefas com diferentes status
- Relacionamentos entre usuários, projetos e tarefas

## Padrões de Código

### Backend
- Repository Pattern
- Service Layer
- DTOs para requests/responses
- Validações com Bean Validation
- Tratamento global de exceções
- API RESTful

### Frontend
- Componentes funcionais com Hooks
- Axios para chamadas API
- Bootstrap 5 para UI
- React Router para navegação
- Estado local com useState
- Efeitos colaterais com useEffect

## Troubleshooting

### Porta 8080 já em uso
```bash
# Linux/Mac
lsof -ti:8080 | xargs kill -9

# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### Porta 3000 já em uso
```bash
# Linux/Mac
lsof -ti:3000 | xargs kill -9

# Windows
netstat -ano | findstr :3000
taskkill /PID <PID> /F
```

### Erro de CORS
O backend já está configurado com CORS habilitado para http://localhost:3000.
Se necessário, verifique a anotação `@CrossOrigin` nos controllers.

### Erro ao compilar backend
```bash
# Limpar e recompilar
mvn clean install -U
```

### Erro ao instalar dependências do frontend
```bash
# Limpar cache e reinstalar
cd frontend
rm -rf node_modules package-lock.json
npm install
```

### Problemas com Email (Gmail)
Se os emails não estão sendo enviados:
1. Verifique se configurou a "Senha de App" corretamente
2. Verifique se a verificação em duas etapas está ativa
3. Verifique logs do backend para erros de autenticação
4. Em desenvolvimento, você pode usar Mailtrap para testar sem enviar emails reais

### Token JWT Expirado
O token JWT expira em 24 horas. Se receber erro 401:
1. Faça logout e login novamente
2. O sistema redirecionará automaticamente para a página de login

## Segurança

### Senhas
- Todas as senhas são criptografadas com BCrypt
- Senha mínima: 8 caracteres
- Tokens de ativação expiram em 48 horas
- Tokens de recuperação expiram em 24 horas

### Autenticação
- JWT (JSON Web Token) para autenticação stateless
- Tokens armazenados no localStorage do navegador
- Todas as requisições protegidas exigem token válido
- Interceptor automático para adicionar token nas requisições

### Autorização
- Controle baseado em perfil (SUPER_ADMIN, USUARIO)
- Verificação de permissão em tempo de execução
- Usuários só podem editar/excluir seus próprios projetos/tarefas
- Admin pode gerenciar tudo

### Auditoria
- Todas as ações importantes são registradas
- Log inclui: usuário, ação, entidade, data/hora
- Admin pode visualizar histórico completo

## Desenvolvimento

### Adicionar nova entidade
1. Criar classe Entity em `backend/src/main/java/com/gerenciamento/entity/`
2. Criar Repository em `backend/src/main/java/com/gerenciamento/repository/`
3. Criar DTOs em `backend/src/main/java/com/gerenciamento/dto/`
4. Criar Service em `backend/src/main/java/com/gerenciamento/service/`
5. Criar Controller em `backend/src/main/java/com/gerenciamento/controller/`

### Adicionar nova página no frontend
1. Criar componente em `frontend/src/components/`
2. Adicionar rota em `frontend/src/App.js`
3. Adicionar link no navbar em `frontend/src/App.js`
4. Criar serviço em `frontend/src/services/api.js` (se necessário)

## Contribuição

1. Faça um fork do projeto
2. Crie uma branch para sua feature (`git checkout -b feature/nova-feature`)
3. Commit suas mudanças (`git commit -m 'Adiciona nova feature'`)
4. Push para a branch (`git push origin feature/nova-feature`)
5. Abra um Pull Request

## Licença

Este projeto está sob a licença MIT.

## Contato

Para dúvidas ou sugestões, entre em contato.

---

**Desenvolvido com ❤️ usando Java + Spring Boot + React**
