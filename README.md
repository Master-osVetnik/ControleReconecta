# Controle Extras

Mod para Minecraft Forge 1.20.1 com alguns extras para quem joga com controle pelo [Controllable](https://github.com/MrCrayfish/Controllable):

- **Reconexão:** um controle que caiu e voltou (Bluetooth ou cabo) é reconhecido de novo, sem reiniciar o jogo.
- **Duplicar item no criativo:** um botão do controle faz o que o clique do meio do mouse faz no inventário.

- **Menus dos mods:** o analógico direito vale como a rodinha do mouse e escolhe o foco na roda do Thaumcraft.
- **Dragão e Happy Ghast:** montado, A sobe e B desce.
- **ReMorphed:** com uma tela aberta, o botão ligado ao menu dele não abre mais o menu por cima.

O arquivo e o id do mod continuam como `ControleReconecta` e `controlereconecta`.

## Reconexão

O Controllable só procura controles enquanto há um em uso. Quando ele cai, a busca para, e o controle só volta a ser visto ao reiniciar o jogo ([issue 498](https://github.com/MrCrayfish/Controllable/issues/498)). Este mod:

- Continua procurando o controle que caiu e o seleciona quando ele volta.
- Se houver mais de um, prefere o que estava em uso.
- Solta os botões que estavam apertados na hora da queda.

Se o Controllable já tiver passado para outro controle, esse outro continua em uso. Se você desativou o controle no menu, ele não é reativado.

A reconexão só age depois que um controle em uso cai. Se o jogo for aberto com o controle desligado, nada muda: ainda é preciso ligá-lo antes de abrir o jogo.

## Duplicar item no criativo

Com o cursor sobre um item, aperte o **analógico direito** (R3): uma pilha cheia da cópia vai para o cursor, com nome e encantamentos.

- Funciona no inventário, nas abas do criativo e em baús e outros recipientes.
- Com um item no cursor, segurar o botão e passar por espaços vazios deixa uma pilha em cada um.
- Só age no modo criativo e com um inventário aberto.
- Para trocar o botão, use as configurações do Controllable: aba dos botões, categoria Inventário, "Duplicar item (criativo)".
- A dica do botão aparece no canto direito da tela, conforme a opção de dicas do Controllable.

O mod só envia à tela um clique do meio; quem duplica é o próprio Minecraft. Funciona mesmo que a tecla "Selecionar bloco" tenha sido trocada. Outros mods que usam o clique do meio nos inventários também respondem ao botão. Com o Inventory Sorter, por exemplo, o clique do meio num baú organiza os itens em vez de duplicar, também com o mouse; para duplicar no baú, troque a tecla dele nas opções de controles do jogo.

## Dragão e Happy Ghast

O dragão do Ice and Fire e o Happy Ghast olham a tecla de pular, e o Controllable pula sem apertá-la. Montado num deles, o botão de pular também aperta a tecla.

- **Subir:** o botão de pular do Controllable (A).
- **Descer no Happy Ghast:** B, sem configurar nada. Não ligue um botão do controle à tecla "descer" desse mod: apertada fora de um mundo, ela fecha o jogo.
- **Descer no dragão:** ligue "Descer" do Ice and Fire a um botão, nas configurações do Controllable.
- A pé, na água, no barco, no cavalo e no unicórnio nada muda. Sem esses mods, nada acontece.

## Requisitos

| Mod | Versão testada |
|---|---|
| Forge | 1.20.1-47.4.28 |
| Controllable (requer Framework) | 0.21.9 |

Só precisa ser instalado por quem joga com controle; o servidor não precisa dele. No Controllable, `inputLibrary` deve estar em `SDL2`, que é o padrão.

## Compilar

Requer Java 17. Coloque em `libs/` os mods abaixo, baixados das páginas oficiais, com estes nomes:

- `controllable-0.21.9.jar`
- `framework-0.8.0.jar`
- `controllable-sdl-2.30.12-1.1.0.jar`, que está dentro do jar do Controllable, em `META-INF/jarjar/`

Depois rode `./gradlew build`. O mod sai em `build/libs/`.

## Licença

[PolyForm Noncommercial 1.0.0](LICENSE.md). Em resumo:

- **Pode:** usar, modificar e compartilhar, com ou sem mudanças, para fins não comerciais.
- **Não pode:** vender ou usar comercialmente.
- **Ao compartilhar:** inclua a licença e o aviso de copyright (`Required Notice`).

O resumo é só um guia; o que vale é o texto da licença.

Criado por [Master-osVetnik](https://github.com/Master-osVetnik), com o auxílio do Claude Code. Projeto não oficial, sem vínculo com o autor do Controllable.
