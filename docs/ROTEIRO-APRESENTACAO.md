# Roteiro da apresentação (10 min + 5 min de perguntas)

| Tempo | Quem | O que falar / mostrar |
| --- | --- | --- |
| 0:00 a 1:00 | Pessoa 1 | O problema: avisos do campus se perdem em grupos. Nossa proposta: IF Agora |
| 1:00 a 4:30 | Pessoa 2 | **Demonstração online**: buscar um aviso, filtrar por tipo, criar um aviso, errar o formulário de propósito (validação), tentar duplicar (regra de negócio), abrir `/avisos/9999` (404) |
| 4:30 a 7:30 | Pessoa 3 | Arquitetura: Controller, Service, Repository, SQL com `?`, Bean Validation, POST-Redirect-GET |
| 7:30 a 9:00 | Pessoa 4 | Implantação: variáveis de ambiente, perfil `prod`, console H2 desligado, H2 memória x arquivo, logs |
| 9:00 a 10:00 | Pessoa 1 | Limitações e próximos passos |

## Antes de começar

- Abra o link online e deixe a aba pronta em `/avisos`. Tenha o app local aberto como reserva.
- Aviso novo que será criado: título que ainda não existe. Para o teste de duplicidade, use um título já existente.

## Perguntas que costumam cair (todos devem saber responder)

1. **Por que SQL com `?`?** Evita SQL injection: o valor vai separado do comando e nunca vira parte dele.
2. **Por que Controller, Service e Repository separados?** Cada camada muda por um motivo: tela, regra ou banco.
3. **Por que redirect depois do POST?** Para o F5 não reenviar o formulário e duplicar o aviso.
4. **Onde fica a validação?** Anotações no `AvisoForm` (formato) e Service (regras que dependem do banco, como duplicidade).
5. **O que acontece com os dados ao reiniciar?** Em memória, somem e o `data.sql` recria os de exemplo. Em arquivo, ficam, mas o `schema.sql` apaga tabelas: usar `SQL_INIT_MODE=never`.
6. **Por que desligar o console H2 em produção?** Daria acesso total ao banco a qualquer pessoa com o link.
7. **Como a busca trata `%` e `_`?** São escapados com `ESCAPE '\'`, valem como letras comuns.
8. **E a ordenação, já que `?` não funciona em `ORDER BY`?** Um enum com três opções fixas escolhe o trecho de SQL; o texto da URL nunca entra.
9. **O que faria a seguir?** Login e perfis, notificações push, PostgreSQL, testes automatizados.
