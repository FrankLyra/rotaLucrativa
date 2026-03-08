CREATE TABLE corrida (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         motorista_id BIGINT NOT NULL,
                         veiculo_id BIGINT NOT NULL,
                         km DECIMAL(10,2) NOT NULL,
                         valor DECIMAL(10,2) NOT NULL,
                         bairro_origem VARCHAR(120),
                         bairro_destino VARCHAR(120),
                         app VARCHAR(10),
                         custo_combustivel DECIMAL(10,2),
                         lucro DECIMAL(10,2),
                         data_hora DATETIME,
                         FOREIGN KEY (motorista_id) REFERENCES motorista(id),
                         FOREIGN KEY (veiculo_id) REFERENCES veiculo(id)
);