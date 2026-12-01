# SmallSteps

Trabalho de Conclusão de Curso do curso de TADS da Universidade Federal do Paraná.

| Nome                       | GRR         |
|----------------------------|-------------|
| DIOGO HIROSHI INOUE        | GRR20230952 |
| VITOR HIGEN MARÉS DE SOUZA | GRR20230937 |

Aplicativo mobile (React Native / Expo) com backend em Spring Boot e banco de dados PostgreSQL — 

## Pré-requisitos

- **Backend (com Docker ):** [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- **Backend (sem Docker):** Java 17 e PostgreSQL 16
- **Frontend:** [Node.js](https://nodejs.org/) (LTS) e aplicativo **Expo Go** no celular (ou emulador Android/iOS / navegador)

---

## 1. Rodar o Backend

### Opção A — Docker

```bash
cd backend/backend
docker compose up --build
```

Sobe o PostgreSQL (porta `5432`) e a API Spring Boot em `http://localhost:8080`, já populada com dados de exemplo (`data.sql`).

> Para encerrar os containers: `docker compose down`

### Opção B — Localmente (sem Docker)

1. Crie um banco chamado `smallsteps` no PostgreSQL.
2. Crie o arquivo `backend/backend/backend.env` com as credenciais do banco:

```properties
LOCAL_DB_URL=jdbc:postgresql://localhost:5432/smallsteps
DB_USERNAME=postgres
DB_PASSWORD=admin
```

3. Inicie a aplicação:

```bash
cd backend/backend
./mvnw spring-boot:run        # Linux / macOS
.\mvnw.cmd spring-boot:run    # Windows
```

---

## 2. Rodar o Frontend (App)

Em outro terminal:

```bash
cd SmallSteps
npm install
npx expo start
```

No menu do Expo, escolha como abrir:
- **Celular físico:** escaneie o QR Code com o **Expo Go** (mesma rede Wi-Fi do computador)
- **Emulador Android:** pressione `a`
- **Simulador iOS:** pressione `i`

> **URL da API:** detectada automaticamente (`localhost:8080` na web, IP da máquina no Expo Go e `10.0.2.2:8080` no emulador Android). Para forçar outro endereço, defina `EXPO_PUBLIC_API_URL=http://<SEU_IP>:8080` antes de iniciar o Expo.

---

## Conta de teste

Ao iniciar o backend, o banco é recriado e populado automaticamente com usuários de exemplo:

- **E-mail:** `ana.souza@email.com`
- **Senha:** `12345678` *(mesma senha para todos os usuários de teste em `data.sql`)*
