# UFPI Connect

> **Aplicação de Internet das Coisas na Disseminação Contextual de Informações em Ambientes Universitários utilizando ESP32 e Bluetooth Low Energy (BLE).**

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Next.js](https://img.shields.io/badge/Next.js-16-000000?style=flat-square&logo=nextdotjs&logoColor=white)
![Flutter](https://img.shields.io/badge/Flutter-Dart%203.13-02569B?style=flat-square&logo=flutter&logoColor=white)
![ESP32](https://img.shields.io/badge/ESP32-BLE-E7352C?style=flat-square&logo=espressif&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![License](https://img.shields.io/badge/Licen%C3%A7a-MIT-blue?style=flat-square)

---

## Sumário

- [Visão Geral](#visão-geral)
- [Arquitetura do Sistema](#arquitetura-do-sistema)
- [Estrutura do Repositório](#estrutura-do-repositório)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Pré-requisitos](#pré-requisitos)
- [Como Executar](#como-executar)
  - [1. Configuração inicial e Banco de Dados](#1-configuração-inicial-e-banco-de-dados)
  - [2. Backend (API REST)](#2-backend-api-rest)
  - [3. Frontend (Painel Administrativo)](#3-frontend-painel-administrativo)
  - [4. Aplicativo Móvel (Flutter)](#4-aplicativo-móvel-flutter)
  - [5. Firmware (ESP32 / BLE)](#5-firmware-esp32--ble)
- [Escopo do MVP](#escopo-do-mvp)
- [Privacidade, Governança e Acessibilidade](#privacidade-governança-e-acessibilidade)
- [Documentação](#documentação)
- [Autoria](#autoria)
- [Licença](#licença)

---

## Visão Geral

O **UFPI Connect** é um projeto de **Smart Campus** desenvolvido como Trabalho de Conclusão de Curso (TCC) em Ciência da Computação na **Universidade Federal do Piauí (UFPI)**.

A solução atua como uma **camada contextual de acesso à informação universitária**: dispositivos **ESP32** instalados em pontos físicos do campus (salas, laboratórios, corredores e blocos) transmitem sinais **Bluetooth Low Energy (BLE)** em modo *advertising*. O aplicativo móvel detecta os sinais próximos, identifica localmente a **zona física mais provável** (com tratamento de RSSI para evitar oscilações) e consulta a API para exibir conteúdos relevantes àquele espaço — como avisos, eventos, monitorias, horários e serviços.

O foco do projeto não é o rastreamento individual ou localização centimétrica de pessoas, mas a **detecção de proximidade e identificação de zonas/contextos** com respeito à privacidade (*privacy by design*) e suporte a navegação manual para acessibilidade.

---

## Arquitetura do Sistema

```mermaid
flowchart TB
    subgraph Campus["Ambiente Físico (Campus UFPI)"]
        E1["ESP32 — Sala A"]
        E2["ESP32 — Laboratório B"]
        E3["ESP32 — Bloco C"]
    end

    E1 -->|BLE Advertising| M["Aplicativo Móvel (Flutter)"]
    E2 -->|BLE Advertising| M
    E3 -->|BLE Advertising| M

    M -->|HTTPS / REST| API["Backend API (Spring Boot)"]
    ADM["Painel Administrativo (Next.js)"] -->|HTTPS / REST| API

    API --> DB[("PostgreSQL")]
```

### Responsabilidade de cada componente

| Módulo | Responsabilidade |
|---|---|
| **Firmware ESP32** (`ufpi-connect-firmware`) | Emissão periódica de pacotes *advertising* BLE com identificador único por zona física e potência configurável. |
| **Aplicativo Móvel** (`ufpi_connect_app`) | *Scanning* BLE, suavização de RSSI, identificação local da zona, consulta à API e fallback de navegação manual por locais. |
| **Backend API** (`ufpi-connect-backend`) | Gestão de locais, beacons, conteúdos contextuais, validade, visibilidade, autenticação e controle de acesso. |
| **Painel Administrativo** (`ufpi-connect-frontend`) | Interface web para gestores e responsáveis cadastrarem locais, beacons e conteúdos com período de publicação. |

---

## Estrutura do Repositório

```text
ufpi-connect/
├── docs/                                   # Documentação acadêmica e técnica do TCC
│   ├── Proposta_TCC_UFPI_Connect.pdf       # Proposta oficial do TCC
│   └── documentacao_tcc_smart_campus.md    # Escopo, fundamentação, arquitetura e metodologia
├── ufpi-connect-backend/                   # API REST em Java 21 + Spring Boot 4 (Maven)
├── ufpi-connect-frontend/                  # Painel administrativo em Next.js 16 + Tailwind CSS 4
├── ufpi_connect_app/                       # Aplicativo móvel multiplataforma em Flutter
├── ufpi-connect-firmware/                  # Firmware dos beacons BLE para ESP32
├── docker-compose.yml                      # Infraestrutura local (PostgreSQL 16)
├── .env.example                            # Modelo de variáveis de ambiente
├── .editorconfig                           # Padrões de formatação entre stacks
├── .gitattributes                          # Normalização de fins de linha e binários
├── .gitignore                              # Regras centralizadas para todo o monorepo
├── LICENSE                                 # Licença MIT
└── README.md                               # Este documento
```

---

## Tecnologias Utilizadas

| Camada | Tecnologias |
|---|---|
| **Backend** | Java 21, Spring Boot 4.1.1, Spring Web MVC, Spring Data JPA, Bean Validation, Maven |
| **Frontend (Admin)** | Next.js 16.3, React 19, TypeScript 5, Tailwind CSS 4, ESLint 9 |
| **Mobile** | Flutter, Dart 3.13, Material Design, Bluetooth Low Energy (BLE) |
| **IoT / Firmware** | ESP32, Bluetooth Low Energy (Advertising), ESP-IDF (NimBLE) / Arduino Framework |
| **Banco de Dados & Infra** | PostgreSQL 16, Docker, Docker Compose |

---

## Pré-requisitos

Antes de rodar o projeto localmente, certifique-se de ter instalado:

- **Git**
- **Docker** e **Docker Compose** (para o banco de dados PostgreSQL)
- **JDK 21** (para o backend — o Maven Wrapper `./mvnw` já está incluso)
- **Node.js 20+** e **npm** (para o frontend administrativo)
- **Flutter SDK** com **Dart 3.13+** e emulador/dispositivo Android ou iOS (para o aplicativo móvel)

---

## Como Executar

### 1. Configuração inicial e Banco de Dados

Clone o repositório, crie o arquivo `.env` a partir do modelo e suba o PostgreSQL com Docker Compose:

```bash
git clone git@github.com:Keyone123/ufpi-connect.git
cd ufpi-connect
cp .env.example .env
docker compose up -d
```

### 2. Backend (API REST)

```bash
cd ufpi-connect-backend
./mvnw spring-boot:run
```

Para executar os testes do backend:

```bash
./mvnw test
```

Por padrão, a API ficará disponível em `http://localhost:8080`. O esquema do banco é versionado pelo Flyway (`src/main/resources/db/migration`) e aplicado na inicialização; os testes usam o PostgreSQL do Docker Compose e desfazem seus dados ao final.

#### Consulta pública de conteúdos por local

`GET /api/locais/{localId}/conteudos` retorna os conteúdos de visibilidade pública, com status publicado e vigentes no instante da requisição (início inclusivo, fim exclusivo), do mais recente para o mais antigo. Um local sem conteúdos vigentes retorna `[]`; um local inexistente ou inativo retorna `404`.

Para carregar duas salas de demonstração (com um aviso exclusivo, um compartilhado e avisos que não devem aparecer):

```bash
docker compose exec -T postgres psql -U ufpi_connect -d ufpi_connect < ufpi-connect-backend/scripts/dados_demonstracao.sql
curl -s http://localhost:8080/api/locais/<local_id da Sala 101>/conteudos
```

Exemplo de resposta para a Sala 101 (as datas dependem do momento da carga):

```json
[
  {"id": 200, "titulo": "Manutenção elétrica no bloco", "descricao": "Possíveis quedas de energia na sexta-feira à tarde.", "categoria": "AVISO", "inicioPublicacao": "2026-12-22T11:25:20.830891Z", "fimPublicacao": "2026-12-25T13:25:20.830891Z"},
  {"id": 199, "titulo": "Mudança de horário da aula de Redes", "descricao": "A aula desta semana começa às 10h.", "categoria": "AVISO", "inicioPublicacao": "2026-12-21T13:25:20.830891Z", "fimPublicacao": "2026-12-29T13:25:20.830891Z"}
]
```

A Sala 102 recebe apenas o aviso compartilhado.

### 3. Frontend (Painel Administrativo)

```bash
cd ufpi-connect-frontend
npm install
npm run dev
```

O painel estará disponível em `http://localhost:3000`.

Comandos úteis:

```bash
npm run lint   # Verificação de lint (ESLint)
npm run build  # Build de produção
```

### 4. Aplicativo Móvel (Flutter)

```bash
cd ufpi_connect_app
flutter pub get
flutter run
```

Para executar os testes e análise estática:

```bash
flutter analyze
flutter test
```

> **Nota sobre BLE:** testes reais de *scanning* Bluetooth Low Energy exigem um dispositivo físico com Bluetooth habilitado, já que emuladores não simulam sinais BLE nativamente.

### 5. Firmware (ESP32 / BLE)

O módulo [`ufpi-connect-firmware/`](ufpi-connect-firmware/README.md) concentrará o código de *advertising* BLE dos beacons ESP32. Consulte o README da pasta para os requisitos de hardware e calibração de potência (TX Power / RSSI).

---

## Escopo do MVP

Para validação experimental no TCC, o MVP contempla:

- **Ambiente piloto:** 1 bloco ou conjunto de laboratórios/salas (3 a 6 zonas com ESP32).
- **Categorias iniciais de conteúdo:** avisos institucionais, eventos, monitorias e informações de salas/laboratórios.
- **Funcionalidades essenciais:**
  - Detecção de contexto por proximidade BLE com suavização de RSSI e histerese;
  - Consulta e exibição de conteúdos válidos associados ao local identificado;
  - Fallback de navegação manual por bloco, sala ou setor;
  - Painel administrativo com autenticação para gestão de locais, beacons e conteúdos com prazo de validade.

---

## Privacidade, Governança e Acessibilidade

O projeto foi desenhado em conformidade com a legislação brasileira aplicável a sistemas de instituições públicas de ensino:

- **LGPD (Lei nº 13.709/2018):** adoção de *privacy by design* — a interpretação de proximidade BLE ocorre localmente no smartphone, sem rastreamento individual nem armazenamento desnecessário de histórico de localização.
- **LAI (Lei nº 12.527/2011):** foco em informações institucionais públicas ou da comunidade acadêmica, evitando dados pessoais sensíveis, notas ou informações sigilosas.
- **Acessibilidade / LBI (Lei nº 13.146/2015):** navegação manual alternativa para usuários sem Bluetooth ou com restrições de permissão, além de boas práticas de contraste, legibilidade e leitores de tela.

---

## Documentação

Toda a documentação de pesquisa, escopo, requisitos funcionais/não funcionais, referências científicas e metodologia de avaliação está disponível em [`docs/`](docs/):

- [Documentação Técnica e Escopo do TCC](docs/documentacao_tcc_smart_campus.md)
- [Proposta Oficial do TCC (PDF)](docs/Proposta_TCC_UFPI_Connect.pdf)

---

## Autoria

- **Autor:** Kauã Marques do Nascimento — Graduando em Ciência da Computação (UFPI)
- **Orientador:** Prof. Dr. Erico Meneses Leão — Universidade Federal do Piauí (UFPI)

---

## Licença

Este projeto está licenciado sob a licença **MIT**. Consulte o arquivo [LICENSE](LICENSE) para mais detalhes.
