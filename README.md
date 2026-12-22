# Dragon Block C - Port 1.15.2 (Etapa 4: DBC + JRMCore + JBRA-Client integrados)
Mod unico. Original: JinRyuu (Dragon Block C, JRMCore, JBRA). Port para Minecraft 1.15.2 em portugues.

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
- Dimensoes (Namekusei, Reino Nulo), ~158 NPCs com modelo proprio (skins 128x64: Dragao, Porunga, Nimbus, chefes), Nuvem Voadora montavel, pedido de desejos (Shenron), GUI de criacao de personagem, mais tecnicas de ki.
- Conjuntos de roupa sem icone original: vanity_d_0..7, zfighter3.

## Compilar
GitHub: suba a pasta > Actions > "Compilar mod" > Run workflow > baixe o .jar em Artifacts.

## Licenca / creditos
Conteudo original de JinRyuu (veja `LICENSES/`). A licenca exige permissao ESCRITA do autor para modificacao e redistribuicao: guarde a autorizacao dele (print/e-mail) cobrindo DBC, JRMCore e JBRA. Nao publique sem isso.
Valores de balanceamento, receitas e formulas sao aproximados.
