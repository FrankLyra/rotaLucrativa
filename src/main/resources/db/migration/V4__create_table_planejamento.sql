CREATE TABLE planejamento (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              motorista_id BIGINT NOT NULL,
                              dia_semana VARCHAR(10) NOT NULL,
                              hora_inicio TIME NOT NULL,
                              hora_fim TIME NOT NULL,
                              regiao VARCHAR(50) NOT NULL,
                              meta_lucro DECIMAL(10,2),
                              FOREIGN KEY (motorista_id) REFERENCES motorista(id)
);