-- RNF0013: domínios previamente cadastrados. INSERT IGNORE torna o script idempotente.
INSERT IGNORE INTO tipo_telefone (id, descricao) VALUES
 (1,'Residencial'),(2,'Comercial'),(3,'Celular');

INSERT IGNORE INTO tipo_logradouro (id, descricao) VALUES
 (1,'Rua'),(2,'Avenida'),(3,'Travessa'),(4,'Alameda'),(5,'Praça'),(6,'Rodovia'),(7,'Estrada');

INSERT IGNORE INTO pais (id, nome) VALUES
 (1,'Brasil'),(2,'Argentina'),(3,'Chile'),(4,'Paraguai'),(5,'Uruguai'),(6,'Portugal'),(7,'Estados Unidos'),(8,'China');

INSERT IGNORE INTO estado (id, sigla, nome) VALUES
 (1,'AC','Acre'),(2,'AL','Alagoas'),(3,'AP','Amapá'),(4,'AM','Amazonas'),(5,'BA','Bahia'),
 (6,'CE','Ceará'),(7,'DF','Distrito Federal'),(8,'ES','Espírito Santo'),(9,'GO','Goiás'),
 (10,'MA','Maranhão'),(11,'MT','Mato Grosso'),(12,'MS','Mato Grosso do Sul'),(13,'MG','Minas Gerais'),
 (14,'PA','Pará'),(15,'PB','Paraíba'),(16,'PR','Paraná'),(17,'PE','Pernambuco'),(18,'PI','Piauí'),
 (19,'RJ','Rio de Janeiro'),(20,'RN','Rio Grande do Norte'),(21,'RS','Rio Grande do Sul'),
 (22,'RO','Rondônia'),(23,'RR','Roraima'),(24,'SC','Santa Catarina'),(25,'SP','São Paulo'),
 (26,'SE','Sergipe'),(27,'TO','Tocantins');

INSERT IGNORE INTO categoria_motivo (id, tipo, descricao) VALUES
 (1,'INATIVACAO','Fornecedor encerrou as atividades'),
 (2,'INATIVACAO','Descumprimento de prazos ou contrato'),
 (3,'INATIVACAO','Qualidade insatisfatória dos produtos'),
 (4,'INATIVACAO','Solicitação do fornecedor'),
 (5,'ATIVACAO','Contrato renegociado'),
 (6,'ATIVACAO','Inativação feita por engano'),
 (7,'ATIVACAO','Retomada do fornecimento');
