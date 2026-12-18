-- V6: perfil do usuário (relação 9: vários usuários para um perfil)
CREATE TABLE perfil (
    id   BIGINT      NOT NULL AUTO_INCREMENT,
    nome VARCHAR(50) NOT NULL,
    CONSTRAINT pk_perfil      PRIMARY KEY (id),
    CONSTRAINT uk_perfil_nome UNIQUE (nome)
);

-- Os três atores do documento de requisitos
INSERT INTO perfil (nome) VALUES
    ('Atendente'), ('Técnico de Laboratório'), ('Responsável Técnico');

-- Cada usuário aponta para um perfil
ALTER TABLE usuario ADD COLUMN perfil_id BIGINT;
ALTER TABLE usuario ADD CONSTRAINT fk_usuario_perfil
    FOREIGN KEY (perfil_id) REFERENCES perfil (id);

-- Usuários que já existiam ficam como Atendente; o perfil pode ser trocado na edição
UPDATE usuario SET perfil_id = (SELECT id FROM perfil WHERE nome = 'Atendente')
    WHERE perfil_id IS NULL;
