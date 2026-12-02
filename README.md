# Sistema de Gestão de Hotel

Trabalho de Banco de Dados I - Sistema básico de gestão de hotel com Java, JDBC, PostgreSQL, HTML, CSS e JavaScript.

## Estrutura do projeto

```
1_historias/   historias.pdf (histórias de usuário e regras de negócio)
2_diagrama/    diagrama.png (modelo físico do banco)
3_sql/         ddl.sql (criação das tabelas)
               dml.sql (dados de teste)
               dql.sql (consultas de teste)
4_aplicacao/   src/  (código Java)
               web/  (páginas HTML, CSS e JS)
               lib/  (driver JDBC do PostgreSQL)
               executar.bat
```

## Requisitos

- Java JDK 11 ou superior
- PostgreSQL

## 0. Baixar o projeto

**Com Git** (no terminal):

```
git clone https://github.com/arthuralmeida-dev/sistema-gestao-hotel.git
cd sistema-gestao-hotel
```

**Sem Git:** na página do repositório, clique no botão verde **Code > Download ZIP** e extraia o arquivo.

## 1. Criar o banco de dados

No pgAdmin:

1. Clique com o botão direito em **Databases > Create > Database** e crie o banco `hotel`.
2. Selecione o banco `hotel` e abra o **Query Tool**.
3. Abra e execute (F5) o arquivo `3_sql/ddl.sql`.
4. Abra e execute (F5) o arquivo `3_sql/dml.sql`.

O arquivo `3_sql/dql.sql` tem as consultas usadas para testar o modelo.

## 2. Configurar a senha

No arquivo `4_aplicacao/src/Conexao.java`, coloque a senha do seu PostgreSQL:

```java
private static final String SENHA = "sua_senha";
```

## 3. Rodar a aplicação

**Opção 1 - executar.bat**

Dê dois cliques em `4_aplicacao/executar.bat` ou, pelo terminal:

```
cd 4_aplicacao
.\executar.bat
```

**Opção 2 - VS Code**

Abra a pasta do projeto no VS Code (com o Extension Pack for Java instalado), abra `4_aplicacao/src/Servidor.java` e clique em **Run** acima do método `main`.

Quando aparecer `Servidor iniciado em http://localhost:8080`, abra no navegador:

**http://localhost:8080**

## Telas do sistema

| Página | O que mostra |
|---|---|
| Painel | Reservas futuras e acomodações ocupadas no momento |
| Cadastros | Hóspedes, recepcionistas e categorias de quartos |
| Reservas e Check-in | Nova reserva e check-in |
| Conta do Hóspede | Diárias, período, consumos extras, total a pagar e check-out |
| Hospedagens do Mês | Check-ins realizados no mês escolhido |

## Erros comuns

- **autenticação do tipo senha falhou:** a senha em `Conexao.java` está errada.
- **Address already in use:** o servidor já está rodando em outra janela. Feche a outra.
- **javac não é reconhecido:** o JDK não está instalado ou não está no PATH.
