-- Estes comandos DDL (CREATE, DROP) podem ser desnecessários se você usa
-- quarkus.hibernate-orm.database.generation=drop-and-create,
-- pois o Hibernate já criaria a tabela 'embeddings'.
-- Mas se você precisar garantir que a extensão seja criada, pode deixar aqui.
CREATE EXTENSION IF NOT EXISTS vector;

-- Inserções na tabela 'usuario' com sintaxe SQL correta e dados únicos.
-- A ordem dos valores deve corresponder à ordem das colunas na sua tabela: id, nome, descricao, login
INSERT INTO usuario(id, nome, descricao, login,tipo) VALUES(1, 'Felipe Rojas', 'Administrador do Sistema', 'frojas','bom');
INSERT INTO usuario(id, nome, descricao, login,tipo) VALUES(2, 'Marcelo Oliveira', 'Gerente de Projetos', 'moliveira','bom');
INSERT INTO usuario(id, nome, descricao, login,tipo) VALUES(3, 'Isabel Antunes', 'Desenvolvedora Sênior', 'iantunes','medio');
INSERT INTO usuario(id, nome, descricao, login,tipo) VALUES(4, 'Michael Jordan', 'Especialista em Performance', 'mjordan','ruim');
INSERT INTO usuario(id, nome, descricao, login,tipo) VALUES(5, 'Donald Trump', 'Consultor Externo', 'dtrump','ruim');

-- IMPORTANTE: O Hibernate gerencia a sequência do ID para PanacheEntity.
-- Após inserções manuais, a sequência pode ficar dessincronizada.
-- Este comando atualiza a sequência para o próximo valor correto.
-- O nome 'usuario_seq' é o padrão do Hibernate. Verifique o nome real no seu banco se não funcionar.
ALTER SEQUENCE usuario_seq RESTART WITH 6;
