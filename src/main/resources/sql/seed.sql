-- ============================================================================
-- Script SQL de Carga Inicial (Seed) - Dados de Teste para Apresentação (08/12)
-- TODO: Daniel - Ajustar e complementar dados de teste para a demonstração
-- ============================================================================

USE db_agendamento_aulas;

-- 1. Usuários iniciais (Proprietário, Instrutor e Aluno)
INSERT INTO usuarios (nome, email, senha, telefone, cpf_cnpj, tipo_usuario, chave_pix, especialidade, biografia, matricula, interesses)
VALUES
    ('Carlos Mendes (Proprietário)', 'carlos@espacos.com', 'p1$600000$VJ1mwF21eoGcQLNpxpT3LA$uNQW2JNGKRMvgiPX7P-7ktSXbrHivKvrq2rv1IvDAz0', '(32) 99999-1111', '111.222.333-44', 'PROPRIETARIO', 'carlos@pix.com.br', NULL, NULL, NULL, NULL),
    ('Profa. Mariana Souza (Instrutora)', 'mariana@oficinas.com', 'p1$600000$SD0E1jQ_y-Sr7fQbDtCrAA$YOfUJimoyPfW948wJCv8jdRYA3R7xy7xI6T4iighDvI', '(32) 99999-2222', '222.333.444-55', 'INSTRUTOR', NULL, 'Robótica e Programação', 'Mestre em Ciência da Computação e instrutora de oficinas práticas.', NULL, NULL),
    ('Lucas Oliveira (Aluno)', 'lucas@aluno.edu.br', 'p1$600000$bg4OKMLplYSUbpdB1EoUDA$4ni_H6mCVHPKMZ6DlYLfRN7DqEtpSiS6bwp1TNuvY9M', '(32) 99999-3333', '333.444.555-66', 'ALUNO', NULL, NULL, NULL, '20261001', 'Tecnologia, Programação, Música');

-- 2. Espaços Físicos iniciais
INSERT INTO espacos (nome, descricao, tipo_espaco, capacidade_maxima, valor_hora, ativo, logradouro, numero, complemento, bairro, cidade, uf, cep, proprietario_id)
VALUES
    ('Laboratório Maker Centro', 'Bancadas equipadas com tomadas, projetor e ar-condicionado', 'LABORATORIO', 20, 60.00, TRUE, 'Av. Rio Branco', '1500', 'Sala 302', 'Centro', 'Juiz de Fora', 'MG', '36010-010', 1),
    ('Estúdio Criativo Sul', 'Espaço amplo com isolamento acústico e iluminação', 'ESTUDIO', 15, 45.00, TRUE, 'Rua Itamar Franco', '800', 'Térreo', 'São Mateus', 'Juiz de Fora', 'MG', '36025-290', 1);

-- 3. Aulas e Oficinas iniciais
INSERT INTO aulas_oficinas (titulo, descricao, modalidade, data_hora_inicio, data_hora_fim, vagas_totais, valor_inscricao, espaco_id, instrutor_id)
VALUES
    ('Oficina Prática de JavaFX e POO', 'Construção de interfaces desktop modernas com padrão MVC', 'PRATICA_OFICINA', '2026-12-10 14:00:00', '2026-12-10 18:00:00', 15, 50.00, 1, 2);

-- 4. Agendamentos / Inscrições iniciais
INSERT INTO agendamentos (data_solicitacao, status, valor_pago, observacoes, aula_id, aluno_id)
VALUES
    (NOW(), 'CONFIRMADO', 50.00, 'Inscrição confirmada via lote inicial', 1, 3);
