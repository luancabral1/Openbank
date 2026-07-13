-- =========================================================
-- PROJETO: OpenBank
-- BASE DE DADOS: MySQL
-- =========================================================

CREATE DATABASE IF NOT EXISTS openbank
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE openbank;


-- =========================================================
-- TABELA: CLIENTES
-- =========================================================

CREATE TABLE IF NOT EXISTS clientes (
  id_cliente INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  telefone VARCHAR(20),
  nif VARCHAR(20) UNIQUE,
  password_hash VARCHAR(255) NOT NULL
);


-- =========================================================
-- TABELA: FUNCIONARIOS
-- =========================================================

CREATE TABLE IF NOT EXISTS funcionarios (
  id_funcionario INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  perfil VARCHAR(50) NOT NULL
);


-- =========================================================
-- TABELA: TIPOS_CONTA
-- =========================================================

CREATE TABLE IF NOT EXISTS tipos_conta (
  id_tipo_conta INT AUTO_INCREMENT PRIMARY KEY,
  nome_tipo VARCHAR(50) NOT NULL UNIQUE,
  descricao VARCHAR(150)
);


-- =========================================================
-- TABELA: CONTAS
-- =========================================================

CREATE TABLE IF NOT EXISTS contas (
  id_conta INT AUTO_INCREMENT PRIMARY KEY,
  numero_conta VARCHAR(30) NOT NULL UNIQUE,
  saldo DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  estado VARCHAR(30) NOT NULL DEFAULT 'ATIVA',
  data_criacao DATE NOT NULL,
  id_cliente INT NOT NULL,
  id_tipo_conta INT NOT NULL,

  CONSTRAINT fk_contas_clientes
    FOREIGN KEY (id_cliente)
    REFERENCES clientes(id_cliente),

  CONSTRAINT fk_contas_tipos_conta
    FOREIGN KEY (id_tipo_conta)
    REFERENCES tipos_conta(id_tipo_conta)
);


-- =========================================================
-- TABELA: TRANSACOES
-- =========================================================

CREATE TABLE IF NOT EXISTS transacoes (
  id_transacao INT AUTO_INCREMENT PRIMARY KEY,
  tipo_transacao VARCHAR(50) NOT NULL,
  valor DECIMAL(12,2) NOT NULL,
  data_transacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  descricao VARCHAR(150),
  id_conta_origem INT,
  id_conta_destino INT,
  id_funcionario INT,

  CONSTRAINT fk_transacoes_conta_origem
    FOREIGN KEY (id_conta_origem)
    REFERENCES contas(id_conta),

  CONSTRAINT fk_transacoes_conta_destino
    FOREIGN KEY (id_conta_destino)
    REFERENCES contas(id_conta),

  CONSTRAINT fk_transacoes_funcionarios
    FOREIGN KEY (id_funcionario)
    REFERENCES funcionarios(id_funcionario)
);


-- =========================================================
-- TABELA: RELATORIOS
-- =========================================================

CREATE TABLE IF NOT EXISTS relatorios (
  id_relatorio INT AUTO_INCREMENT PRIMARY KEY,
  tipo_relatorio VARCHAR(50) NOT NULL,
  data_geracao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  id_funcionario INT NOT NULL,

  CONSTRAINT fk_relatorios_funcionarios
    FOREIGN KEY (id_funcionario)
    REFERENCES funcionarios(id_funcionario)
);


-- =========================================================
-- INSERIR TIPOS DE CONTA
-- =========================================================

INSERT INTO tipos_conta (nome_tipo, descricao) VALUES
('Conta Corrente', 'Conta principal para movimentos diarios'),
('Conta Poupança', 'Conta destinada a guardar dinheiro'),
('Conta Estudante', 'Conta destinada a estudantes'),
('Conta Empresarial', 'Conta destinada a pequenas empresas'),
('Conta Conjunta', 'Conta partilhada por mais de uma pessoa')
ON DUPLICATE KEY UPDATE
  descricao = VALUES(descricao);


-- =========================================================
-- INSERIR CLIENTES
-- =========================================================

INSERT INTO clientes (nome, email, telefone, nif, password_hash) VALUES
('Luan Silva', 'luan@email.com', '912345678', '123456789', '$2a$10$kYkr0I0xBbwqPdvtsfExMO3TB0OryawzEFjGXF72nMfLG.DZwNkG6'),
('Maria Santos', 'maria.santos@email.com', '913456789', '234567891', '$2a$10$kYkr0I0xBbwqPdvtsfExMO3TB0OryawzEFjGXF72nMfLG.DZwNkG6'),
('Pedro Costa', 'pedro.costa@email.com', '914567891', '345678912', '$2a$10$kYkr0I0xBbwqPdvtsfExMO3TB0OryawzEFjGXF72nMfLG.DZwNkG6'),
('Sofia Lopes', 'sofia.lopes@email.com', '915678912', '456789123', '$2a$10$kYkr0I0xBbwqPdvtsfExMO3TB0OryawzEFjGXF72nMfLG.DZwNkG6'),
('Tiago Mendes', 'tiago.mendes@email.com', '916789123', '567891234', '$2a$10$kYkr0I0xBbwqPdvtsfExMO3TB0OryawzEFjGXF72nMfLG.DZwNkG6')
ON DUPLICATE KEY UPDATE
  nome = VALUES(nome),
  telefone = VALUES(telefone),
  nif = VALUES(nif),
  password_hash = VALUES(password_hash);


-- =========================================================
-- INSERIR FUNCIONARIOS
-- =========================================================

INSERT INTO funcionarios (nome, email, password_hash, perfil) VALUES
('Administrador', 'admin@openbank.local', '$2a$10$kYkr0I0xBbwqPdvtsfExMO3TB0OryawzEFjGXF72nMfLG.DZwNkG6', 'ADMINISTRADOR'),
('Bruno Costa', 'bruno.costa@openbank.local', '$2a$10$kYkr0I0xBbwqPdvtsfExMO3TB0OryawzEFjGXF72nMfLG.DZwNkG6', 'FUNCIONARIO'),
('Carla Sousa', 'carla.sousa@openbank.local', '$2a$10$kYkr0I0xBbwqPdvtsfExMO3TB0OryawzEFjGXF72nMfLG.DZwNkG6', 'FUNCIONARIO'),
('Diogo Ferreira', 'diogo.ferreira@openbank.local', '$2a$10$kYkr0I0xBbwqPdvtsfExMO3TB0OryawzEFjGXF72nMfLG.DZwNkG6', 'FUNCIONARIO'),
('Eva Almeida', 'eva.almeida@openbank.local', '$2a$10$kYkr0I0xBbwqPdvtsfExMO3TB0OryawzEFjGXF72nMfLG.DZwNkG6', 'FUNCIONARIO')
ON DUPLICATE KEY UPDATE
  nome = VALUES(nome),
  password_hash = VALUES(password_hash),
  perfil = VALUES(perfil);


-- =========================================================
-- INSERIR CONTAS
-- Os saldos representam o valor atual após as transações
-- de exemplo registadas mais abaixo.
-- =========================================================

INSERT INTO contas (
  numero_conta,
  saldo,
  estado,
  data_criacao,
  id_cliente,
  id_tipo_conta
)
SELECT
  'OB000001',
  800.00,
  'ATIVA',
  CURRENT_DATE,
  c.id_cliente,
  t.id_tipo_conta
FROM clientes c
CROSS JOIN tipos_conta t
WHERE c.email = 'luan@email.com'
  AND t.nome_tipo = 'Conta Corrente'
ON DUPLICATE KEY UPDATE
  saldo = VALUES(saldo),
  estado = VALUES(estado),
  id_cliente = VALUES(id_cliente),
  id_tipo_conta = VALUES(id_tipo_conta);


INSERT INTO contas (
  numero_conta,
  saldo,
  estado,
  data_criacao,
  id_cliente,
  id_tipo_conta
)
SELECT
  'OB000002',
  2400.00,
  'ATIVA',
  CURRENT_DATE,
  c.id_cliente,
  t.id_tipo_conta
FROM clientes c
CROSS JOIN tipos_conta t
WHERE c.email = 'maria.santos@email.com'
  AND t.nome_tipo = 'Conta Poupança'
ON DUPLICATE KEY UPDATE
  saldo = VALUES(saldo),
  estado = VALUES(estado),
  id_cliente = VALUES(id_cliente),
  id_tipo_conta = VALUES(id_tipo_conta);


INSERT INTO contas (
  numero_conta,
  saldo,
  estado,
  data_criacao,
  id_cliente,
  id_tipo_conta
)
SELECT
  'OB000003',
  500.00,
  'ATIVA',
  CURRENT_DATE,
  c.id_cliente,
  t.id_tipo_conta
FROM clientes c
CROSS JOIN tipos_conta t
WHERE c.email = 'pedro.costa@email.com'
  AND t.nome_tipo = 'Conta Estudante'
ON DUPLICATE KEY UPDATE
  saldo = VALUES(saldo),
  estado = VALUES(estado),
  id_cliente = VALUES(id_cliente),
  id_tipo_conta = VALUES(id_tipo_conta);


INSERT INTO contas (
  numero_conta,
  saldo,
  estado,
  data_criacao,
  id_cliente,
  id_tipo_conta
)
SELECT
  'OB000004',
  6250.00,
  'ATIVA',
  CURRENT_DATE,
  c.id_cliente,
  t.id_tipo_conta
FROM clientes c
CROSS JOIN tipos_conta t
WHERE c.email = 'sofia.lopes@email.com'
  AND t.nome_tipo = 'Conta Empresarial'
ON DUPLICATE KEY UPDATE
  saldo = VALUES(saldo),
  estado = VALUES(estado),
  id_cliente = VALUES(id_cliente),
  id_tipo_conta = VALUES(id_tipo_conta);


INSERT INTO contas (
  numero_conta,
  saldo,
  estado,
  data_criacao,
  id_cliente,
  id_tipo_conta
)
SELECT
  'OB000005',
  1500.00,
  'ATIVA',
  CURRENT_DATE,
  c.id_cliente,
  t.id_tipo_conta
FROM clientes c
CROSS JOIN tipos_conta t
WHERE c.email = 'tiago.mendes@email.com'
  AND t.nome_tipo = 'Conta Conjunta'
ON DUPLICATE KEY UPDATE
  saldo = VALUES(saldo),
  estado = VALUES(estado),
  id_cliente = VALUES(id_cliente),
  id_tipo_conta = VALUES(id_tipo_conta);


-- =========================================================
-- INSERIR TRANSACOES
-- As verificações com NOT EXISTS evitam duplicar os dados
-- se o script for executado novamente.
-- =========================================================

INSERT INTO transacoes (
  tipo_transacao,
  valor,
  data_transacao,
  descricao,
  id_conta_origem,
  id_conta_destino,
  id_funcionario
)
SELECT
  'DEPOSITO',
  500.00,
  '2026-02-01 10:30:00',
  'Depósito inicial na conta OB000001',
  NULL,
  conta.id_conta,
  funcionario.id_funcionario
FROM contas conta
CROSS JOIN funcionarios funcionario
WHERE conta.numero_conta = 'OB000001'
  AND funcionario.email = 'admin@openbank.local'
  AND NOT EXISTS (
    SELECT 1
    FROM transacoes
    WHERE descricao = 'Depósito inicial na conta OB000001'
  );


INSERT INTO transacoes (
  tipo_transacao,
  valor,
  data_transacao,
  descricao,
  id_conta_origem,
  id_conta_destino,
  id_funcionario
)
SELECT
  'LEVANTAMENTO',
  100.00,
  '2026-02-03 14:15:00',
  'Levantamento na conta OB000002',
  conta.id_conta,
  NULL,
  funcionario.id_funcionario
FROM contas conta
CROSS JOIN funcionarios funcionario
WHERE conta.numero_conta = 'OB000002'
  AND funcionario.email = 'bruno.costa@openbank.local'
  AND NOT EXISTS (
    SELECT 1
    FROM transacoes
    WHERE descricao = 'Levantamento na conta OB000002'
  );


INSERT INTO transacoes (
  tipo_transacao,
  valor,
  data_transacao,
  descricao,
  id_conta_origem,
  id_conta_destino,
  id_funcionario
)
SELECT
  'TRANSFERENCIA',
  250.00,
  '2026-02-05 09:45:00',
  'Transferência de OB000003 para OB000004',
  origem.id_conta,
  destino.id_conta,
  funcionario.id_funcionario
FROM contas origem
CROSS JOIN contas destino
CROSS JOIN funcionarios funcionario
WHERE origem.numero_conta = 'OB000003'
  AND destino.numero_conta = 'OB000004'
  AND funcionario.email = 'carla.sousa@openbank.local'
  AND NOT EXISTS (
    SELECT 1
    FROM transacoes
    WHERE descricao = 'Transferência de OB000003 para OB000004'
  );


INSERT INTO transacoes (
  tipo_transacao,
  valor,
  data_transacao,
  descricao,
  id_conta_origem,
  id_conta_destino,
  id_funcionario
)
SELECT
  'DEPOSITO',
  1000.00,
  '2026-02-07 16:20:00',
  'Depósito na conta OB000004',
  NULL,
  conta.id_conta,
  funcionario.id_funcionario
FROM contas conta
CROSS JOIN funcionarios funcionario
WHERE conta.numero_conta = 'OB000004'
  AND funcionario.email = 'diogo.ferreira@openbank.local'
  AND NOT EXISTS (
    SELECT 1
    FROM transacoes
    WHERE descricao = 'Depósito na conta OB000004'
  );


INSERT INTO transacoes (
  tipo_transacao,
  valor,
  data_transacao,
  descricao,
  id_conta_origem,
  id_conta_destino,
  id_funcionario
)
SELECT
  'TRANSFERENCIA',
  300.00,
  '2026-02-10 11:00:00',
  'Transferência de OB000005 para OB000001',
  origem.id_conta,
  destino.id_conta,
  funcionario.id_funcionario
FROM contas origem
CROSS JOIN contas destino
CROSS JOIN funcionarios funcionario
WHERE origem.numero_conta = 'OB000005'
  AND destino.numero_conta = 'OB000001'
  AND funcionario.email = 'eva.almeida@openbank.local'
  AND NOT EXISTS (
    SELECT 1
    FROM transacoes
    WHERE descricao = 'Transferência de OB000005 para OB000001'
  );


-- =========================================================
-- INSERIR RELATORIOS
-- =========================================================

INSERT INTO relatorios (
  tipo_relatorio,
  data_geracao,
  id_funcionario
)
SELECT
  'Relatório de Clientes',
  '2026-02-01 08:00:00',
  id_funcionario
FROM funcionarios
WHERE email = 'admin@openbank.local'
  AND NOT EXISTS (
    SELECT 1
    FROM relatorios
    WHERE tipo_relatorio = 'Relatório de Clientes'
  );


INSERT INTO relatorios (
  tipo_relatorio,
  data_geracao,
  id_funcionario
)
SELECT
  'Relatório de Contas Ativas',
  '2026-02-02 08:30:00',
  id_funcionario
FROM funcionarios
WHERE email = 'bruno.costa@openbank.local'
  AND NOT EXISTS (
    SELECT 1
    FROM relatorios
    WHERE tipo_relatorio = 'Relatório de Contas Ativas'
  );


INSERT INTO relatorios (
  tipo_relatorio,
  data_geracao,
  id_funcionario
)
SELECT
  'Relatório de Transações',
  '2026-02-03 09:00:00',
  id_funcionario
FROM funcionarios
WHERE email = 'carla.sousa@openbank.local'
  AND NOT EXISTS (
    SELECT 1
    FROM relatorios
    WHERE tipo_relatorio = 'Relatório de Transações'
  );


INSERT INTO relatorios (
  tipo_relatorio,
  data_geracao,
  id_funcionario
)
SELECT
  'Relatório de Saldos',
  '2026-02-04 10:00:00',
  id_funcionario
FROM funcionarios
WHERE email = 'diogo.ferreira@openbank.local'
  AND NOT EXISTS (
    SELECT 1
    FROM relatorios
    WHERE tipo_relatorio = 'Relatório de Saldos'
  );


INSERT INTO relatorios (
  tipo_relatorio,
  data_geracao,
  id_funcionario
)
SELECT
  'Relatório Mensal',
  '2026-02-05 11:00:00',
  id_funcionario
FROM funcionarios
WHERE email = 'eva.almeida@openbank.local'
  AND NOT EXISTS (
    SELECT 1
    FROM relatorios
    WHERE tipo_relatorio = 'Relatório Mensal'
  );


-- =========================================================
-- CONSULTAS PARA TESTAR A BASE DE DADOS
-- =========================================================

SELECT * FROM clientes;

SELECT * FROM funcionarios;

SELECT * FROM tipos_conta;

SELECT * FROM contas;

SELECT * FROM transacoes;

SELECT * FROM relatorios;


-- Consultar clientes e respetivas contas
SELECT
  clientes.nome AS cliente,
  clientes.email,
  contas.numero_conta,
  tipos_conta.nome_tipo AS tipo_conta,
  contas.saldo,
  contas.estado
FROM clientes
INNER JOIN contas
  ON clientes.id_cliente = contas.id_cliente
INNER JOIN tipos_conta
  ON contas.id_tipo_conta = tipos_conta.id_tipo_conta;


-- Consultar transações com contas e funcionário responsável
SELECT
  transacoes.id_transacao,
  transacoes.tipo_transacao,
  transacoes.valor,
  transacoes.data_transacao,
  transacoes.descricao,
  conta_origem.numero_conta AS conta_origem,
  conta_destino.numero_conta AS conta_destino,
  funcionarios.nome AS funcionario
FROM transacoes
LEFT JOIN contas AS conta_origem
  ON transacoes.id_conta_origem = conta_origem.id_conta
LEFT JOIN contas AS conta_destino
  ON transacoes.id_conta_destino = conta_destino.id_conta
LEFT JOIN funcionarios
  ON transacoes.id_funcionario = funcionarios.id_funcionario
ORDER BY transacoes.data_transacao DESC;