-- ============================================================================
-- Script SQL Inicial - Sistema de Agendamento Flexível de Aulas e Oficinas
-- TODO: Daniel / Beatriz - Revisar tipos de dados, índices e constraints adicionais
-- ============================================================================

CREATE DATABASE IF NOT EXISTS db_agendamento_aulas
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_agendamento_aulas;

-- ----------------------------------------------------------------------------
-- 1. Tabela: usuarios
-- Armazena Proprietários, Instrutores e Alunos (Herança mapeada por tipo_usuario)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    telefone VARCHAR(20),
    cpf_cnpj VARCHAR(20) NOT NULL UNIQUE,
    tipo_usuario ENUM('PROPRIETARIO', 'INSTRUTOR', 'ALUNO') NOT NULL,
    -- Campos específicos de subtipos (opcionais conforme o tipo_usuario)
    chave_pix VARCHAR(120),
    especialidade VARCHAR(120),
    biografia TEXT,
    matricula VARCHAR(50),
    interesses VARCHAR(255),
    data_cadastro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
-- 2. Tabela: espacos
-- Armazena os espaços físicos disponibilizados pelos Proprietários
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS espacos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    descricao TEXT,
    tipo_espaco ENUM('SALA_AULA', 'LABORATORIO', 'ESTUDIO', 'QUADRA', 'AUDITORIO', 'COZINHA_EXPERIMENTAL', 'ATELIE') NOT NULL,
    capacidade_maxima INT NOT NULL,
    valor_hora DECIMAL(10, 2) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE,
    -- Dados de Endereço (Composição embutida na tabela ou tabela separada)
    logradouro VARCHAR(150) NOT NULL,
    numero VARCHAR(20) NOT NULL,
    complemento VARCHAR(80),
    bairro VARCHAR(80) NOT NULL,
    cidade VARCHAR(80) NOT NULL,
    uf CHAR(2) NOT NULL,
    cep VARCHAR(10) NOT NULL,
    -- Chave estrangeira para o Proprietário
    proprietario_id BIGINT NOT NULL,
    CONSTRAINT fk_espaco_proprietario
        FOREIGN KEY (proprietario_id) REFERENCES usuarios(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ----------------------------------------------------------------------------
-- 3. Tabela: aulas_oficinas
-- Armazena as aulas e oficinas criadas pelos Instrutores em um Espaço
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS aulas_oficinas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    descricao TEXT,
    modalidade ENUM('PRESENCIAL', 'HIBRIDA', 'PRATICA_OFICINA', 'TEORICA') NOT NULL,
    data_hora_inicio DATETIME NOT NULL,
    data_hora_fim DATETIME NOT NULL,
    vagas_totais INT NOT NULL,
    valor_inscricao DECIMAL(10, 2) NOT NULL,
    espaco_id BIGINT NOT NULL,
    instrutor_id BIGINT NOT NULL,
    CONSTRAINT fk_aula_espaco
        FOREIGN KEY (espaco_id) REFERENCES espacos(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_aula_instrutor
        FOREIGN KEY (instrutor_id) REFERENCES usuarios(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

-- ----------------------------------------------------------------------------
-- 4. Tabela: agendamentos
-- Armazena as inscrições/reservas de Alunos nas Aulas/Oficinas
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS agendamentos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    data_solicitacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status ENUM('PENDENTE', 'CONFIRMADO', 'CANCELADO', 'CONCLUIDO') NOT NULL DEFAULT 'PENDENTE',
    valor_pago DECIMAL(10, 2) NOT NULL,
    observacoes VARCHAR(255),
    aula_id BIGINT NOT NULL,
    aluno_id BIGINT NOT NULL,
    CONSTRAINT fk_agendamento_aula
        FOREIGN KEY (aula_id) REFERENCES aulas_oficinas(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_agendamento_aluno
        FOREIGN KEY (aluno_id) REFERENCES usuarios(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    -- Evita inscrição duplicada do mesmo aluno na mesma aula
    CONSTRAINT uk_aluno_aula UNIQUE (aula_id, aluno_id)
);
