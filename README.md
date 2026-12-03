# SAR — Sistema Acadêmico Rural

Sistema de gestão acadêmica desenvolvido em Java para a disciplina de Modelagem e Programação Orientada a Objetos (UFRPE/UABJ — Engenharia da Computação, 2026.2). A aplicação gerencia o ciclo operacional de uma unidade educacional por meio de operações completas (CRUD) para alunos, professores, cursos, disciplinas, salas e matrículas, com persistência em banco de dados relacional, importação em lote via CSV e interface gráfica desktop.

---

## Stack Tecnológica e Requisitos

* **Linguagem:** Java (JDK 15+ recomendado; desenvolvido com Java 21 LTS)
* **Interface Gráfica:** Java Swing / Graphics2D (nativo do JDK)
* **Banco de Dados:** SQLite via driver JDBC (`sqlite-jdbc`)
* **Manipulação de Arquivos:** Leitura e importação de registros em CSV (UTF-8)

---

## Arquitetura e Estrutura de Diretórios

O projeto adota o padrão arquitetural em camadas aliado ao padrão DAO (*Data Access Object*), isolando as regras de negócio da camada de persistência:

```text
SAR/
├── bin/                    # Arquivos compilados (.class)
├── lib/
│   └── sqlite-jdbc.jar     # Driver JDBC para SQLite
└── src/
    ├── modelo/             # Entidades de domínio, relacionamentos e exceções customizadas
    ├── dao/                # Conexão com banco de dados, persistência (CRUD) e leitor CSV
    ├── app/                # Ponto de entrada via console (Main)
    └── VIEW/               # Telas, painéis e estilização da interface gráfica (Swing)
```

### Responsabilidade dos Pacotes

* **`modelo`:** Define as entidades do domínio (`Pessoa`, `Aluno`, `Professor`, `Curso`, `Disciplina`, `Sala`, `Matricula`, `Endereco`) e as exceções de regra de negócio (`ArquivoInvalidoException`, `MatriculaDuplicadaException`, `RegistroDuplicadoException`, `SalaSemCapacidadeException`).
* **`dao`:** Gerencia a conexão e inicialização automática do banco SQLite (`ConexaoSQLite`), executa consultas SQL parametrizadas (`AlunoDAO`, `ProfessorDAO`, `CursoDAO`, `DisciplinaDAO`, `SalaDAO`, `MatriculaDAO`) e realiza a validação e leitura de arquivos externos (`ImportadorCSV`).
* **`VIEW`:** Implementa a interface gráfica desktop (`TelaPrincipalSAR`, `EstiloSAR` e os painéis específicos de cada módulo: `PainelAlunos`, `PainelProfessores`, `PainelCursos`, `PainelDisciplinas`, `PainelSalas`, `PainelMatriculas`).
* **`app`:** Ponto de entrada secundário para execução e validação em console (`Main`).

---

## Modelagem do Domínio e Regras de Negócio

A modelagem orientada a objetos aplica pilares como herança, polimorfismo, encapsulamento, sobrecarga de métodos e o Princípio da Substituição de Liskov:

* **Herança e Polimorfismo (`Pessoa`, `Aluno`, `Professor`):** `Pessoa` é uma classe abstrata que centraliza atributos comuns (`id`, `nome`) e o método abstrato `getPapel()`, sobrescrito por `Aluno` e `Professor`.
* **Composição (`Aluno` e `Endereco`):** Um endereço pertence exclusivamente a um aluno; caso o aluno seja removido do sistema, seu endereço é excluído em conjunto.
* **Agregação (`Curso` e `Disciplina`):** Um curso agrega diversas disciplinas, mas estas possuem ciclo de vida independente e permanecem cadastradas mesmo que o curso seja excluído.
* **Associação (`Aluno` e `Disciplina` via `Matricula`):** Relacionamento muitos-para-muitos mediado pela classe associativa `Matricula`, responsável por armazenar o semestre letivo, as avaliações (`nota01` a `nota04`) e calcular a situação final do estudante (`calcularSituacao()`).

### Persistência e Importação em Lote (CSV)

* **Banco de Dados (`sar.db`):** Gerado automaticamente na primeira execução pela classe `ConexaoSQLite`, que habilita a integridade referencial (`PRAGMA foreign_keys = ON;`) e executa os scripts `CREATE TABLE IF NOT EXISTS`.
* **Layout do Arquivo CSV:** Para importação em lote de estudantes, o arquivo deve estar codificado em UTF-8 e seguir o cabeçalho abaixo:

```csv
Nome,Matricula,E-mail,Rua,Numero,Cidade,UF
```

### Tratamento de Exceções

| Exceção | Condição de Disparo |
| :--- | :--- |
| `MatriculaDuplicadaException` | Tentativa de matricular o mesmo aluno na mesma disciplina e semestre letivo. |
| `SalaSemCapacidadeException` | Disciplina sem sala atribuída, número de vagas superior à capacidade física da sala ou ausência de vagas disponíveis. |
| `RegistroDuplicadoException` | Cadastro ou edição utilizando matrícula de aluno, código de disciplina ou bloco/número de sala já existentes. |
| `ArquivoInvalidoException` | Caminho de arquivo CSV não informado, inexistente, vazio ou com erro de leitura/formatação. |

---

## Histórico de Entregas

O ciclo de desenvolvimento foi estruturado em quatro marcos incrementais versionados via tags no Git:

1. **Entrega 1 — Modelagem (`tag: entrega1` | 06/11/2026):** Levantamento de requisitos funcionais, diagrama de classes UML inicial, justificativa dos relacionamentos, layout do arquivo CSV e prototipação das interfaces.
2. **Entrega 2 — Núcleo do Domínio (`tag: entrega2` | 19/11/2026):** Implementação das classes de domínio, aplicação dos conceitos de OO, criação das exceções customizadas, refatoração do UML (inclusão de `nota02` a `nota04` em `Matricula`, `id` em `Sala` e vínculo direto entre `Aluno` e `Curso`) e validação em console.
3. **Entrega 3 — Persistência e Funcionalidades (`tag: entrega3` | 26/11/2026):** Organização arquitetural em camadas, integração com SQLite via JDBC, implementação completa dos DAOs, importador de CSV e desenvolvimento inicial das telas em Swing.
4. **Entrega 4 — Versão Final (`tag: entrega4` | 03/12/2026):** Integração completa entre interface gráfica e banco de dados, refinamento das consultas, tratamento de erros na interface e consolidação final do projeto.

---

## Guia de Compilação e Execução

### Pré-requisitos
* JDK 15 ou superior instalado e configurado nas variáveis de ambiente (`javac` e `java`).
* Arquivo `sqlite-jdbc.jar` presente no diretório `lib/` na raiz do projeto.

### Instruções

1. Clone o repositório e acesse o diretório raiz do projeto:
   ```bash
   git clone <url-do-repositorio>
   cd <nome-da-pasta-do-projeto>
   ```

2. Crie o diretório `bin` na raiz, caso ainda não exista:
   ```bash
   mkdir -p bin
   ```

3. Compile os pacotes apontando para o driver SQLite na pasta `lib/`:
   ```bash
   javac -encoding UTF-8 -d bin -cp "lib/*" src/modelo/*.java src/dao/*.java src/app/*.java src/VIEW/*.java
   ```

4. Execute a aplicação (o arquivo de banco `sar.db` será criado automaticamente na raiz na primeira inicialização):

   * **Windows:**
     ```bash
     java -cp "bin;lib/*" VIEW.TelaPrincipal
     ```

   * **Linux / macOS:**
     ```bash
     java -cp "bin:lib/*" VIEW.TelaPrincipal
     ```