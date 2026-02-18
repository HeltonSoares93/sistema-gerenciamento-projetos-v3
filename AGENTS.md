# AGENTS.md - Sistema de Gerenciamento de Projetos

## Resumo do Projeto
Sistema completo de gerenciamento de projetos com backend Spring Boot e frontend React.

## Stack Tecnológico
- **Backend**: Java 17, Spring Boot 3.2, Spring Data JPA, H2 Database
- **Frontend**: React 18, Bootstrap 5, Axios
- **Build**: Maven (multi-módulo)

## Estrutura de Diretórios
```
projeto-x/
├── pom.xml                    # Maven parent (multi-módulo)
├── AGENTS.md                  # Este arquivo
├── backend/                   # Módulo Spring Boot
│   ├── pom.xml
│   └── src/main/java/com/gerenciamento/
│       ├── entity/
│       ├── repository/
│       ├── dto/
│       ├── service/
│       ├── controller/
│       └── exception/
└── frontend/                  # Módulo React
    ├── package.json
    └── src/
        ├── components/
        ├── services/
        └── App.js
```

## Comandos de Build e Execução

### Backend
```bash
# Compilar
mvn clean install -pl backend

# Executar
mvn spring-boot:run -pl backend
# ou
java -jar backend/target/backend-1.0.0.jar
```

### Frontend
```bash
cd frontend
npm install
npm start
```

### Build Completo
```bash
mvn clean install
```

## Endpoints da API
- `GET /api/usuarios` - Listar usuários
- `POST /api/usuarios` - Criar usuário
- `PUT /api/usuarios/{id}` - Atualizar usuário
- `DELETE /api/usuarios/{id}` - Excluir usuário

- `GET /api/projetos` - Listar projetos
- `POST /api/projetos` - Criar projeto
- `PUT /api/projetos/{id}` - Atualizar projeto
- `DELETE /api/projetos/{id}` - Excluir projeto
- `GET /api/projetos/{id}/tarefas` - Tarefas do projeto

- `GET /api/tarefas` - Listar tarefas
- `POST /api/tarefas` - Criar tarefa
- `PUT /api/tarefas/{id}` - Atualizar tarefa
- `DELETE /api/tarefas/{id}` - Excluir tarefa

- `GET /api/dashboard` - Dados do dashboard

## Configurações Importantes
- Banco H2 em memória (desenvolvimento)
- Console H2: http://localhost:8080/h2-console
- CORS configurado para porta 3000 (React)
- Porta backend: 8080
- Porta frontend: 3000

## Padrões de Código
- Backend: Repository pattern, Service layer, DTOs
- Frontend: Componentes funcionais com hooks
- Validações no frontend e backend

## Observações
- Projeto inicia com status PLANEJAMENTO automaticamente
- Ao cancelar projeto: tarefas não-finalizadas são canceladas
- Justificativa obrigatória apenas para status PENDENTE
- Exclusão de projeto requer confirmação se houver tarefas
