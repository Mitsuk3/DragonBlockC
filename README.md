# Dragon Block C - Port 1.15.2 (Etapa 5: Shenron, Porunga e desejos)
Mod unico. Original: JinRyuu (Dragon Block C, JRMCore, JBRA). Port para Minecraft 1.15.2 em portugues.

> **Ainda nao compilado nem testado em jogo.** O codigo foi conferido contra o fonte do Forge 1.15.x e mods 1.15.2 reais, mas a primeira compilacao e a do GitHub Actions.

## Novo na etapa 5
- **Invocar o dragao:** coloque as 7 esferas do mesmo tipo a ate 4 blocos umas das outras e clique em uma com a **mao vazia**. Esferas da Terra chamam **Shenron** (1 desejo); as de Namekusei chamam **Porunga** (3 desejos). Modelos, texturas e sons originais.
- **Pedido:** clique direito no dragao abre a tela de desejos. So quem invocou pode pedir; ele espera 5 minutos.
- **Desejos (itens e quantidades do original):** 3 diamantes, 3 chips tier 1, 5 cristais de Warenai, 3 Sementes dos Deuses, 1 fragmento de Katchin, 5 essencias de Janemba, clava pequena, cor da aura; Bastao Magico (so Shenron); Lanca Maligna (so Porunga).
- **Depois do desejo:** as esferas viram pedra, se espalham num raio de 1000 blocos e voltam a brilhar apos 1 dia do jogo. O Radar ignora as de pedra.
- **Mundo novo:** as 7 Esferas da Terra sao espalhadas sozinhas na primeira entrada (raio de 1000 do ponto de origem). Pode travar alguns segundos enquanto gera os chunks.
- `/dbc esferas espalhar_namek [raio]` (admin), enquanto Namekusei nao existe.
- **Corrigido da etapa 4:** pacote errado de `FMLJavaModLoadingContext`, retorno de `onBlockActivated` na Vagem de Cura, repositorio Maven antigo e acoes do GitHub desativadas.

## Desejos originais que faltam
Reviver (3 variantes: o port ainda nao tem alem-vida), reiniciar cores da forma final arcosiana, e jovem/crianca/velho (dependem do mod Years C).

## O que ja funciona (codigo)
- **Core (JRMCore):** 6 racas, 6 atributos (forca, destreza, constituicao, vontade, mente, espirito) SEM LIMITE de pontos, TP, ki, liberacao de poder.
  Comandos: `/jrmc status`, `/jrmc raca <raca>`, `/jrmc melhorar <atributo> <qtd>`, `/jrmc tp dar <qtd>` (admin).
  TP ganho ao derrotar mobs. Formulas aproximadas.
- **Cliente (JBRA-Client):** HUD (barra de ki, liberacao, TP, raca) e teclas: **C** carregar ki (segurar), **R/V** liberacao +/-, **X** disparar ki.
- **Esferas do Dragao:** terra, Namekusei e versoes de pedra, 1 a 7 estrelas (28 itens). `/dbc esferas espalhar [raio]` (admin) espalha as 7.
- **Radar do Dragao:** clique direito mostra a esfera mais proxima (distancia e direcao, ate 1000 m).
- **Roupas e Gis:** 216 pecas (80 conjuntos) com texturas originais; 15 sao tingiveis com corante.
- **Formas de transformacao (15):** Kaioken, Super Saiyajin 1/2/3/Blue, Potencial Desbloqueado, Mistico, formas de Namekuseijin, Arcosiano (ate a Dourada) e Majin. Teclas **G** (subir) / **B** (reverter). Exigem pontos de atributo e consomem ki; aura colorida.
- **NPCs (142 lutadores):** `/dbc npc <nome>` (admin); neutros, revidam; matar da TP. Skins originais (so as de modelo padrao 64x64/64x32).
- **Vagem de Cura** (restaura vida, fome e ki; recarga de 30 s) e **Nuvem Amarela** (bloco).
- Etapas 1-2: blocos, minerios, ferramentas, armaduras, armas, Semente dos Deuses.

## Integrado como ASSETS (ainda sem codigo)
- `assets/jrmcore/`: texturas, sons e GUI do JRMCore; idiomas convertidos (`pt_br` a partir do pt_PT original, restante cai no ingles).
- Chaves de idioma antigas do DBC em `legacy.*`.

## Ainda NAO portado
- **JBRA (modelo de jogador):** cabelo, cauda, auras e modelo corporal customizados (o JBRA e uma API de render do jogador).
- Dimensoes (Namekusei, Reino Nulo), ~156 NPCs com modelo proprio (Nimbus, chefes), Nuvem Voadora montavel, GUI de criacao de personagem, mais tecnicas de ki.
- Conjuntos de roupa sem icone original: vanity_d_0..7, zfighter3.

## Compilar
GitHub: suba a pasta > Actions > "Compilar mod" > Run workflow > baixe o .jar em Artifacts.

## Licenca / creditos
Conteudo original de JinRyuu (veja `LICENSES/`). A licenca exige permissao ESCRITA do autor para modificacao e redistribuicao: guarde a autorizacao dele (print/e-mail) cobrindo DBC, JRMCore e JBRA. Nao publique sem isso.
Valores de balanceamento, receitas e formulas sao aproximados.
