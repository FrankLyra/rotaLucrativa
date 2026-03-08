CREATE TABLE motorista (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           nome VARCHAR(120) NOT NULL,
                           email VARCHAR(120),
                           telefone VARCHAR(20),
                           data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);