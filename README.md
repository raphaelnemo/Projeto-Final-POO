# Sistema de Agendamento Flexível de Aulas e Oficinas

Projeto Prático Final da disciplina de **Programação Orientada a Objetos (POO)** — **Grupo 04**.

O sistema conecta **Proprietários** (que disponibilizam espaços físicos ociosos), **Instrutores** (que alugam espaços para ministrar aulas/oficinas pontuais) e **Alunos** (que se inscrevem nas aulas), desenvolvido em **Java 21**, **JavaFX (FXML)** e **JDBC (MySQL)** seguindo estritamente o padrão arquitetural **MVC + DAO**.

---

## Guias Individuais por Integrante (PDF)

Para que cada integrante da equipe se localize rapidamente nos pacotes, classes, arquivos e requisitos do edital, consulte os guias em PDF disponíveis em [`docs/guias-integrantes/`](docs/guias-integrantes/):

O diagrama de classes UML revisado e adotado como versão definitiva está em [`docs/UML_Grupo04.pdf`](docs/UML_Grupo04.pdf).

| Integrante | Frente Principal | Guia em PDF | Branch Sugerida |
| :--- | :--- | :--- | :--- |
| **1. Daniel** | Banco de Dados, Scripts SQL (`schema.sql` / `seed.sql`), MER/DER e `ConnectionFactory` | [01-Guia-Daniel-Banco-de-Dados-e-MER.pdf](docs/guias-integrantes/01-Guia-Daniel-Banco-de-Dados-e-MER.pdf) | `feature/database` |
| **2. Raphael** | Arquitetura Core, Camada `model`, Pacote `exception` e Diagrama de Classes (UML) | [02-Guia-Raphael-Arquitetura-Model-e-UML.pdf](docs/guias-integrantes/02-Guia-Raphael-Arquitetura-Model-e-UML.pdf) | `feature/model` |
| **3. Beatriz** | Camada `dao` (Interfaces + Implementações JDBC), Inversão de Dependência e Coleções | [03-Guia-Beatriz-Camada-DAO-JDBC-e-Colecoes.pdf](docs/guias-integrantes/03-Guia-Beatriz-Camada-DAO-JDBC-e-Colecoes.pdf) | `feature/dao` |
| **4. Dudu (Eduardo)** | Interface Gráfica em JavaFX (`src/main/resources/view/*.fxml`) e Estilização CSS | [04-Guia-Dudu-Eduardo-Views-JavaFX-FXML-e-CSS.pdf](docs/guias-integrantes/04-Guia-Dudu-Eduardo-Views-JavaFX-FXML-e-CSS.pdf) | `feature/views` |
| **5. Guilherme** | Camada `controller`, Validação de Entrada, Captura de Exceções (`Alert`) e Testes | [05-Guia-Guilherme-Controllers-Validacoes-e-Integracao.pdf](docs/guias-integrantes/05-Guia-Guilherme-Controllers-Validacoes-e-Integracao.pdf) | `feature/controllers` |

---

## Estrutura de Diretórios do Projeto

```text
├── docs/
│   └── guias-integrantes/              # PDFs de localização individual para cada integrante
├── src/main/
│   ├── java/br/edu/ifsudestemg/agendamento/
│   │   ├── App.java                    # Classe principal JavaFX (carrega MainView.fxml)
│   │   ├── controller/                 # Controladores JavaFX (Guilherme)
│   │   ├── dao/                        # Interfaces DAO - Inversão de Dependência (Beatriz)
│   │   │   └── impl/                   # Implementações concretas JDBC (Beatriz)
│   │   ├── exception/                  # Exceções personalizadas de negócio (Raphael)
│   │   ├── model/                      # Entidades de domínio, Enums e Interfaces (Raphael)
│   │   └── util/                       # ConnectionFactory JDBC (Daniel)
│   └── resources/
│       ├── css/style.css               # Folha de estilo global das telas (Dudu)
│       ├── sql/schema.sql              # Script DDL das 4 tabelas (Daniel)
│       ├── sql/seed.sql                # Carga inicial de dados para apresentação (Daniel)
│       ├── view/*.fxml                 # 4 Telas FXML do sistema (Dudu)
│       └── db.properties.example       # Exemplo de configuração de credenciais
├── mvnw / mvnw.cmd                     # Maven Wrapper (dispensa instalação manual do Maven)
└── pom.xml                             # Configuração Maven (Java 21 + JavaFX + MySQL)
```

---

## Como Compilar e Executar

O projeto inclui o **Maven Wrapper** (`mvnw` / `mvnw.cmd`), funcionando em qualquer computador com **JDK 21**:

```powershell
# No Windows (PowerShell ou CMD):
.\mvnw.cmd clean javafx:run
```

```bash
# No Linux ou macOS:
./mvnw clean javafx:run
```
