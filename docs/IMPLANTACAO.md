# IF Agora: implantação (produção)

A plataforma é a definida pelo professor. O caminho é o mesmo na maioria delas:
**gerar o `.jar` (ou usar o `Dockerfile`), definir variáveis de ambiente e abrir a porta que a plataforma fornece.**

## Passo a passo

1. Suba o código para o GitHub (branch `main` atualizada).
2. Na plataforma, crie um serviço web a partir do repositório.
   - Com **Dockerfile**: a plataforma detecta o arquivo na raiz e faz o build sozinha.
   - Sem Docker: comando de build `./mvnw clean package -DskipTests`; comando de início `java -jar target/sistema-web-mvc-0.0.1-SNAPSHOT.jar`. Java 21.
3. Configure as variáveis de ambiente:

| Variável | Valor em produção |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `PORT` | a plataforma costuma definir sozinha |
| `DB_URL` | veja "H2: memória ou arquivo" abaixo |
| `SQL_INIT_MODE` | `always` (memória) ou `never` (arquivo, depois da 1ª execução) |

4. Abra o link gerado e confira `/avisos`. Anote o link no README.

## Desenvolvimento x produção

| | Desenvolvimento | Produção |
| --- | --- | --- |
| Perfil | padrão | `prod` |
| Console do H2 (`/h2-console`) | ligado | **desligado** |
| Erros | detalhes úteis para quem programa | página amigável, sem stack trace |
| Logs | mais detalhados | só o essencial (INFO/WARN) |
| Configuração | valores padrão do arquivo | variáveis de ambiente |

## H2: memória x arquivo

- **Memória** (`jdbc:h2:mem:ifagora;DB_CLOSE_DELAY=-1`, o padrão): rápido e simples. **Tudo some quando o app reinicia**, e o `data.sql` recria os dados de exemplo. Serve para demonstração.
- **Arquivo** (`jdbc:h2:file:./data/ifagora`): os dados ficam em disco e sobrevivem a reinícios, **desde que a plataforma tenha disco persistente** (muitas, no plano gratuito, apagam o disco a cada deploy).
  - Cuidado: o `schema.sql` começa com `DROP TABLE IF EXISTS`. Com `SQL_INIT_MODE=always`, os dados são apagados a cada início. Rode uma vez com `always` para criar tudo e depois mude para `never`.
- Para dados que não podem se perder de verdade, o próximo passo seria um banco externo (PostgreSQL), trocando só o driver e o `DB_URL`.

## Console do H2 em produção

Fica desligado pelo perfil `prod` (`spring.h2.console.enabled=false`). Quem acessa `/h2-console` recebe 404. Ligado na internet, qualquer pessoa poderia ler e apagar o banco.

## Lendo os logs

- Na plataforma: aba **Logs** do serviço.
- Rodando o `.jar` local: o log sai no terminal. Para salvar: `java -jar app.jar > app.log 2>&1`.
- Procure por `ERROR`, por `Started SistemaWebMvcApplication` (subiu bem) e por `Tomcat started on port` (porta em uso).
- Erro comum: `Port already in use` (outra execução aberta) e `Unable to determine Dialect`/falha de `DB_URL` (variável errada).
