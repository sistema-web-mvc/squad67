# Checklist da entrega final (EAD até 09/12)

1. Aplicar as correções apontadas na revisão cruzada.
2. Conferir o README: link online preenchido, prints reais em `docs/capturas/`, nomes da equipe.
3. Atualizar a `main`:

```powershell
git checkout main
git pull
```

4. Criar a **tag v1.0** e enviar:

```powershell
git tag -a v1.0 -m "IF Agora v1.0 - entrega final"
git push origin v1.0
```

5. Conferir no GitHub: aba **Releases/Tags** mostra `v1.0`.
6. Se precisar corrigir algo depois da tag: faça o commit, apague e recrie a tag.

```powershell
git tag -d v1.0
git push origin :refs/tags/v1.0
git tag -a v1.0 -m "IF Agora v1.0"
git push origin v1.0
```

7. Entregar no EAD: link do repositório, link online, roteiro (`docs/ROTEIRO-APRESENTACAO.md`).
