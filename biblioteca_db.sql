-- Base de dados: Sistema de Gestão de Bibliotecas
-- Script de criação compatível com os mapeamentos conhecidos dos DAOs.
-- Atenção: este script cria a estrutura; não contém os registos reais da tua instalação.

CREATE DATABASE IF NOT EXISTS biblioteca_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE biblioteca_db;

CREATE TABLE IF NOT EXISTS livros (
    codigo VARCHAR(20) NOT NULL,
    titulo VARCHAR(255) NOT NULL,
    autor VARCHAR(180) NOT NULL,
    editora VARCHAR(180),
    ano_publicacao INT,
    disponivel BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (codigo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS leitores (
    codigo VARCHAR(20) NOT NULL,
    nome VARCHAR(180) NOT NULL,
    telefone VARCHAR(30),
    email VARCHAR(180),
    endereco VARCHAR(255),
    PRIMARY KEY (codigo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS emprestimos (
    codigo VARCHAR(20) NOT NULL,
    livro_codigo VARCHAR(20) NOT NULL,
    leitor_codigo VARCHAR(20) NOT NULL,
    data_emprestimo DATE NOT NULL,
    data_devolucao_prevista DATE NOT NULL,
    data_devolucao_real DATE NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_emprestimos_livros
        FOREIGN KEY (livro_codigo) REFERENCES livros(codigo)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_emprestimos_leitores
        FOREIGN KEY (leitor_codigo) REFERENCES leitores(codigo)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_emprestimos_livro (livro_codigo),
    INDEX idx_emprestimos_leitor (leitor_codigo),
    INDEX idx_emprestimos_ativo (ativo),
    INDEX idx_emprestimos_data (data_emprestimo)
) ENGINE=InnoDB;

-- Exemplo opcional de registo de livro (remova os comentários se desejar testar):
-- INSERT INTO livros (codigo, titulo, autor, editora, ano_publicacao, disponivel)
-- VALUES ('L001', 'Estrutura de Dados', 'Mark Allen Weiss', 'Pearson', 2013, TRUE);
