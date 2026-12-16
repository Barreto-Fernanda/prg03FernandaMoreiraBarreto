-- V5: relações 5 a 8
-- As colunas de usuário aceitam NULL no banco; quem exige o usuário é o Service

-- Relação 5: atendente que registrou a amostra
ALTER TABLE amostra ADD COLUMN atendente_id BIGINT;
ALTER TABLE amostra ADD CONSTRAINT fk_amostra_atendente
    FOREIGN KEY (atendente_id) REFERENCES usuario (id);

-- Relação 6: usuário que fez a mudança de status
ALTER TABLE movimentacao_amostra ADD COLUMN usuario_id BIGINT;
ALTER TABLE movimentacao_amostra ADD CONSTRAINT fk_movimentacao_usuario
    FOREIGN KEY (usuario_id) REFERENCES usuario (id);

-- Relação 7: responsável técnico que emitiu o laudo
ALTER TABLE laudo ADD COLUMN responsavel_id BIGINT;
ALTER TABLE laudo ADD CONSTRAINT fk_laudo_responsavel
    FOREIGN KEY (responsavel_id) REFERENCES usuario (id);

-- Relação 8: N-N entre laudo e exames realizados; a chave dupla impede repetir o exame
CREATE TABLE laudo_exame (
    laudo_id BIGINT NOT NULL,
    exame_id BIGINT NOT NULL,
    CONSTRAINT pk_laudo_exame       PRIMARY KEY (laudo_id, exame_id),
    CONSTRAINT fk_laudo_exame_laudo FOREIGN KEY (laudo_id) REFERENCES laudo (id),
    CONSTRAINT fk_laudo_exame_exame FOREIGN KEY (exame_id) REFERENCES exame (id)
);
