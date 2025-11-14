# Etapas 4 e 5 - Criação do Endpoint POST /customer

## 📋 O que fizemos

Criamos um endpoint para **cadastrar clientes** na API, que se comunica com o WireMock para validar os dados.

---

## 🎯 Etapa 4: Mock do WireMock para POST

### O que é um Mock?

Um **mock** é um "servidor falso" que simula respostas de uma API real. Usamos o WireMock para isso.

### Arquivos criados:

#### 1. `post-customer-success.json` (em `mappings/`)

```json
{
  "priority": 1,
  "request": {
    "method": "POST",
    "urlPath": "/customers",
    "bodyPatterns": [
      {
        "matchesJsonPath": "$.DOCNUMBER"
      }
    ]
  },
  "response": {
    "status": 201,
    "fixedDelayMilliseconds": 500,
    "bodyFileName": "post-customer-success-response.json"
  }
}
```

**O que isso significa?**

- `priority: 1` = Esta regra tem prioridade alta (executa primeiro)
- `method: POST` = Só funciona para requisições POST
- `urlPath: /customers` = Quando alguém chamar POST http://localhost:9999/customers
- `bodyPatterns` = Verifica se o JSON tem o campo `DOCNUMBER`
- `matchesJsonPath: "$.DOCNUMBER"` = Procura o campo DOCNUMBER no JSON recebido
- **Se TEM DOCNUMBER** → Retorna status 201 (sucesso) com o arquivo `post-customer-success-response.json`

---

#### 2. `post-customer-error.json` (em `mappings/`)

```json
{
  "priority": 5,
  "request": {
    "method": "POST",
    "urlPath": "/customers"
  },
  "response": {
    "status": 400,
    "fixedDelayMilliseconds": 500,
    "bodyFileName": "post-customer-error-response.json"
  }
}
```

**O que isso significa?**

- `priority: 5` = Prioridade baixa (só executa se a regra 1 não servir)
- Não tem `bodyPatterns` = Aceita QUALQUER POST em `/customers`
- **Se NÃO TEM DOCNUMBER** → Cai aqui e retorna status 400 (erro)

**Por que tem 2 mappings?**

O WireMock testa na ordem de prioridade:
1. Primeiro testa se TEM DOCNUMBER (priority 1) → retorna 201
2. Se não passar no teste 1, cai no fallback (priority 5) → retorna 400

---

#### 3. `post-customer-success-response.json` (em `__files/`)

```json
{
  "STATUSCODE": 0,
  "MESSAGE": "Cliente cadastrado com sucesso"
}
```

**O que é?**
- Resposta que o WireMock devolve quando dá certo
- `STATUSCODE: 0` = 0 significa sucesso no padrão do exercício
- `MESSAGE` = Mensagem de confirmação

---

#### 4. `post-customer-error-response.json` (em `__files/`)

```json
{
  "STATUSCODE": 1,
  "MESSAGE": "Campo DOCNUMBER é obrigatório"
}
```

**O que é?**
- Resposta que o WireMock devolve quando dá erro
- `STATUSCODE: 1` = 1 significa erro
- `MESSAGE` = Mensagem de erro

---

## 🚀 Etapa 5: Endpoint POST na API

Agora vamos criar o código Java que chama esse mock.

### Arquivos criados/modificados:

#### 1. `CreateCustomerRequest.java` (DTO de entrada)

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCustomerRequest {
    
    @JsonProperty("DOCNUMBER")
    @NotBlank(message = "DOCNUMBER é obrigatório")
    private String docNumber;
    
    @JsonProperty("NAME")
    private String name;
    
    // ... outros campos
}
```

**O que isso faz?**

- É uma **classe Java** que representa o JSON que o Postman envia
- `@Data` = Lombok cria automaticamente getters/setters
- `@Builder` = Permite criar objetos assim: `CreateCustomerRequest.builder().docNumber("123").build()`
- `@JsonProperty("DOCNUMBER")` = Quando receber JSON com `DOCNUMBER`, coloca no campo `docNumber`
- `@NotBlank` = **Validação**: o campo é obrigatório

**Exemplo de uso:**

Quando você envia este JSON:
```json
{
  "DOCNUMBER": "12345678900",
  "NAME": "Lucas"
}
```

O Quarkus transforma automaticamente em:
```java
CreateCustomerRequest request = new CreateCustomerRequest();
request.setDocNumber("12345678900");
request.setName("Lucas");
```

---

#### 2. `CreateCustomerResponse.java` (DTO de saída)

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCustomerResponse {
    
    @JsonProperty("MESSAGE")
    private String message;
}
```

**O que isso faz?**

- Representa o JSON que a API vai devolver
- Tem apenas 1 campo: `message`

**Exemplo:**
```java
CreateCustomerResponse response = CreateCustomerResponse.builder()
    .message("Cliente cadastrado com sucesso")
    .build();
```

Vira este JSON:
```json
{
  "MESSAGE": "Cliente cadastrado com sucesso"
}
```

---

#### 3. `MockCreateCustomerRequest.java` e `MockCreateCustomerResponse.java`

São iguais aos anteriores, mas são usados para **comunicação com o WireMock**.

**Por quê duas classes parecidas?**
- `CreateCustomerRequest` = O que o **Postman envia para a API**
- `MockCreateCustomerRequest` = O que a **API envia para o WireMock**

Separamos para manter as responsabilidades organizadas (boa prática de programação).

---

#### 4. `MockCustomerClient.java` (Adicionamos o método POST)

```java
@POST
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
MockCreateCustomerResponse createCustomer(MockCreateCustomerRequest request);
```

**O que isso faz?**

- É uma **interface** (não tem código, só assinatura de método)
- `@POST` = Faz uma requisição POST
- `@Consumes` = Aceita JSON no corpo da requisição
- `@Produces` = Retorna JSON
- O Quarkus **cria automaticamente** o código que chama o WireMock

**Como funciona?**

Quando você chama:
```java
mockClient.createCustomer(request);
```

O Quarkus faz por baixo dos panos:
```
POST http://localhost:9999/customers
Body: { "DOCNUMBER": "123", "NAME": "Lucas" }
```

---

#### 5. `CustomerService.java` (Lógica de negócio)

Adicionamos o método `createCustomer`:

```java
public CreateCustomerResponse createCustomer(CreateCustomerRequest request) throws Exception {
    // 1. Mapeia o request da API para o request do mock
    MockCreateCustomerRequest mockRequest = MockCreateCustomerRequest.builder()
            .docNumber(request.getDocNumber())
            .name(request.getName())
            // ... outros campos
            .build();
    
    // 2. Chama o WireMock
    MockCreateCustomerResponse mockResponse = mockCustomerClient.createCustomer(mockRequest);
    
    // 3. Verifica se deu erro (STATUSCODE = 1)
    if (Integer.valueOf(1).equals(mockResponse.getStatusCode())) {
        throw new Exception(mockResponse.getMessage());
    }
    
    // 4. Retorna sucesso
    return CreateCustomerResponse.builder()
            .message(mockResponse.getMessage())
            .build();
}
```

**O que cada parte faz?**

**Parte 1:** Converte os dados que vieram do Postman para o formato que o WireMock espera
- Pega `request.getDocNumber()` e coloca em `mockRequest.docNumber`
- É como copiar dados de um formulário para outro

**Parte 2:** Chama o WireMock
- Envia o `mockRequest` para `http://localhost:9999/customers`
- Recebe de volta `mockResponse` com `STATUSCODE` e `MESSAGE`

**Parte 3:** Verifica se deu erro
- Se `STATUSCODE == 1` → Lança uma exceção (erro)
- Se `STATUSCODE == 0` → Continua

**Parte 4:** Devolve a resposta
- Pega a `MESSAGE` do WireMock
- Coloca em `CreateCustomerResponse`

---

#### 6. `CustomerResource.java` (Endpoint REST)

Adicionamos o método POST:

```java
@POST
public Response createCustomer(@Valid CreateCustomerRequest request) {
    try {
        CreateCustomerResponse response = customerService.createCustomer(request);
        return Response.status(Response.Status.CREATED).entity(response).build();
        
    } catch (TimeoutException e) {
        ErrorResponse error = ErrorResponse.builder()
                .error("Tempo de resposta excedido")
                .build();
        return Response.status(504).entity(error).build();
        
    } catch (Exception e) {
        ErrorResponse error = ErrorResponse.builder()
                .error("Tempo de resposta excedido")
                .build();
        return Response.status(504).entity(error).build();
    }
}
```

**O que cada parte faz?**

**`@POST`** = Este método responde a requisições POST

**`@Valid CreateCustomerRequest request`** 
- `@Valid` = Ativa a validação (checa se DOCNUMBER está presente)
- Se DOCNUMBER estiver vazio → Retorna HTTP 412 automaticamente

**`try-catch`** = Trata erros
- Se der tudo certo → Retorna HTTP 201 (CREATED)
- Se der timeout → Retorna HTTP 504
- Se der erro genérico → Retorna HTTP 504

**`Response.status(201).entity(response).build()`**
- Cria uma resposta HTTP 201
- Coloca `response` no corpo (vira JSON automaticamente)

---

#### 7. `ValidationExceptionMapper.java` (Tratador de erros de validação)

```java
@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    
    @Override
    public Response toResponse(ConstraintViolationException exception) {
        ErrorResponse error = ErrorResponse.builder()
                .error("DOCNUMBER é obrigatório")
                .build();
        return Response.status(412).entity(error).build();
    }
}
```

**O que isso faz?**

Quando a validação `@NotBlank` falha, o Quarkus lança uma `ConstraintViolationException`.

Esta classe **intercepta** essa exceção e:
- Cria um `ErrorResponse` com a mensagem
- Retorna HTTP 412 (Precondition Failed)

---

## 🔄 Fluxo completo

### Cenário 1: POST com DOCNUMBER (sucesso)

```
1. Postman envia:
   POST http://localhost:8080/customer
   { "DOCNUMBER": "123", "NAME": "Lucas" }

2. CustomerResource recebe e valida
   - @Valid checa DOCNUMBER → OK ✅

3. CustomerService.createCustomer()
   - Converte para MockCreateCustomerRequest
   - Chama WireMock: POST http://localhost:9999/customers

4. WireMock recebe
   - Testa priority 1: TEM DOCNUMBER? SIM ✅
   - Retorna: { "STATUSCODE": 0, "MESSAGE": "Cliente cadastrado com sucesso" }

5. CustomerService verifica
   - STATUSCODE == 0 → Sucesso ✅
   - Retorna CreateCustomerResponse

6. CustomerResource devolve
   - HTTP 201 Created
   - { "MESSAGE": "Cliente cadastrado com sucesso" }
```

---

### Cenário 2: POST sem DOCNUMBER (erro)

```
1. Postman envia:
   POST http://localhost:8080/customer
   { "NAME": "Lucas" }  ← SEM DOCNUMBER

2. CustomerResource tenta validar
   - @Valid checa DOCNUMBER → VAZIO ❌
   - Lança ConstraintViolationException

3. ValidationExceptionMapper intercepta
   - Cria ErrorResponse
   - Retorna HTTP 412 Precondition Failed
   - { "error": "DOCNUMBER é obrigatório" }
```

---

## 📚 Conceitos importantes

### 1. DTO (Data Transfer Object)
- Classes simples para transportar dados
- Exemplo: `CreateCustomerRequest`, `CreateCustomerResponse`

### 2. Service (Camada de Serviço)
- Onde fica a lógica de negócio
- Exemplo: `CustomerService`

### 3. Resource (Camada REST)
- Onde ficam os endpoints (URLs)
- Exemplo: `CustomerResource`

### 4. Client (Cliente REST)
- Interface para chamar APIs externas
- Exemplo: `MockCustomerClient`

### 5. Validação Bean Validation
- `@NotBlank`, `@Valid` = Validam dados automaticamente

### 6. Exception Mapper
- Transforma exceções Java em respostas HTTP
- Exemplo: `ValidationExceptionMapper`

---

## 🎓 Resumo

Criamos uma API completa que:
1. ✅ Recebe dados do Postman (JSON)
2. ✅ Valida se DOCNUMBER está presente
3. ✅ Chama o WireMock para "simular" um banco de dados
4. ✅ Retorna HTTP 201 se sucesso
5. ✅ Retorna HTTP 412 se DOCNUMBER estiver vazio
6. ✅ Retorna HTTP 504 se der timeout

Tudo isso seguindo boas práticas de organização de código! 🚀
