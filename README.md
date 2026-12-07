# IF Agora

Sistema web de **avisos em tempo real do campus**, feito pela equipe **Squad 67** no IFTM.
Aula cancelada, sala trocada, atraso e comunicados chegam num só lugar, em vez de se perderem em grupos de WhatsApp.

> Projeto acadêmico. Não é um canal oficial do instituto. Dados de exemplo fictícios.

**Link online:** `COLE-AQUI-O-LINK-DA-IMPLANTACAO`

## O que o sistema faz

- Lista os avisos que ainda estão valendo, com **busca** por palavra, **filtro** por tipo e **ordenação**.
- **Cria, edita e exclui** avisos (exclusão com confirmação).
- **Valida** o formulário no servidor (campos obrigatórios, tamanhos, datas) e mostra o erro junto do campo.
- Regra de negócio: não permite dois avisos vigentes com o mesmo título para o mesmo campus e turma.
- Páginas de erro amigáveis (404, 400, 500).
- Layout responsivo (Bootstrap), com foco em acessibilidade: link "pular para o conteúdo", rótulos nos campos, tema claro/escuro.

## Tecnologias

Java 21, Spring Boot, Spring MVC, Thymeleaf, Spring JDBC (`JdbcTemplate`), Bean Validation, H2, Bootstrap 5, Maven.

## Arquitetura

```
Navegador -> Controller -> Service -> Repository -> Banco H2
             (HTTP)        (regras)   (SQL com ?)
```

| Camada | Pacote | Responsabilidade |
| --- | --- | --- |
| Controller | `controller` | Recebe a requisição, chama o service, escolhe a página |
| Service | `service` | Regras de negócio, 404, duplicidade |
| Repository | `repository` | Só SQL, sempre com parâmetros `?` |
| Model | `model` | `Aviso`, `AvisoForm`, enums |
| Exception | `exception` | Erros de negócio e `GlobalExceptionHandler` |

Modelagem do banco: [docs/MODELAGEM.md](docs/MODELAGEM.md).

## Como executar

Precisa de **JDK 21** (não só JRE) e `JAVA_HOME` configurado.

```powershell
git clone <URL-DO-REPOSITORIO>
cd Squad67
.\mvnw spring-boot:run
```

Abra <http://localhost:8080/avisos>. Para gerar e rodar o `.jar` e usar variáveis de ambiente, veja [docs/EXECUCAO.md](docs/EXECUCAO.md). Para implantar online, veja [docs/IMPLANTACAO.md](docs/IMPLANTACAO.md).

## Capturas de tela

Coloque os prints reais em `docs/capturas/` com estes nomes:

| Tela | Arquivo |
| --- | --- |
| Lista com busca | `docs/capturas/lista.png` |
| Formulário com erros de validação | `docs/capturas/form-erros.png` |
| Detalhe do aviso | `docs/capturas/detalhe.png` |
| Página 404 | `docs/capturas/404.png` |

![Lista de avisos](docs/capturas/lista.png)
![Formulário com erros](docs/capturas/form-erros.png)

## Equipe

Squad 67: `NOMES DOS INTEGRANTES`

## Versão

`v1.0`: entrega final.
