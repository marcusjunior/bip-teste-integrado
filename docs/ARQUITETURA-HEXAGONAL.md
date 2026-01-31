# Arquitetura Hexagonal (Ports and Adapters)

## ✅ Estrutura REAL Implementada

```
backend-module/src/main/java/com/example/backend/
│
├── BackendApplication.java                          # Spring Boot Application
│
├── domain/                                           # 🔵 DOMÍNIO PURO (Núcleo)
│   ├── model/
│   │   └── Beneficio.java                           # Entidade imutável
│   ├── port/
│   │   ├── in/
│   │   │   └── BeneficioUseCase.java                # Port de entrada
│   │   └── out/
│   │       └── BeneficioRepositoryPort.java         # Port de saída
│   ├── service/
│   │   └── BeneficioDomainService.java              # Lógica de negócio
│   └── exception/
│       ├── BeneficioNaoEncontradoException.java
│       └── TransferenciaNegadaException.java
│
├── application/                                      # 🟢 ADAPTERS DE ENTRADA
│   ├── controller/
│   │   └── BeneficioController.java                 # REST API
│   ├── dto/
│   │   ├── BeneficioRequest.java                    # Request DTO
│   │   ├── BeneficioResponse.java                   # Response DTO
│   │   └── TransferenciaRequest.java                # Transferência DTO
│   ├── mapper/
│   │   └── BeneficioDtoMapper.java                  # DTO ↔ Domain
│   └── exception/
│       └── GlobalExceptionHandler.java              # Exception Handler
│
└── infrastructure/                                   # 🟡 ADAPTERS DE SAÍDA
    ├── config/
    │   └── BeanConfiguration.java                   # Spring Config
    └── persistence/
        ├── entity/
        │   └── BeneficioEntity.java                 # JPA Entity
        ├── repository/
        │   └── BeneficioJpaRepository.java          # Spring Data JPA
        ├── mapper/
        │   └── BeneficioMapper.java                 # Entity ↔ Domain
        └── adapter/
            └── BeneficioRepositoryAdapter.java      # Implementa Port
```

## Camadas

### 1. **Domain (Núcleo)**
- **PURO**: Sem dependências de frameworks
- **Imutável**: Entidade Beneficio é imutável
- **Lógica de Negócio**: Toda regra de negócio está no domínio
- **Exceptions**: Exceptions de domínio

**Beneficio.java**:
- Entidade imutável com Builder pattern
- Validações de negócio no construtor
- Métodos de domínio: `transferirPara()`, `aumentarValor()`, `diminuirValor()`

### 2. **Ports (Interfaces)**

#### Ports IN (Entrada):
- `BeneficioUseCase`: Define casos de uso da aplicação
- Não conhece implementação, apenas define o contrato

#### Ports OUT (Saída):
- `BeneficioRepositoryPort`: Define operações de persistência
- Abstração para o repositório

### 3. **Application (Adapters de Entrada)**
- **Controller**: Recebe requisições HTTP
- **DTOs**: Request/Response para API
- **Mappers**: Converte DTO ↔ Domain
- **Exception Handler**: Trata exceções e retorna respostas HTTP

### 4. **Infrastructure (Adapters de Saída)**
- **Entity**: JPA entity para persistência
- **Repository**: Spring Data JPA
- **Adapter**: Implementa `BeneficioRepositoryPort`
- **Mapper**: Converte Entity ↔ Domain
- **Config**: Configuração de beans Spring

## Fluxo de Dados

```
HTTP Request
    ↓
[BeneficioController]  ← Adapter IN (application layer)
    ↓
[BeneficioDtoMapper]   ← Converte Request → Domain
    ↓
[BeneficioUseCase]     ← Port IN (interface)
    ↓
[BeneficioDomainService] ← Domain Service (lógica de negócio)
    ↓
[BeneficioRepositoryPort] ← Port OUT (interface)
    ↓
[BeneficioRepositoryAdapter] ← Adapter OUT (infrastructure)
    ↓
[BeneficioMapper]      ← Converte Domain → Entity
    ↓
[BeneficioJpaRepository] ← Spring Data JPA
    ↓
Database
```

## Benefícios da Arquitetura

### 1. **Domínio Protegido**
- Domínio não depende de frameworks
- Fácil de testar (sem Spring, sem JPA)
- Regras de negócio isoladas

### 2. **Inversão de Dependência**
- Domain define interfaces (ports)
- Infrastructure implementa interfaces
- Domain não conhece Infrastructure

### 3. **Testabilidade**
- Domain pode ser testado sem Spring
- Ports podem ter implementações mock
- Testes unitários rápidos

### 4. **Flexibilidade**
- Trocar framework web? Só mudar controller
- Trocar banco? Só mudar adapter de persistência
- Domínio permanece intacto

## Exemplo de Uso

### Criar Benefício

```java
// 1. Request chega no Controller (Adapter IN)
POST /api/v1/beneficios
{
  "nome": "Vale Alimentação",
  "valor": 500.00
}

// 2. Controller converte Request → Domain
BeneficioRequest request = ...
Beneficio domain = mapper.toDomain(request);

// 3. Chama Use Case (Port IN)
Beneficio created = beneficioUseCase.criar(domain);

// 4. Domain Service valida e salva
// via BeneficioRepositoryPort (Port OUT)
repositoryPort.save(domain);

// 5. Repository Adapter converte Domain → Entity
BeneficioEntity entity = mapper.toEntity(domain);

// 6. JPA persiste
jpaRepository.save(entity);

// 7. Resposta sobe na hierarquia
// Entity → Domain → Response
```

## Regras de Dependência

```
application → domain ← infrastructure
     ↓           ↑
  domain    domain
  (ports)   (ports)
```

**REGRA DE OURO**: 
- Domain NÃO depende de nada
- Application e Infrastructure dependem de Domain
- Infrastructure NÃO conhece Application

## Testes

### Domain (Testes Unitários Puros)
```java
@Test
void deveTransferirComSucesso() {
    Beneficio origem = new Beneficio.Builder()
        .valor(new BigDecimal("1000"))
        .ativo(true)
        .build();
    
    Beneficio destino = new Beneficio.Builder()
        .valor(new BigDecimal("500"))
        .ativo(true)
        .build();
    
    Beneficio resultado = origem.transferirPara(destino, new BigDecimal("200"));
    
    assertEquals(new BigDecimal("800"), resultado.getValor());
}
```

### Application (Testes com Mock)
```java
@Test
void deveCriarBeneficio() {
    BeneficioRepositoryPort mockPort = mock(BeneficioRepositoryPort.class);
    BeneficioUseCase useCase = new BeneficioDomainService(mockPort);
    
    Beneficio beneficio = ...;
    when(mockPort.save(any())).thenReturn(beneficio);
    
    Beneficio created = useCase.criar(beneficio);
    
    assertNotNull(created);
    verify(mockPort).save(any());
}
```

## Vantagens Implementadas

✅ **Domínio puro e imutável**
✅ **Separação clara de responsabilidades**  
✅ **Inversão de dependência**
✅ **Ports (interfaces) para entrada e saída**
✅ **Adapters para frameworks externos**
✅ **Testabilidade máxima**
✅ **Fácil manutenção e evolução**
✅ **Regras de negócio protegidas**

