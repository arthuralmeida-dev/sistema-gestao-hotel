-- Sistema de Gestao de Hotel - DDL
-- Executar no banco criado para o projeto (ex: CREATE DATABASE hotel;)

DROP TABLE IF EXISTS consumo;
DROP TABLE IF EXISTS produto;
DROP TABLE IF EXISTS hospedagem;
DROP TABLE IF EXISTS reserva;
DROP TABLE IF EXISTS quarto;
DROP TABLE IF EXISTS categoria_quarto;
DROP TABLE IF EXISTS recepcionista;
DROP TABLE IF EXISTS hospede;

CREATE TABLE hospede (
    id_hospede      SERIAL PRIMARY KEY,
    nome            VARCHAR(100) NOT NULL,
    cpf             VARCHAR(11)  NOT NULL UNIQUE,
    telefone        VARCHAR(20),
    email           VARCHAR(100),
    data_nascimento DATE
);

CREATE TABLE recepcionista (
    id_recepcionista SERIAL PRIMARY KEY,
    nome             VARCHAR(100) NOT NULL,
    cpf              VARCHAR(11)  NOT NULL UNIQUE,
    telefone         VARCHAR(20),
    turno            VARCHAR(10)  NOT NULL CHECK (turno IN ('MANHA', 'TARDE', 'NOITE'))
);

CREATE TABLE categoria_quarto (
    id_categoria  SERIAL PRIMARY KEY,
    nome          VARCHAR(50)   NOT NULL UNIQUE,
    descricao     VARCHAR(200),
    capacidade    INTEGER       NOT NULL CHECK (capacidade > 0),
    valor_diaria  NUMERIC(10,2) NOT NULL CHECK (valor_diaria > 0)
);

CREATE TABLE quarto (
    id_quarto    SERIAL PRIMARY KEY,
    numero       VARCHAR(10) NOT NULL UNIQUE,
    andar        INTEGER     NOT NULL,
    id_categoria INTEGER     NOT NULL REFERENCES categoria_quarto (id_categoria)
);

CREATE TABLE reserva (
    id_reserva       SERIAL PRIMARY KEY,
    id_hospede       INTEGER     NOT NULL REFERENCES hospede (id_hospede),
    id_quarto        INTEGER     NOT NULL REFERENCES quarto (id_quarto),
    id_recepcionista INTEGER     NOT NULL REFERENCES recepcionista (id_recepcionista),
    data_reserva     DATE        NOT NULL DEFAULT CURRENT_DATE,
    data_entrada     DATE        NOT NULL,
    data_saida       DATE        NOT NULL,
    situacao         VARCHAR(10) NOT NULL DEFAULT 'ATIVA' CHECK (situacao IN ('ATIVA', 'CANCELADA', 'CONCLUIDA')),
    CHECK (data_saida > data_entrada)
);

CREATE TABLE hospedagem (
    id_hospedagem             SERIAL PRIMARY KEY,
    id_reserva                INTEGER       NOT NULL UNIQUE REFERENCES reserva (id_reserva),
    id_recepcionista_checkin  INTEGER       NOT NULL REFERENCES recepcionista (id_recepcionista),
    id_recepcionista_checkout INTEGER       REFERENCES recepcionista (id_recepcionista),
    data_checkin              TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_checkout             TIMESTAMP,
    valor_diaria              NUMERIC(10,2) NOT NULL CHECK (valor_diaria > 0),
    CHECK (data_checkout IS NULL OR data_checkout >= data_checkin)
);

CREATE TABLE produto (
    id_produto SERIAL PRIMARY KEY,
    nome       VARCHAR(100)  NOT NULL UNIQUE,
    preco      NUMERIC(10,2) NOT NULL CHECK (preco >= 0)
);

CREATE TABLE consumo (
    id_consumo     SERIAL PRIMARY KEY,
    id_hospedagem  INTEGER       NOT NULL REFERENCES hospedagem (id_hospedagem),
    id_produto     INTEGER       NOT NULL REFERENCES produto (id_produto),
    quantidade     INTEGER       NOT NULL CHECK (quantidade > 0),
    valor_unitario NUMERIC(10,2) NOT NULL CHECK (valor_unitario >= 0),
    data_consumo   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
