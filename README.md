# TP1 - Projeto de Bloco: ADOPET (Console)

Este repositório contém uma aplicação Java pequena que exemplifica uma arquitetura simples para
um sistema de cadastro e gerenciamento de abrigos e pets (ADOPET) com interface console.

Resumo rápido
- Linguagem: Java 21
- Build: Maven
- Organização: CQS (separação entre Queries e Command Handlers)
- Infra: implementação `in-memory` usada para demo/testes

Estrutura do projeto
```
src/
  main/
    java/
      application/            # Handlers (Commands e Queries) — regras de validação e orquestração
      cli/                    # Aplicação console (entrada) e IO abstraído
      command/                # comandos de CLI que usam handlers e ConsoleIO
      domain/                 # objetos de domínio (value objects, entities, records)
      exception/              # exceções de domínio e de aplicação
      gateway/                # contratos (interfaces) de persistência/serviço externo
      infrastructure/         # implementações concretas de gateways (por ex: memory)
  test/
    java/                    # testes de unidade e fakes auxiliares
pom.xml                     # configuração do Maven
```

Descrição dos pacotes e responsabilidades

- `domain`
  - Contém entidades e value objects que modelam o domínio (Pet, Shelter, PetName, PetType, AgeYears, WeightKg, PhoneNumber, Email).
  - Validações e invariantes do domínio são aplicadas nas classes/records apropriadas (por exemplo: `PetName` rejeita nomes nulos ou muito longos).
  - Objetos do domínio são intencionados a serem pequenos e autocontidos — cada objeto valida suas regras.

- `gateway`
  - Define contratos (`interfaces`) para dependências de infraestrutura (por exemplo `PetGateway`, `ShelterGateway`).
  - As implementações desses contratos podem ser trocadas (ex.: implementação em memória, implementação que usa HTTP/DB, etc.).

- `application`
  - Contém handlers que implementam a lógica de aplicação: validação de entrada, transformação para objetos do domínio e delegação para gateways.
  - Segue o padrão CQS: queries (ex.: `ListSheltersQuery`, `ListShelterPetsQuery`) retornam dados; command handlers (ex.: `RegisterPetCommandHandler`) alteram estado.
  - Os handlers lançam exceções de aplicação (`InvalidUserInputException`, `EntityNotFoundException`, etc.) para sinalizar erros previsíveis.

- `command`
  - Implementa comandos utilizados pela camada CLI (cada comando encapsula a interação com o `ConsoleIO` e chama o handler apropriado).
  - `CommandExecutor` é o invoker mínimo que executa os comandos.

- `cli`
  - Aplicação console: `AdopetConsoleApplication` realiza o *wiring* (montagem das infra e handlers) e apresenta o menu interativo.
  - `ConsoleIO` abstrai entrada/saída para facilitar testes e substituições de implementação.

- `infrastructure`
  - Contém implementações concretas de `Gateway`. Atualmente há implementações em memória: `InMemoryPetGateway` e `InMemoryShelterGateway`.
  - As implementações em memória são convenientes para testes e execução local, mantendo comportamento previsível.

- `exception`
  - Exceções específicas de domínio e aplicação usadas para sinalizar erros previstos (entrada inválida, entidade não encontrada, duplicidade, erro remoto, etc.).

- `test` (src/test/java)
  - Testes unitários dos handlers, queries e pequenas integrações.
  - Contém fakes reutilizáveis (`fakes.AbstractFakePetGateway`, `fakes.AbstractFakeShelterGateway`) para reduzir duplicação nos testes.

Pontos relevantes (design / convenções)
- Validação: as camadas superiores (handlers) fazem validação de entrada básica (null/blank) e criam value objects que aplicam regras adicionais.
- Separação de responsabilidades: handlers não conhecem detalhes de como os dados são persistidos; eles dependem apenas dos `Gateway`.
- In-memory implementations: servem para desenvolvimento e testes; substituir por DB/HTTP requer apenas implementar os `Gateway`.
- CSV import/export: `InMemoryPetGateway` tem suporte simplificado de import/export (formato esperado: `tipo,nome,raca,idade,cor,peso`).

Como rodar (local)
1. Compilar e rodar testes:

```bash
mvn test
```

2. Rodar app console localmente:

```bash
mvn -q -DskipTests exec:java -Dexec.mainClass=cli.AdopetConsoleApplication
```

