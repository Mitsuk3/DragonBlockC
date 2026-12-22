# Dragon Block C - Port 1.15.2 (0.10.2: barras nas medidas do original)
Mod unico. Original: JinRyuu (Dragon Block C, JRMCore, JBRA). Port para Minecraft 1.15.2 em portugues.

> **Conferido no Minecraft 1.15.2 de verdade (22/12/2026, computador do GitHub):** compila; o servidor dedicado abre sem erro; todas as telas, barras, scouter, radar, janelas dos mestres, espacos extras, gravidade, receitas, desejos, nave e cenas abriram e foram olhadas em captura; voo com cliente e servidor na mesma posicao; construcoes e mestres no lugar.
> **Nao conferido:** a saga so rodou sozinha ate por volta da missao 117 das 153 da trilha principal, sem falha registrada; as demais trilhas e o fim da principal nao foram jogados. Tambem falta testar com dois jogadores (grupo, fusao), no celular e com som.

## Teclas (iguais as do DBC original)
| Tecla | Acao |
|---|---|
| C | Carregar energia |
| X | Menu de acoes: segure e solte em cima da acao, ou de um toque e escolha. O meio troca de pagina |
| G / H | Transformar / voltar uma forma (sem forma, H baixa a liberacao) |
| R | Turbo |
| F | Voar |
| Z | Travar a mira |
| V | Ficha do personagem e as outras paginas do menu |
| L / K | Sagas / ajuda |
| Ctrl + E (inventario) | Espacos extras de roupa |
| F4 | Funcao do scouter |
| Ctrl + botao direito | Disparar a tecnica |
| Ctrl + roda do mouse | Trocar de tecnica |
| Ctrl + A, S, D (W voando ou com alvo) | Dash; duas vezes = dash duplo |
| Alt + botao direito | Teletransporte |
| Botao direito, maos vazias | Bloquear |

Atalhos que o original nao tem, para teclado e para os botoes do celular: J dispara, N proxima tecnica, B habilidade da raca, M dash, U fusao, I teletransporte, setas mudam a liberacao.
As teclas antigas do `options.txt` nao valem mais: todas comecam no padrao novo.

## Novo na etapa 10
- **Saga original completa:** as 153 missoes da saga principal (Imperador Pilaf ate o Torneio do Poder), o filme do Broly e a Invasao dos Saibamen, com os mesmos inimigos, objetivos, falas, transformacoes e premios, em portugues e ingles. No fim de cada luta voce escolhe por que lutou, e isso muda o alinhamento. A vida e o dano dos inimigos partem dos numeros originais, mas ficam presos ao que o jogador aguenta. Quem estava na saga antiga continua do ponto equivalente.
- **Missoes novas:** Convocacao de Zeno (6, no Reino Nulo, com roupas e tecnicas) e o Caminho da Raca (4 para cada raca).
- **`/dbc loc`** (qualquer jogador): coordenadas de todas as construcoes de todos os mundos, mesmo as que ninguem visitou, e dos biomas que a saga pede. Entraram a **nave do Babidi**, com o interior enterrado, e uma **vila namekuseijin**.
- **Telas e barras do JRMCore/DBC:** ficha, habilidades, tecnicas, grupo, servidor, treino, sagas, ajuda (18 guias e pagina de receitas), ajustes, avisos e novidades; menu de acoes; quatro barras de energia, quatro de vida e vigor; scouter com visor e quatro funcoes; Radar do Dragao na tela; janelas de desejos, nave e dialogos.
- **Janelas dos mestres**, com o desenho e as posicoes do original: aprender habilidades e tecnicas, pedir peso de treino (1 a 5.000 pontos, 100 kg cada), licao do dia. Cada mestre so ensina ao alinhamento que aceita. Kami corta ou devolve a cauda e recomeca o personagem; Karin da sementes e a nuvem; Kaioh volta a dificuldade ao normal e tira o selo Majin; Babidi poe o selo (+20% de poder, alinhamento mau); Enma revive, manda ao inferno ou reencarna (ficam 25% dos atributos).
- **Mestres novos no mundo:** Trunks (Plataforma), Gohan (casa do Goku), Cell (arena), Freeza (perto da nave), Jin (sala do Enma).
- **Espacos extras** (Ctrl + E, ou menu X > Menus): peso, corpo, cabeca e 8 enfeites. Aparecem no corpo, para todos, e nao caem ao morrer.
- **Aparelho de gravidade** com a tela original: combustivel de fornalha, 1 a 1000 G, alcance de 10 blocos. Substitui o de clicar.
- **Desejos** (amarela do Shenron, verde do Porunga), **painel da Nave**, seis desenhos de **mira travada** e a pagina de **receitas**, todos com a arte original.
- **Sistemas do original:** 18 habilidades com nivel, vigor, classe, alinhamento, dificuldade, nivel e grupo.
- **Racas novas:** Androide (energia que se refaz) e Kaioshin (cura e teletransporte), com quatro formas cada. Entrou tambem o Super Saiyajin Deus.
- **Tecnicas-premio (7)** ganhas na saga, no Reino Nulo e nos torneios. As tecnicas do jogo agora tem recarga.
- **Treino:** nivel, limite diario, tempo, Concentracao e Boxe Aereo, e um modo de teste com boneco em que nada fere nem gasta.
- **Cenas:** oito estilos, um para cada familia de forma. Podem repetir em toda transformacao (Ajustes).
- **Voo** mais rapido e macio, camera que inclina; impacto, clarao e faiscas nos golpes; rastro nos poderes.
- **Blocos:** trono namekuseijin (da para sentar), 80 pedras com padrao (a tinta muda a cor) e o liquido medicinal como fluido. Os dinossauros ganharam vozes proprias (feitas para este port).
- Pressao do ki e destruicao de blocos podem ser desligadas por jogador.

Config (`dragonblockc-common.toml`, secao `equilibrio`): `ganhoTp`, `danoKi`, `custoKi`, `recargaKi`, `vidaChefes`, `danoChefes`, `vooMaximo`. A aparencia das barras fica em `dragonblockc-client.toml`.

### Limitacoes da etapa 10
- O bioma rochoso do original nao existe na 1.15.2: valem montanhas, badlands e praia de pedra.
- **0.10.2:** as barras de ki, vida e vigor seguem as medidas do JRMCore (kiBarHelper e renderBodyBar): posicao de cada peca, numeros, texto de BP, marca do poder liberado e icones de estado.
- **0.10.1:** a pagina Habilidades mostra so o que o jogador sabe, com a habilidade racial na primeira linha. Precos em TP e Mente do JGConfigSkillsDBC; a Mente fica ocupada pelas habilidades. Personagem novo comeca so com a racial: ate pulo, dash, voo, Kaioken e fusao se aprendem com um mestre.
- **0.10.1:** as formas sao liberadas pelo nivel da racial (SSJ no 1, Graus 2 e 3, Poder Total no 4, SSJ2 no 5, SSJ3 no 6, SSJ4 e divinas no 7), e nao mais pela soma de pontos. Personagens de versoes antigas mantem as formas e habilidades que ja alcancavam.
- Do original, ainda faltam o Instinto Superior e o Deus da Destruicao como habilidades.
- As tecnicas do jogo liberam sozinhas pelos pontos; com um mestre da para compra-las antes, com TP, e tambem as de outras racas.
- Mundo antigo: a nave do Babidi e a vila entram em terreno que ainda nao estava carregado; se cairem perto de algo seu, desligue `construcoes` antes de entrar.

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
- O que esta nas "Limitacoes" de cada etapa.

## Compilar
GitHub: suba a pasta > Actions > "Compilar mod" > Run workflow > baixe o .jar em Artifacts.

## Licenca / creditos
Musicas dos discos: Clayton Stroup. Modelo e texturas do Oozaru: addon "dbc-oozaru-remodel" enviado por voce; confirme a autorizacao do autor dele tambem.
Conteudo original de JinRyuu (veja `LICENSES/`). A licenca exige permissao ESCRITA do autor para modificacao e redistribuicao: guarde a autorizacao dele (print/e-mail) cobrindo DBC, JRMCore e JBRA. Nao publique sem isso.
Valores de balanceamento, receitas e formulas sao aproximados.
