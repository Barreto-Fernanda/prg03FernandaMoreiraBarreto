-- V4: tabelas do ciclo de vida da amostra (relações 1 a 4)
CREATE TABLE paciente (
    id   BIGINT       NOT NULL AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    cpf  VARCHAR(11)  NOT NULL,
    CONSTRAINT pk_paciente     PRIMARY KEY (id),
    CONSTRAINT uk_paciente_cpf UNIQUE (cpf)
);

CREATE TABLE exame (
    id   BIGINT       NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    CONSTRAINT pk_exame      PRIMARY KEY (id),
    CONSTRAINT uk_exame_nome UNIQUE (nome)
);

-- Relação 1: várias amostras para um paciente
CREATE TABLE amostra (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    tipo        VARCHAR(50) NOT NULL,
    status      VARCHAR(30) NOT NULL,
    paciente_id BIGINT      NOT NULL,
    CONSTRAINT pk_amostra          PRIMARY KEY (id),
    CONSTRAINT fk_amostra_paciente FOREIGN KEY (paciente_id) REFERENCES paciente (id)
);

-- Relação 2: N-N; a chave dupla impede repetir o exame na mesma amostra
CREATE TABLE amostra_exame (
    amostra_id BIGINT NOT NULL,
    exame_id   BIGINT NOT NULL,
    CONSTRAINT pk_amostra_exame         PRIMARY KEY (amostra_id, exame_id),
    CONSTRAINT fk_amostra_exame_amostra FOREIGN KEY (amostra_id) REFERENCES amostra (id),
    CONSTRAINT fk_amostra_exame_exame   FOREIGN KEY (exame_id)   REFERENCES exame (id)
);

-- Relação 3: histórico; status_anterior é NULL só na primeira movimentação
CREATE TABLE movimentacao_amostra (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    amostra_id      BIGINT      NOT NULL,
    status_anterior VARCHAR(30),
    status_novo     VARCHAR(30) NOT NULL,
    data_hora       DATETIME(6) NOT NULL,
    CONSTRAINT pk_movimentacao_amostra PRIMARY KEY (id),
    CONSTRAINT fk_movimentacao_amostra FOREIGN KEY (amostra_id) REFERENCES amostra (id)
);

-- Relação 4: o UNIQUE garante no máximo um laudo por amostra (1-1)
CREATE TABLE laudo (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    amostra_id   BIGINT        NOT NULL,
    resultado    VARCHAR(2000) NOT NULL,
    data_emissao DATETIME(6)   NOT NULL,
    CONSTRAINT pk_laudo         PRIMARY KEY (id),
    CONSTRAINT uk_laudo_amostra UNIQUE (amostra_id),
    CONSTRAINT fk_laudo_amostra FOREIGN KEY (amostra_id) REFERENCES amostra (id)
);

-- Dados iniciais fictícios
INSERT INTO paciente (nome, cpf) VALUES
    ('Maria Souza', '11111111111'),
    ('João Pereira', '22222222222'),
    ('Ana Oliveira', '33333333333');

INSERT INTO exame (nome) VALUES
    ('Hemograma'), ('Glicemia'), ('Colesterol Total'), ('Urina Tipo I'), ('TSH');
