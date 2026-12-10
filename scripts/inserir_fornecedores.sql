-- Massa de teste para a consulta de fornecedores (RNF0011: resposta em até 1 segundo).
-- Rode DEPOIS de iniciar a aplicação ao menos uma vez (o Hibernate cria as tabelas e o data.sql carrega os domínios).
-- MySQL 8 ou superior. Para mudar a quantidade, ajuste "n < 10000" abaixo (e cte_max_recursion_depth, se passar de 100000).
--
-- Para repetir a carga, apague a massa anterior (só remove os registros criados por este script):
--   DELETE FROM fornecedor WHERE email LIKE '%@seed.teste';

USE ecommerce_livros;

SET SESSION cte_max_recursion_depth = 100000;

INSERT INTO fornecedor
  (codigo, razao_social, nome_fantasia, cnpj, email, status,
   tipo_telefone_id, telefone_ddd, telefone_numero,
   tipo_logradouro_id, logradouro, endereco_numero, complemento, bairro, cep, cidade, estado_id, pais_id)
WITH RECURSIVE seq (n) AS (
  SELECT 1
  UNION ALL
  SELECT n + 1 FROM seq WHERE n < 10000
)
SELECT
  CONCAT('TMP', n),                                                          -- código provisório (ajustado abaixo)
  CONCAT(ELT(1 + n % 6, 'Editora', 'Distribuidora', 'Livraria', 'Papelaria', 'Grafica', 'Comercial'),
         ' Teste ', LPAD(n, 5, '0'), ' Ltda'),
  CONCAT('Fantasia ', LPAD(n, 5, '0')),
  CONCAT('99', LPAD(n, 10, '0'), '01'),                                      -- 14 caracteres, único
  CONCAT('fornecedor', n, '@seed.teste'),
  IF(n % 10 = 0, 'INATIVO', 'ATIVO'),                                        -- 10% inativos
  1 + n % 3,
  LPAD(11 + n % 80, 2, '0'),
  CONCAT('9', LPAD(n % 100000000, 8, '0')),
  1 + n % 7,
  CONCAT('Teste ', 1 + n % 500),
  CAST(1 + n % 999 AS CHAR),
  NULL,
  CONCAT('Bairro ', 1 + n % 30),
  LPAD(n % 100000000, 8, '0'),
  CONCAT('Cidade ', 1 + n % 50),
  1 + n % 27,
  1
FROM seq;

-- Mesmo formato do código gerado pela aplicação (FOR + id com 7 dígitos)
UPDATE fornecedor SET codigo = CONCAT('FOR', LPAD(id, 7, '0')) WHERE codigo LIKE 'TMP%';

SELECT COUNT(*) AS total,
       SUM(status = 'ATIVO') AS ativos,
       SUM(status = 'INATIVO') AS inativos
FROM fornecedor;
