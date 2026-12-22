# Dragon Block C - Port 1.15.2 (Etapa 7: voo, cenas, saga, racas e destruicao)
Mod unico. Original: JinRyuu (Dragon Block C, JRMCore, JBRA). Port para Minecraft 1.15.2 em portugues.

> **Ainda nao compilado com o Forge nem testado em jogo.** O codigo inteiro passa no `javac` contra substitutos das classes do Minecraft escritos a mao; a primeira compilacao de verdade e a do GitHub Actions.

## Teclas (mudaram na etapa 7)
| Tecla | Acao |
|---|---|
| F | Voar / parar (10 pontos de atributo) |
| Correr (Ctrl) voando | Voo rapido |
| R | Dash; de novo em seguida = dash duplo; logo apos apanhar = aparece atras do atacante |
| Botao direito, maos vazias | Bloquear; no momento exato, anula o golpe |
| Z | Travar a mira |
| C | Carregar ki |
| X / V | Disparar / trocar tecnica |
| G / B | Subir / descer transformacao |
| H | Habilidade da raca |
| J | Diario da saga |
| Setas cima/baixo | Liberacao de poder |
| P | Personagem |

Quem ja jogou uma etapa anterior mantem as teclas antigas em `options.txt`: use "Redefinir" nos Controles.

## Novo na etapa 7
- **Movimento:** voo com inercia, dash, esquiva, bloqueio, sequencia de 4 golpes com arremesso (dash em seguida persegue o alvo), corrida mais rapida com Destreza, poses proprias. Mesma dinamica do Dragon Mine Z, com codigo escrito do zero (o DMZ e GPLv3; nada foi copiado).
- **Cena na primeira transformacao** de cada uma das 25 formas: camera, falas, tremor, clarao. Segurar Espaco pula.
- **Racas:** 10 formas novas, 1 dom passivo e 1 habilidade ativa por raca, 8 tecnicas exclusivas, maestria (menos gasto de ki com o uso).
- **Saga:** 38 capitulos da historia original + Caminho da Raca (4 capitulos para cada raca). Capitulos de transformacao valem para qualquer raca.
- **NPCs:** 277 com o modelo original extraido do mod (`/dbc npc <nome>`), inclusive Raditz, Vegeta, Freeza, Cell e Buu.
- **Destruicao:** crateras, tuneis e cortes conforme o poder. Bau e outros blocos com inventario, obsidiana e esferas aguentam. Config: `config/dragonblockc-common.toml`.
- **Imersao:** numeros de dano, tremor, musica de luta, ceu escuro com o dragao, titulos e legendas.
- **Namekusei:** aldeias, casa do Patriarca (aumenta os atributos uma vez) e nave do Freeza. So em terreno ainda nao gerado.
- **Desejos:** guardar uma vida, cores originais, mais poder (Porunga).
- **Balanceamento:** Kaioken caiu de x1,8 para x1,35 (era mais forte que o Super Saiyajin, agora x1,7).

### Limitacoes da etapa 7
- Em primeira pessoa o braco ainda mostra a skin normal. Sem corpo feminino e sem editor de cabelo mecha a mecha.
- Sem Outro Mundo, Sala do Tempo, Oozaru, fusao, dinossauros e musgo. Os capitulos da saga que usavam esses lugares foram adaptados.
- Formas maiores mudam so o desenho, nao a caixa de colisao.

## Novo na etapa 6
- **Criacao de personagem:** abre sozinha na primeira entrada; depois, tecla **P**. Raca, penteado, rosto, cores e cauda, com previa. A raca so e escolhida uma vez (administradores podem trocar).
- **Visual do JBRA:** corpo e rosto por raca, 11 penteados com versoes SSJ/SSJ2/SSJ3, cauda saiyajin (solta ou enrolada), antenas, chifres e cauda arcosiana, aura. Geometria extraida dos modelos originais. Da para manter a propria skin ("Corpo: sua skin").
- **Namekusei:** dimensao com ilhas, mar verde, arvores Ajisa, Warenai e dia perpetuo. Viagem pela **Nave Espacial** (segurar o botao direito por 3 s) ou `/dbc viajar` (admin). As esferas de Namekusei se espalham na primeira visita e voltam para la depois do Porunga.
  Nascem namekuseijins (pacificos) e soldados (atacam).
- **Nuvem Voadora / Nuvem Negra:** use o item para montar; anda para onde voce olha; Shift desce; bater nela devolve o item.
- **8 tecnicas de ki:** **V** troca, **X** dispara. Rajada, Dodonpa (30 pontos de atributo), Kamehameha (50), Galick Ho (60), Kienzan (100), Chuva de Ki (120), Makankosappo (150) e Genki Dama (800). Sons originais.

### Limitacoes conhecidas da etapa 6
- Em primeira pessoa o braco ainda mostra a skin normal. Roupas e armaduras seguem o modelo padrao.
- Sem corpo feminino e sem o editor de cabelo mecha a mecha do JBRA.
- A Nuvem Voadora original exige coracao puro; aqui qualquer um monta.

## Etapa 5
- **Invocar o dragao:** coloque as 7 esferas do mesmo tipo a ate 4 blocos umas das outras e clique em uma com a **mao vazia**. Esferas da Terra chamam **Shenron** (1 desejo); as de Namekusei chamam **Porunga** (3 desejos). Modelos, texturas e sons originais.
- **Pedido:** clique direito no dragao abre a tela de desejos. So quem invocou pode pedir; ele espera 5 minutos.
- **Desejos (itens e quantidades do original):** 3 diamantes, 3 chips tier 1, 5 cristais de Warenai, 3 Sementes dos Deuses, 1 fragmento de Katchin, 5 essencias de Janemba, clava pequena, cor da aura; Bastao Magico (so Shenron); Lanca Maligna (so Porunga).
- **Depois do desejo:** as esferas viram pedra, se espalham num raio de 1000 blocos e voltam a brilhar apos 1 dia do jogo. O Radar ignora as de pedra.
- **Mundo novo:** as 7 Esferas da Terra sao espalhadas sozinhas na primeira entrada (raio de 1000 do ponto de origem). Pode travar alguns segundos enquanto gera os chunks.
- `/dbc esferas espalhar_namek [raio]` (admin), enquanto Namekusei nao existe.
- **Corrigido da etapa 4:** pacote errado de `FMLJavaModLoadingContext`, retorno de `onBlockActivated` na Vagem de Cura, repositorio Maven antigo e acoes do GitHub desativadas.

## Desejos originais que faltam
Reviver outro jogador (depende do Outro Mundo) e jovem/crianca/velho (dependem do mod Years C).

## O que ja funciona (codigo)
- **Core (JRMCore):** 6 racas, 6 atributos (forca, destreza, constituicao, vontade, mente, espirito) SEM LIMITE de pontos, TP, ki, liberacao de poder.
  Comandos: `/jrmc status`, `/jrmc raca <raca>`, `/jrmc melhorar <atributo> <qtd>`, `/jrmc tp dar <qtd>` (admin).
  TP ganho ao derrotar mobs. Formulas aproximadas.
- **Cliente (JBRA-Client):** HUD (barra de ki, liberacao, TP, raca) e teclas (tabela no inicio).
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
- Outras dimensoes (Reino Nulo, Vegeta, Outro Mundo, Sala do Tempo), missoes secundarias.
- Conjuntos de roupa sem icone original: vanity_d_0..7, zfighter3.

## Compilar
GitHub: suba a pasta > Actions > "Compilar mod" > Run workflow > baixe o .jar em Artifacts.

## Licenca / creditos
Conteudo original de JinRyuu (veja `LICENSES/`). A licenca exige permissao ESCRITA do autor para modificacao e redistribuicao: guarde a autorizacao dele (print/e-mail) cobrindo DBC, JRMCore e JBRA. Nao publique sem isso.
Valores de balanceamento, receitas e formulas sao aproximados.
