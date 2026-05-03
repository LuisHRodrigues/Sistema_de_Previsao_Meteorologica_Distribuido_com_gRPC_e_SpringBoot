# 🌦️ Sistema de Previsão Meteorológica com gRPC e Spring Boot

## 📌 Descrição

Este projeto implementa um sistema distribuído de previsão meteorológica utilizando **gRPC** para comunicação entre serviços e **Spring Boot** para exposição de uma API REST.

A aplicação é dividida em dois módulos:

- **Servidor gRPC** → responsável pela lógica e dados meteorológicos
- **Cliente REST (Gateway)** → expõe endpoints HTTP e consome o servidor via gRPC

---

## 📁 Estrutura do Projeto

```
├── clientGRPC/                          # Módulo cliente REST (Gateway)
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/clientGRPC/
│   │       │   ├── ClientGrpcApplication.java
│   │       │   ├── controller/
│   │       │   │   └── WeatherController.java
│   │       │   └── DTO/
│   │       │       ├── EstatisticaDTO.java
│   │       │       ├── PrevisaoDiaDTO.java
│   │       │       ├── PrevisaoDTO.java
│   │       │       └── TemperaturaDTO.java
│   │       ├── proto/
│   │       │   └── weather.proto
│   │       └── resources/
│   │           └── application.yml
│   └── pom.xml
│
├── watherGRPC/                          # Módulo servidor gRPC
│   └── watherGRPC/
│       ├── src/
│       │   └── main/
│       │       ├── java/com/example/watherGRPC/
│       │       │   ├── WatherGrpcApplication.java
│       │       │   └── service/
│       │       │       └── WeatherServiceImpl.java
│       │       ├── proto/
│       │       │   └── weather.proto
│       │       └── resources/
│       │           └── application.properties
│       └── pom.xml
│
└── README.md
```

---

## ⚙️ Tecnologias Utilizadas

- Java
- Spring Boot
- gRPC
- Protocol Buffers (Protobuf)
- Maven

---

## 🚀 Como rodar o projeto

### 🔹 1. Clonar o repositório

```bash
git clone <url-do-repositorio>
```

---

### 🔹 2. Rodar o servidor gRPC

```bash
cd server
mvn clean install
mvn spring-boot:run
```

Servidor iniciado em:

```
localhost:9090
```

---

### 🔹 3. Rodar o cliente REST

```bash
cd client
mvn clean install
mvn spring-boot:run
```

Cliente disponível em:

```
http://localhost:8080
```

---

### 🔹 4. Testes via Postman

#### Criar cidade

```
POST http://localhost:8080/cidade?nome=Urutai&temperatura=30
```

#### Listar cidades

```
GET http://localhost:8080/cidades
```

#### Temperatura

```
GET http://localhost:8080/temperatura?cidade=Urutai
```

#### Previsão

```
GET http://localhost:8080/previsao?cidade=Urutai
```

#### Estatísticas

```
GET http://localhost:8080/estatisticas?cidade=Urutai
```

---

## 📄 Explicação do arquivo `.proto`

### 🔹 Definição do serviço

```proto
service WeatherService {
    rpc GetTemperatura (ReqCidade) returns (RespostaTempCidade);
    rpc GetPrevisao (ReqCidade) returns (RespostaPrevisaoCincoDias);
    rpc ListarCidadesCadastradas (Empty) returns (ListaDeCidades);
    rpc AddCidade (ReqAdicionarCidade) returns (RespostaAdicionarCidade);
    rpc GetEstatisticasCidade (ReqCidade) returns (RespostaEstatistica);
}
```

**Explicação:**
Define os métodos remotos (RPCs) disponíveis no servidor.

---

### 🔹 Definição das mensagens

```proto
message ReqCidade {
    string name = 1;
}
```

**Explicação:**
Mensagens são estruturas de dados usadas na comunicação (equivalente a DTOs).

---

### 🔹 Explicação dos RPCs

- **GetTemperatura** → Retorna temperatura atual
- **GetPrevisao** → Retorna previsão dos próximos 5 dias
- **ListarCidadesCadastradas** → Lista cidades cadastradas
- **AddCidade** → Adiciona nova cidade
- **GetEstatisticasCidade** → Retorna média, mínima e máxima

---

### 🔹 Geração de código (stubs)

Ao executar:

```bash
mvn clean compile
```

O `.proto` gera automaticamente:

- Classes de mensagens
- Classe `WeatherServiceGrpc`
- Stub do cliente (`BlockingStub`)
- Classe base do servidor (`ImplBase`)

---

## 🔄 Fluxo da aplicação

```
[HTTP Request]
     ↓
[Controller REST]
     ↓
[gRPC Client Stub]
     ↓
[Servidor gRPC]
     ↓
[Processamento]
     ↓
[Resposta gRPC]
     ↓
[DTO]
     ↓
[JSON Response]
```

---

### 🔹 Passo a passo

1. Cliente faz requisição HTTP
2. Controller cria objeto gRPC
3. Stub envia requisição
4. Servidor processa
5. Resposta retorna
6. Controller converte para DTO
7. JSON é enviado ao cliente

---

## ⚠️ Obs

As classes gRPC **não são retornadas diretamente no REST** devido a problemas de serialização (Jackson).
Foi utilizada uma camada de **DTOs** para conversão.

---

## 📸 Demonstração do sistema

### 🔹 Requisição no Postman

![Requisição Postman](./images/postman-request.png)

---

### 🔹 Resposta da API (JSON)

![Resposta JSON](./images/postman-response.png)
![Resposta JSON](./images/postman-response2.png)

---

### 🔹 Servidor gRPC em execução

![Servidor gRPC](./images/grpc-server.png)

---

### 🔹 Cliente REST rodando

![Cliente REST](./images/rest-server.png)

---

## 🧠 Considerações finais

- Dados simulados em memória
- Arquitetura baseada em comunicação gRPC
- Separação clara entre REST e gRPC
- Projeto preparado para evolução
