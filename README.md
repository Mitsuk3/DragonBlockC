# Dragon Block C - Port 1.15.2 (Etapa 9: criador de tecnicas, planeta Vegeta, Reino Nulo, Oozaru novo e status sem limite)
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
| N | Pedir / aceitar fusao, olhando para o parceiro |
| J | Diario da saga |
| Setas cima/baixo | Liberacao de poder |
| P | Personagem |
| K | Atributos: gastar TP e ver os numeros |
| U | Criar, editar e escolher tecnicas |

Quem ja jogou uma etapa anterior mantem as teclas antigas em `options.txt`: use "Redefinir" nos Controles.

## Novo na etapa 9
- **Criador de tecnicas** (U): ate 12 por jogador, com previa. 9 tipos (onda, bola, disco, laser, espiral, bola gigante, rajada, escudo, explosao do corpo), 12 jeitos de lancar (maos na cintura, duas maos, uma mao, dedo, acima da cabeca, testa, boca, olhos, peito, chute, bracos abertos, girando), 9 trajetos (reta, teleguiada, segue a mira, curva, ondulada, parafuso, bumerangue, cai do ceu, mina), 8 efeitos, 6 texturas, cor por fora e do nucleo, dano, velocidade, tamanho, explosao, preparo, alcance, 1 a 12 disparos, sons, grito no chat, atravessar alvos, quebrar blocos, andar enquanto carrega e surgir atras do alvo. Criar custa TP e tecnicas fortes pedem mais pontos de atributo.
- **Poderes em estilo classico:** cubos com textura de 16 pixels por bloco, feixe quadrado como o do sinalizador e animacao em passos. A carga cresce na mao antes do disparo. Poderes de donos diferentes que se encontram se chocam.
- **Pressao do ki:** acima de 1000 pontos de atributo somados, carregar ki (C) ou se transformar racha e arranca o chao em volta. Dez vezes mais pontos = 2,5 blocos a mais de raio. Diminuir a liberacao de poder (setas) diminui a cratera. Bau, obsidiana, esferas e construcoes unicas aguentam.
- **Status sem limite:** tela de atributos (K) com +1, +10, +100 e Max. Sairam os tetos de velocidade, voo, pulo, dano e o limite de 1024 de vida do proprio Minecraft; depois do ponto antigo o ganho continua, so que mais devagar. Com muita vida, os coracoes viram uma barra com numeros.
- **Oozaru novo:** modelo do addon enviado (classico, com armadura saiyajin se houver roupa no peito, dourado), com olhos que brilham no escuro, andar pesado e rugido.
- **Planeta Vegeta:** terra nua, mar vermelho, 10 G, saiyajins, Saibamen e bases. A Nave Espacial agora abre uma lista: Terra, Namekusei ou Vegeta.
- **Reino Nulo:** agache e fale com o **Whis** na Plataforma Celeste (X 83, Y 217, Z 58). Exposicao Zeno (5 rodadas) e Torneio do Poder (11 rodadas, ate o Jiren), abertos pelo apresentador. Quem cai do palco esta fora, inclusive os rivais. Arenas originais.
- **Gravidade:** aparelho de 0 a 1000 G (clique aumenta, agachado diminui, alcance de 8 blocos) e roupas com peso (100 kg = 1 G). Dentro do que o corpo aguenta rende TP; muito acima, esmaga. A tela K mostra quantos G voce suporta.
- **Desejos que faltavam:** reviver outro jogador, reviver todos (Porunga), crianca/jovem/adulto/velho (muda o tamanho e um pouco os atributos) e ir para outro planeta.
- **Scouters** funcionam: nome, poder de luta, vida e distancia de quem esta na mira. Nivel 1 le ate 9.000, nivel 2 ate 1 milhao.
- **Itens e blocos (133):** musgo medicinal e balde (abastece a Vagem de Cura), madeiras de cerejeira, mogno e bordo com ferramentas, muda de Ajisa, Katchin e Kachi-katchin, pedras coloridas, chips 2 e 3, semente de Saibaman, 5 discos de musica, ovos de dinossauro, roupas da Androide 21, macacoes de batalha, moletons, natal, aureolas e gi laranja de manga azul.
- **Receitas originais** de chips, scouters, armaduras de batalha, gis, tecidos, radar e nave (as duas ultimas mudaram).

Config (`dragonblockc-common.toml`): `pressaoDoKi`, `pressaoPontos` (1000), `pressaoRaioMaximo`.

### Limitacoes da etapa 9
- O motor do jogo aceita no maximo cerca de 8,5 blocos por tick no voo: a velocidade cresce sem teto ate ai.
- Mundo antigo: arvores e musgo so nascem em terreno novo.
- Nao portados: trono namekuseijin (bloco), padroes de pedra coloriveis e o liquido medicinal como fluido de balde no chao.
- No original os dinossauros nao tinham sons proprios; aqui tambem nao tem.
- Receitas dos pesos, do natal, das aureolas e da pedra de cerejeira sao minhas: o original nao trazia.

## Novo na etapa 8
- **Corpo feminino:** tronco e rostos originais do JBRA, em tres tamanhos (humano, saiyajin, meio-saiyajin e majin). Gis e armaduras acompanham.
- **Editor de cabelo** (P > "Editar cabelo"): 60 mechas com comprimento, largura, inclinacao, lado e curva; espelho, modelos prontos e codigo para copiar e colar. Arrepia sozinho no Super Saiyajin. Os codigos do JBRA original nao servem aqui.
- **Braco em primeira pessoa** com a pele da raca e da forma (mao vazia).
- **Outro Mundo:** quem morre acorda diante do Enma, com aureola. Volta depois de 2 minutos falando com ele, ou na hora se chegar ao Senhor Kaioh no fim do Caminho da Serpente (3.700 blocos). Kaioh treina uma vez por jogador. Embaixo das nuvens fica o inferno, com ogros; o ogro pacifico (ou morrer) leva de volta. Vivo, da para visitar falando agachado com o Kami.
- **Sala do Tempo:** porta na Plataforma Celeste (X 70, Y 217, Z 44). 10 minutos por visita, 1 dia do jogo de espera, TP enquanto treina e maestria mais rapida.
- **Construcoes originais:** Plataforma Celeste e Torre do Karin (perto de X 77, Z 42; suba voando), Casa do Mestre Kame, Casa do Goku e Arena do Cell na Terra; Nave do Freeza e Casa do Patriarca em Namekusei. As que nao tem lugar fixo aparecem conforme se explora. `/jrmc lugares` lista as ja encontradas.
- **Mestres:** Goku, Mestre Kame, Piccolo e Vegeta dao TP uma vez por dia; Karin da 2 Sementes dos Deuses.
- **Oozaru:** saiyajin de cauda solta que olha para a lua cheia, ou usa a tecnica Lua Falsa (120 pontos). Sem 600 pontos ou 15% de maestria, perde o controle. Com 800 pontos e SSJ ja usado, vira o dourado; dele, sob controle, G leva ao **SSJ4** (1500 pontos).
- **Fusao:** danca (8 min, pode falhar), Brincos Potara na mao (25 min) e fusao de namekuseijim com moradores de Namekusei (ate 3). Quem pediu controla; o outro assiste.
- **Dinossauros:** quatro especies com modelos originais, em planicie, savana, selva, montanha e taiga. Dao carne.

> **Mundo antigo:** a Torre do Karin sai do chao em X 68 a 86, Z 30 a 51, e a Plataforma Celeste ocupa X 25 a 129, Z -10 a 94 (acima de Y 168), mesmo em terreno ja gerado. Se houver algo seu ali, faca uma copia do mundo ou desligue `construcoes` na config antes de entrar.

Config (`dragonblockc-common.toml`, secao `mundo`): `outroMundo`, `esperaEnma`, `minutosSala`, `construcoes`.

### Limitacoes da etapa 8
- O corpo gigante do Oozaru e so desenho: a caixa de colisao continua a de um jogador.
- Fusao precisa de dois jogadores em servidor ou LAN.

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
- Os capitulos da saga que usavam Outro Mundo e Sala do Tempo seguem na versao adaptada.
- Formas maiores mudam so o desenho, nao a caixa de colisao.

## Novo na etapa 6
- **Criacao de personagem:** abre sozinha na primeira entrada; depois, tecla **P**. Raca, penteado, rosto, cores e cauda, com previa. A raca so e escolhida uma vez (administradores podem trocar).
- **Visual do JBRA:** corpo e rosto por raca, 11 penteados com versoes SSJ/SSJ2/SSJ3, cauda saiyajin (solta ou enrolada), antenas, chifres e cauda arcosiana, aura. Geometria extraida dos modelos originais. Da para manter a propria skin ("Corpo: sua skin").
- **Namekusei:** dimensao com ilhas, mar verde, arvores Ajisa, Warenai e dia perpetuo. Viagem pela **Nave Espacial** (segurar o botao direito por 3 s) ou `/dbc viajar` (admin). As esferas de Namekusei se espalham na primeira visita e voltam para la depois do Porunga.
  Nascem namekuseijins (pacificos) e soldados (atacam).
- **Nuvem Voadora / Nuvem Negra:** use o item para montar; anda para onde voce olha; Shift desce; bater nela devolve o item.
- **8 tecnicas de ki:** **V** troca, **X** dispara. Rajada, Dodonpa (30 pontos de atributo), Kamehameha (50), Galick Ho (60), Kienzan (100), Chuva de Ki (120), Makankosappo (150) e Genki Dama (800). Sons originais.

### Limitacoes conhecidas da etapa 6
- A Nuvem Voadora original exige coracao puro; aqui qualquer um monta.

## Etapa 5
- **Invocar o dragao:** coloque as 7 esferas do mesmo tipo a ate 4 blocos umas das outras e clique em uma com a **mao vazia**. Esferas da Terra chamam **Shenron** (1 desejo); as de Namekusei chamam **Porunga** (3 desejos). Modelos, texturas e sons originais.
- **Pedido:** clique direito no dragao abre a tela de desejos. So quem invocou pode pedir; ele espera 5 minutos.
- **Desejos (itens e quantidades do original):** 3 diamantes, 3 chips tier 1, 5 cristais de Warenai, 3 Sementes dos Deuses, 1 fragmento de Katchin, 5 essencias de Janemba, clava pequena, cor da aura; Bastao Magico (so Shenron); Lanca Maligna (so Porunga).
- **Depois do desejo:** as esferas viram pedra, se espalham num raio de 1000 blocos e voltam a brilhar apos 1 dia do jogo. O Radar ignora as de pedra.
- **Mundo novo:** as 7 Esferas da Terra sao espalhadas sozinhas na primeira entrada (raio de 1000 do ponto de origem). Pode travar alguns segundos enquanto gera os chunks.
- `/dbc esferas espalhar_namek [raio]` (admin), enquanto Namekusei nao existe.
- **Corrigido da etapa 4:** pacote errado de `FMLJavaModLoadingContext`, retorno de `onBlockActivated` na Vagem de Cura, repositorio Maven antigo e acoes do GitHub desativadas.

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
- Missoes secundarias.
- O que esta em "Limitacoes da etapa 9".

## Compilar
GitHub: suba a pasta > Actions > "Compilar mod" > Run workflow > baixe o .jar em Artifacts.

## Licenca / creditos
Musicas dos discos: Clayton Stroup. Modelo e texturas do Oozaru: addon "dbc-oozaru-remodel" enviado por voce; confirme a autorizacao do autor dele tambem.
Conteudo original de JinRyuu (veja `LICENSES/`). A licenca exige permissao ESCRITA do autor para modificacao e redistribuicao: guarde a autorizacao dele (print/e-mail) cobrindo DBC, JRMCore e JBRA. Nao publique sem isso.
Valores de balanceamento, receitas e formulas sao aproximados.
