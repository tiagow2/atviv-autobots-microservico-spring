# ATViv AUTOBOTS MICROSERVICO SPRING

Sistema de gerenciamento para lojas de manutencao veicular.

## Requisitos

- Java 17

## Executar

```cmd
mvnw.cmd spring-boot:run
```

Aplicacao rodara em `http://localhost:8080`

## Usuarios

- admin / admin123
- dompedrofornecedor / 123456
- dompedrofuncionario / 123456
- dompedrocliente / 123456

## Testes com cURL

### 1. Login (obter token JWT)

```bash
curl -X POST http://localhost:8080/autenticacao/login -H "Content-Type: application/json" -d "{\"nomeUsuario\":\"admin\",\"senha\":\"admin123\"}"
```

### 2. GET - Listar todos usuarios

```bash
curl -X GET http://localhost:8080/usuario -H "Authorization: Bearer SEU_TOKEN"
```

### 3. GET - Buscar usuario por ID

```bash
curl -X GET http://localhost:8080/usuario/1 -H "Authorization: Bearer SEU_TOKEN"
```

### 4. POST - Cadastrar usuario

```bash
curl -X POST http://localhost:8080/usuario/cadastro -H "Authorization: Bearer SEU_TOKEN" -H "Content-Type: application/json" -d "{\"nome\":\"Novo Usuario\",\"nomeSocial\":\"Usuario Teste\"}"
```

### 5. PUT - Atualizar usuario

```bash
curl -X PUT http://localhost:8080/usuario/atualizar -H "Authorization: Bearer SEU_TOKEN" -H "Content-Type: application/json" -d "{\"id\":1,\"nome\":\"Nome Atualizado\"}"
```

### 6. DELETE - Excluir usuario

```bash
curl -X DELETE http://localhost:8080/usuario/excluir/1 -H "Authorization: Bearer SEU_TOKEN"
```

## Testes no Insomnia

### Passo 1: Fazer Login

1. Criar requisicao POST
2. URL: `http://localhost:8080/autenticacao/login`
3. Body (JSON):
```json
{
  "nomeUsuario": "admin",
  "senha": "admin123"
}
```
4. Copiar o token retornado

### Passo 2: Configurar Token

1. Ir em Headers de qualquer requisicao
2. Adicionar: `Authorization: Bearer SEU_TOKEN_AQUI`

### Passo 3: CRUD Usuario

**GET - Listar todos**
- Metodo: GET
- URL: `http://localhost:8080/usuario`

**GET - Buscar por ID**
- Metodo: GET
- URL: `http://localhost:8080/usuario/1`

**POST - Criar**
- Metodo: POST
- URL: `http://localhost:8080/usuario/cadastro`
- Body (JSON):
```json
{
  "nome": "Novo Usuario",
  "nomeSocial": "Usuario"
}
```

**PUT - Atualizar**
- Metodo: PUT
- URL: `http://localhost:8080/usuario/atualizar`
- Body (JSON):
```json
{
  "id": 1,
  "nome": "Nome Atualizado"
}
```

**DELETE - Excluir**
- Metodo: DELETE
- URL: `http://localhost:8080/usuario/excluir/1`

### Endpoints Disponiveis

- `/usuario` - CRUD de usuarios
- `/empresa` - CRUD de empresas
- `/mercadoria` - CRUD de mercadorias
- `/servico` - CRUD de servicos
- `/venda` - CRUD de vendas
- `/veiculo` - CRUD de veiculos

Todos seguem o mesmo padrao:
- GET `/{recurso}` - listar todos
- GET `/{recurso}/{id}` - buscar por ID
- POST `/{recurso}/cadastro` - criar
- PUT `/{recurso}/atualizar` - atualizar
- DELETE `/{recurso}/excluir/{id}` - excluir
