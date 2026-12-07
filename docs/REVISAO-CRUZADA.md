# Checklist de revisão de código cruzada

Use ao revisar o projeto de outra equipe (ou para revisar o nosso antes de entregar).

- [ ] O projeto compila e sobe com `.\mvnw spring-boot:run` seguindo só o README?
- [ ] Controller só trata HTTP; regra de negócio no Service; SQL só no Repository?
- [ ] Todo SQL usa `?` (nenhum valor concatenado no texto)?
- [ ] Formulários validam no servidor (`@Valid` + `BindingResult`) e mostram o erro no campo?
- [ ] POST termina em redirect (sem reenvio ao apertar F5)? Excluir é POST, nunca GET?
- [ ] Registro inexistente dá 404 com página amigável?
- [ ] Nenhuma senha, token ou URL de banco escrito no código? (usar variáveis de ambiente)
- [ ] Console do H2 desligado em produção?
- [ ] Nomes claros, sem código comentado e sem arquivos soltos (`target/`, `.idea/`) no Git?
- [ ] Textos acessíveis: `label` em todo campo, contraste, navegação por teclado?
