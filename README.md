# E-commerce de Livros: CDU01 Manter Cadastro de Fornecedores

Java 21, Spring Boot 3.5, Hibernate (JPA), MySQL, front-end em HTML, CSS e JS puro (pasta `static`).

## Como rodar
1. MySQL em execução em `localhost:3306` (o banco `ecommerce_livros` é criado sozinho).
2. Usuário e senha: variáveis `DB_USER` e `DB_PASSWORD` (padrão `root` / `root`) ou edite `application.properties`.
3. `mvn spring-boot:run`
4. Abra http://localhost:8080

As tabelas são criadas pelo Hibernate e os domínios (RNF0013) pelo `data.sql`.

## Estrutura (br.fatec.ecommerce)
- `model`: entidades JPA (Model do MVC)
- `controller`: REST (Controller do MVC)
- `static/`: telas (View do MVC)
- `facade`: IFachada e Fachada
- `strategy`: IStrategy e uma classe por regra (RN/RNF)
- `dao`: IDAO, AbstractDAO e DAOs concretos
