-- Dados iniciais para teste

-- SUPER_ADMIN inicial (ID = 1)
-- Senha: admin123 (bcrypt hash)
-- Perfil: SUPER_ADMIN
-- Ativo: true
-- Primeiro acesso: false
INSERT INTO usuarios (nome, email, telefone, senha, perfil, ativo, primeiro_acesso, created_at, updated_at) VALUES 
('Administrador', 'admin@empresa.com', '(11) 99999-9999', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqEEFv0Hdfwu5NqUxHhF9w07.VuOu', 'SUPER_ADMIN', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Usuários de teste (ainda não ativos - precisam ativar via email)
-- IDs começam do 2 agora
INSERT INTO usuarios (nome, email, telefone, senha, perfil, ativo, primeiro_acesso, created_at, updated_at) VALUES 
('João Silva', 'joao.silva@email.com', '(11) 98765-4321', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqEEFv0Hdfwu5NqUxHhF9w07.VuOu', 'USUARIO', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Maria Santos', 'maria.santos@email.com', '(11) 91234-5678', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqEEFv0Hdfwu5NqUxHhF9w07.VuOu', 'USUARIO', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Pedro Oliveira', 'pedro.oliveira@email.com', '(21) 99876-5432', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqEEFv0Hdfwu5NqUxHhF9w07.VuOu', 'USUARIO', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Ana Costa', 'ana.costa@email.com', '(21) 98765-1234', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqEEFv0Hdfwu5NqUxHhF9w07.VuOu', 'USUARIO', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Carlos Pereira', 'carlos.pereira@email.com', '(31) 99999-8888', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MqrqEEFv0Hdfwu5NqUxHhF9w07.VuOu', 'USUARIO', true, false, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Projetos (responsavel_id ajustado: +1 para todos)
INSERT INTO projetos (titulo, descricao, responsavel_id, status, created_at, updated_at) VALUES 
('Sistema de Vendas', 'Desenvolvimento do novo sistema', 2, 'EM_ANDAMENTO', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('App Mobile', 'Aplicativo para clientes', 3, 'PLANEJAMENTO', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Relatórios BI', 'Dashboard de analytics', 4, 'PLANEJAMENTO', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Integração API', 'Conexão com parceiros', 2, 'EM_ANDAMENTO', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Migração BD', 'Atualização do banco de dados', 5, 'SUSPENSO', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Integrantes dos projetos (usuario_id ajustado: +1 para todos)
INSERT INTO projeto_integrante (projeto_id, usuario_id) VALUES 
(1, 3), (1, 4), (1, 5),
(2, 2), (2, 4), (2, 6),
(3, 2), (3, 3), (3, 5),
(4, 3), (4, 4), (4, 6),
(5, 2), (5, 3);

-- Tarefas (responsavel_id ajustado: +1 para todos)
INSERT INTO tarefas (titulo, descricao, responsavel_id, projeto_id, status, justificativa_pendencia, created_at, updated_at) VALUES 
('Configurar ambiente', 'Setup inicial do projeto', 2, 1, 'FINALIZADO', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Desenhar telas', 'Criar protótipos no Figma', 3, 1, 'EM_ANDAMENTO', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Modelar banco', 'Criar diagrama ER', 4, 1, 'FINALIZADO', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Implementar login', 'Autenticação JWT', 5, 1, 'EM_ANDAMENTO', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Testes unitários', 'Cobertura de 80%', 6, 1, 'PENDENTE', 'Aguardando conclusão da implementação do login', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

('Definir requisitos', 'Levantamento funcional', 3, 2, 'EM_ANDAMENTO', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Análise de mercado', 'Pesquisa com usuários', 2, 2, 'PENDENTE', 'Cliente ainda não respondeu email', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

('Selecionar ferramenta', 'Avaliar Power BI vs Tableau', 4, 3, 'PLANEJAMENTO', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

('Documentar endpoints', 'Criar especificação OpenAPI', 3, 4, 'FINALIZADO', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Implementar gateway', 'Kong ou Nginx', 4, 4, 'EM_ANDAMENTO', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),

('Backup atual', 'Criar backup completo', 5, 5, 'SUSPENSO', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Executores das tarefas (usuario_id ajustado: +1 para todos)
INSERT INTO tarefa_executor (tarefa_id, usuario_id) VALUES 
(1, 3), (1, 4),
(2, 4), (2, 5),
(3, 2), (3, 6),
(4, 3), (4, 6),
(5, 2), (5, 5),
(6, 2), (6, 4),
(7, 4), (7, 6),
(8, 2), (8, 3),
(9, 4), (9, 5),
(10, 3), (10, 6),
(11, 2), (11, 3);
