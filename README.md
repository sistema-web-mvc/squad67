# IF Agora

**Avisos do campus em um só lugar.** Aula cancelada, sala trocada, atraso e comunicados ficam numa página só, em vez de se perderem em grupos de WhatsApp.

Sistema web feito pela equipe **Squad 67** no IFTM.

> Projeto acadêmico. Não é um canal oficial do instituto. Pessoas, e-mails e horários dos dados de exemplo são fictícios.

| | |
| --- | --- |
| **Acesse online** | https://squad67.onrender.com |
| **Versão** | `v1.0` (entrega final) |
| **Equipe** | Henrick Bertoldo, Marcelo Moraes, João Victor, Felipe Fonseca |

![Lista de avisos](docs/capturas/lista.png)

---

## Sumário

- [Funcionalidades](#funcionalidades)
- [Como executar](#como-executar)
- [Configuração](#configuração)
- [Rotas](#rotas)
- [Arquitetura](#arquitetura)
- [Capturas de tela](#capturas-de-tela)
- [Limitações conhecidas](#limitações-conhecidas)
- [Documentação](#documentação)

---

## Funcionalidades

**Mural de avisos**
- Mostra só os avisos **vigentes**: ativos e que ainda não passaram da validade.
- **Busca** por palavra no título ou na descrição.
- **Filtro** por tipo: Aula cancelada, Sala trocada, Aula vaga, Atraso, Comunicado.
- **Ordenação** por mais recentes, título ou validade mais próxima.

**Cadastro**
- Cria, edita e exclui avisos. A exclusão pede confirmação.
- Um aviso pode valer para o campus inteiro ou para uma turma, e pode indicar o local (sala, laboratório…).

**Validação e regras de negócio** (feitas no servidor, com a mensagem ao lado do campo)
- Campos obrigatórios e tamanhos máximos (título até 150, descrição até 1000 caracteres).
- A validade, se informada, precisa ser uma data futura.
- Campus, turma, local e autor precisam existir e combinar entre si (a turma e o local precisam ser do campus escolhido).
- Só professores, servidores e administradores podem ser autores de avisos.
- **Não aceita dois avisos vigentes com o mesmo título, campus e tipo** (o título é comparado sem diferenciar maiúsculas de minúsculas).

**Experiência de uso**
- Páginas de erro amigáveis: 404 para aviso inexistente, página genérica para 400 e 500.
- Layout responsivo com Bootstrap 5.
- Acessibilidade: link "Pular para o conteúdo", rótulos em todos os campos, tema claro ou escuro conforme a preferência do aparelho.

## Tecnologias

| Área | Uso |
| --- | --- |
| Linguagem | Java 21 |
| Framework | Spring Boot 4 (Spring MVC) |
| Telas | Thymeleaf + Bootstrap 5 |
| Banco | H2, acessado com Spring JDBC (`JdbcTemplate`) e SQL parametrizado |
| Validação | Bean Validation (Jakarta) |
| Build | Maven (wrapper incluído) |
| Implantação | Dockerfile em dois estágios |

## Como executar

### Pré-requisito

**JDK 21** instalado (só o JRE não basta) e a variável `JAVA_HOME` apontando para ele. Não é preciso instalar o Maven: o projeto traz o `mvnw`.

### Rodar em modo de desenvolvimento

```bash
git clone <URL-DO-REPOSITORIO>
cd <pasta-do-repositorio>

./mvnw spring-boot:run        # Linux/macOS
.\mvnw spring-boot:run        # Windows (PowerShell)
```

Abra <http://localhost:8080/avisos>. O banco sobe em memória já com dados de exemplo.

Para ver as tabelas, use o console do H2 em <http://localhost:8080/h2-console>:

| Campo | Valor |
| --- | --- |
| JDBC URL | `jdbc:h2:mem:ifagora` |
| Usuário | `sa` |
| Senha | (vazia) |

### Gerar e rodar o `.jar`

```bash
./mvnw clean package
java -jar target/sistema-web-mvc-0.0.1-SNAPSHOT.jar
```

### Rodar com Docker

```bash
docker build -t if-agora .
docker run -p 8080:8080 if-agora
```

A imagem já usa o perfil de produção (`prod`), então o console do H2 fica desligado.

### Testes

```bash
./mvnw test
```

## Configuração

Tudo é configurável por variáveis de ambiente. Sem nenhuma delas, o sistema roda com os valores padrão.

| Variável | Padrão | Para que serve |
| --- | --- | --- |
| `PORT` | `8080` | Porta do servidor |
| `DB_URL` | `jdbc:h2:mem:ifagora;DB_CLOSE_DELAY=-1` | Endereço do banco |
| `DB_USER` | `sa` | Usuário do banco |
| `DB_PASSWORD` | (vazio) | Senha do banco |
| `SQL_INIT_MODE` | `always` | `always` recria tabelas e dados de exemplo a cada início; `never` não mexe no banco |
| `H2_CONSOLE` | `true` | Liga ou desliga o `/h2-console` |
| `SPRING_PROFILES_ACTIVE` | (nenhum) | Use `prod` em produção |

O perfil **`prod`** desliga o console do H2, esconde detalhes técnicos nas páginas de erro e deixa os logs mais enxutos.

> **Atenção:** o `schema.sql` apaga e recria as tabelas. Se usar um banco em arquivo (`jdbc:h2:file:./data/ifagora`), rode a primeira vez com `SQL_INIT_MODE=always` e depois troque para `never`, senão os dados somem a cada reinício.

## Rotas

| Método | Caminho | O que faz |
| --- | --- | --- |
| GET | `/avisos` | Lista os avisos vigentes. Aceita `?q=`, `?tipo=` e `?ordem=recentes\|titulo\|expiracao` |
| GET | `/avisos/{id}` | Detalhe de um aviso |
| GET | `/avisos/novo` | Formulário de novo aviso |
| POST | `/avisos` | Grava um novo aviso |
| GET | `/avisos/{id}/editar` | Formulário de edição |
| POST | `/avisos/{id}/editar` | Grava a edição |
| POST | `/avisos/{id}/excluir` | Exclui o aviso |

Depois de gravar, editar ou excluir, o sistema redireciona para outra página (padrão Post/Redirect/Get). Assim, apertar F5 não envia o formulário de novo.

## Arquitetura

```
Navegador ──▶ Controller ──▶ Service ──▶ Repository ──▶ Banco H2
              (HTTP e telas)  (regras)    (SQL com ?)
```

| Camada | Pacote | Responsabilidade |
| --- | --- | --- |
| Controller | `controller` | Recebe a requisição, chama o service e escolhe a página. Inclui o `GlobalExceptionHandler`, que transforma erros em páginas amigáveis |
| Service | `service` | Regras de negócio: duplicidade, referências válidas, aviso inexistente (404) |
| Repository | `repository` | Só SQL, sempre com parâmetros `?` (protege contra SQL injection) |
| Model | `model` | `Aviso`, `AvisoForm`, `TipoAviso` e `Opcao` |
| Exception | `exception` | Exceções de negócio: `RecursoNaoEncontradoException` e `RegraDeNegocioException` |

### Estrutura de pastas

```
src/main/
├── java/com/squad67/sistema_web_mvc/
│   ├── controller/     AvisoController, GlobalExceptionHandler
│   ├── service/        AvisoService
│   ├── repository/     AvisoRepository, ReferenciaRepository
│   ├── model/          Aviso, AvisoForm, TipoAviso, Opcao
│   └── exception/      exceções de negócio
└── resources/
    ├── schema.sql      criação das tabelas
    ├── data.sql        dados de exemplo
    ├── templates/      páginas Thymeleaf (avisos, erros, layout)
    └── static/         CSS e JS
```

O modelo do banco já prevê funções futuras (notificações, confirmação de aviso, relatos de acessibilidade, horários e cardápio). As tabelas existem, mas ainda não têm telas. Detalhes em [docs/MODELAGEM.md](docs/MODELAGEM.md).

## Capturas de tela

| Lista com busca | Formulário com erros de validação |
| --- | --- |
| ![Lista de avisos](docs/capturas/lista.png) | ![Formulário com erros](docs/capturas/form-erros.png) |

| Detalhe do aviso | Página 404 |
| --- | --- |
| ![Detalhe do aviso](docs/capturas/detalhe.png) | ![Página 404](docs/capturas/404.png) |

## Limitações conhecidas

- **Não há login.** Qualquer pessoa com acesso ao sistema pode criar, editar e excluir avisos. O autor é escolhido numa lista.
- **Os dados somem ao reiniciar** quando o banco está em memória (o padrão). Para guardar dados de verdade, use H2 em arquivo com disco persistente ou um banco externo como PostgreSQL.
- "Tempo real" significa que a lista mostra o estado atual ao abrir ou recarregar a página. Ainda não há notificação automática.

## Documentação

| Arquivo | Conteúdo |
| --- | --- |
| [docs/MODELAGEM.md](docs/MODELAGEM.md) | Modelo do banco de dados |
| [docs/IMPLANTACAO.md](docs/IMPLANTACAO.md) | Passo a passo para colocar online |
| [docs/ROTEIRO-APRESENTACAO.md](docs/ROTEIRO-APRESENTACAO.md) | Roteiro da apresentação |
| [docs/REVISAO-CRUZADA.md](docs/REVISAO-CRUZADA.md) | Checklist de revisão de código cruzada |
| [docs/ENTREGA-FINAL.md](docs/ENTREGA-FINAL.md) | Checklist da entrega final |
