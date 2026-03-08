CREATE TABLE veiculo (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         modelo VARCHAR(120) NOT NULL,
                         placa VARCHAR(20),
                         km_por_litro DECIMAL(10,2) NOT NULL DEFAULT 0
);