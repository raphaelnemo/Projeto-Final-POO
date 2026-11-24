DROP DATABASE IF EXISTS aulasvagas;
CREATE DATABASE aulasvagas;
USE aulasvagas;

CREATE TABLE `usuario` (
	`usuario_id` INT PRIMARY KEY AUTO_INCREMENT NOT NULL,
    `nome` VARCHAR(80) NOT NULL,
    `email` VARCHAR(80) NOT NULL,
    `telefone` CHAR(11) NOT NULL,
    `data_nacimento` DATE,
    `cpf` CHAR(11) NOT NULL,
    `senha` VARCHAR(80) NOT NULL
);

CREATE TABLE `professor` (
	`professor_id` INT PRIMARY KEY AUTO_INCREMENT NOT NULL,
    `nome` VARCHAR(80) NOT NULL,
    `email` VARCHAR(80) NOT NULL,
    `telefone` CHAR(11) NOT NULL,
    `data_nacimento` DATE,
    `qualificacao` TEXT NOT NULL,
    `cpf` CHAR(11) NOT NULL,
    `senha` VARCHAR(80) NOT NULL
);

CREATE TABLE `aula` (
	`aula_id` INT PRIMARY KEY AUTO_INCREMENT NOT NULL,
    `calendario` VARCHAR(80) NOT NULL,
    `horario` VARCHAR(20) NOT NULL,
    `carga_horaria` TINYINT(3) NOT NULL,
    `vagas` TINYINT(3) NOT NULL,
    `id_professor` INT NOT NULL,
    `descricao` TEXT,
	FOREIGN KEY (`id_professor`)
	REFERENCES `professor` (`professor_id`)
);

CREATE TABLE `sala` (
	`sala_id` INT PRIMARY KEY AUTO_INCREMENT NOT NULL,
    `horario` VARCHAR(20) NOT NULL,
    `cep` CHAR(8) NOT NULL,
    `bairro` VARCHAR(40) NOT NULL,
    `rua` VARCHAR(80),
    `numero` VARCHAR(10),
    `referencia` TEXT,
    `id_proprietario` INT NOT NULL,
    `descricao` TEXT,
    FOREIGN KEY (`id_proprietario`)
	REFERENCES `usuario` (`usuario_id`)
);

CREATE TABLE `reserva` (
	`reserva_id` INT PRIMARY KEY AUTO_INCREMENT NOT NULL,
    `id_aula` INT NOT NULL,
    `id_sala` INT NOT NULL,
    FOREIGN KEY (`id_aula`)
	REFERENCES `aula` (`aula_id`),
    FOREIGN KEY (`id_sala`)
	REFERENCES `sala` (`sala_id`)
);

CREATE TABLE `matricula` (
	`matricula_id` INT PRIMARY KEY AUTO_INCREMENT NOT NULL,
    `id_usuario` INT NOT NULL,
    `id_aula` INT NOT NULL,
    FOREIGN KEY (`id_usuario`)
	REFERENCES `usuario` (`usuario_id`),
    FOREIGN KEY (`id_aula`)
	REFERENCES `aula` (`aula_id`)
);

-- ``