package com.jinryuu.dragonblockc.teste;

import com.jinryuu.dragonblockc.*;
import com.jinryuu.dragonblockc.client.*;
import com.jinryuu.dragonblockc.core.*;
import com.jinryuu.dragonblockc.ki.*;
import com.jinryuu.dragonblockc.mundo.*;
import com.jinryuu.dragonblockc.rede.*;
import com.jinryuu.dragonblockc.saga.*;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.math.*;
import net.minecraft.world.GameType;
import net.minecraft.world.dimension.DimensionType;
import static com.jinryuu.dragonblockc.teste.TesteNoJogo.*;

class Roteiro {
    static ServerPlayerEntity eu() { return sv().getPlayerList().getPlayers().get(0); }
    static void noServidor(Acao a) { sv().execute(() -> { try { a.faz(); } catch (Throwable x) { diz("ERRO servidor " + x); x.printStackTrace(); } }); }
    static void tela(String n, Acao abre) { passo(2, "fecha", () -> mc.displayGuiScreen(null)); passo(4, "abre " + n, abre); passo(14, "foto " + n, () -> foto(n)); }
    static void escala(int e) { mc.gameSettings.guiScale = e; mc.updateWindowSize(); }
    static void lugar(String id, String skin) {
        passo(5, "ir " + id, () -> noServidor(() -> {
            long t0 = System.nanoTime();
            BlockPos b = ComandosDbc.achar(sv(), id);
            diz("LOC " + id + " " + b + " " + (System.nanoTime() - t0) / 1000000 + " ms");
            boolean namek = id.equals("vila_namek") || id.equals("casa_patriarca") || id.equals("nave_freeza");
            net.minecraft.world.server.ServerWorld w = sv().getWorld(namek ? ModNamek.tipo() : id.equals("zeno") ? ModMundos.tipoNulo() : DimensionType.OVERWORLD);
            eu().setGameType(GameType.CREATIVE); eu().abilities.isFlying = true; eu().sendPlayerAbilities();
            boolean alto = id.equals("kami") || id.equals("zeno");
            eu().teleport(w, b.getX() - (id.equals("zeno") ? 0 : alto ? 6 : 20), alto ? b.getY() + 2 : 100, b.getZ() - (alto ? 6 : 24), -40, alto ? 10 : 40);
        }));
        passo(200, "ver " + id, () -> { noServidor(() -> {
            BlockPos b = ComandosDbc.achar(sv(), id);
            int n = eu().world.getEntitiesWithinAABB(LutadorEntity.class, new AxisAlignedBB(b).grow(60, 90, 60), x -> skin.isEmpty() || x.getSkin().equals(skin)).size();
            diz((n > 0 ? "NPC ok " : "NPC FALTA ") + id + " " + skin + " " + n + " em " + b);
        }); foto("lugar_" + id); });
    }
    static void montar() {
        passo(40, "escala", () -> escala(3));
        passo(30, "criacao", () -> foto("01_criacao"));
        for (int r : new int[]{3, 6, 7}) { int q = r; tela("01_criacao_raca" + q, () -> TesteTelas.personagem(q)); }
        passo(5, "confirma raca", () -> { mc.displayGuiScreen(null); Visual v = new Visual(); v.raca = 1; v.cabelo = 3; Rede.CANAL.sendToServer(new PacotePersonagem(v)); cmd("gamerule doDaylightCycle false"); cmd("time set 6000"); cmd("weather clear 100000"); cmd("gamerule doMobSpawning false"); });
        passo(40, "pontos", () -> { noServidor(() -> { for (int k = 0; k < 6; k++) CoreDados.setAttr(eu(), k, 400); CoreDados.setTp(eu(), 100000); CoreRegras.aplicarVida(eu()); eu().setHealth(200); CoreDados.setKi(eu(), CoreRegras.kiMax(eu()) * 7 / 10); Rede.sincronizar(eu()); }); mc.gameSettings.thirdPersonView = 0; });
        novo();
        if (RAPIDO) return;
        passo(100, "loc", () -> mc.player.sendChatMessage("/dbc loc"));
        passo(30, "foto loc", () -> { mc.displayGuiScreen(new net.minecraft.client.gui.screen.ChatScreen("")); });
        passo(10, "foto loc", () -> foto("02_loc"));
        passo(5, "limpa", () -> { mc.displayGuiScreen(null); mc.ingameGUI.getChatGUI().clearChatMessages(true); });
        for (int k = 0; k < 4; k++) { int q = k; passo(5, "hud" + k, () -> TesteTelas.hud(q, q)); passo(30, "hud" + k, () -> foto("03_hud" + q)); }
        passo(5, "hud0", () -> TesteTelas.hud(0, 0));
        tela("04_ficha", () -> TesteTelas.pagina(1)); 
        passo(3, "classe", () -> diz("classe " + TesteTelas.botao("Guerreiro")));
        passo(20, "ficha2", () -> foto("04_ficha2"));
        tela("05_habilidades", () -> TesteTelas.pagina(2)); tela("06_tecnicas", () -> TesteTelas.pagina(3)); tela("07_grupo", () -> TesteTelas.pagina(4)); tela("08_servidor", () -> TesteTelas.pagina(5));
        tela("09_treino", () -> TesteTelas.pagina(6)); tela("10_saga", () -> TesteTelas.pagina(7));
        passo(3, "comecar", () -> diz("next " + TesteTelas.botao("Avançar")));
        passo(20, "saga2", () -> foto("10_saga2"));
        passo(3, "paralelas", () -> diz("aba " + TesteTelas.botao("Paralelas"))); passo(10, "saga3", () -> foto("10_saga3"));
        tela("11_ajuda", () -> TesteTelas.ajuda(1)); tela("11_ajuda14", () -> TesteTelas.ajuda(14)); tela("12_ajustes", () -> TesteTelas.pagina(9));
        passo(3, "aba tela", () -> TesteTelas.botao("Tela")); passo(8, "ajustes2", () -> foto("12_ajustes2"));
        tela("13_novidades", () -> TesteTelas.pagina(0)); tela("14_avisos", () -> TesteTelas.pagina(10));
        tela("15_acoes", TesteTelas::acoes);
        for (int k = 1; k < 7; k++) { int q = k; passo(3, "pagina", () -> TesteTelas.clicar(mc.currentScreen.width / 2.0, mc.currentScreen.height / 2.0)); passo(6, "acoes" + k, () -> foto("15_acoes" + q)); }
        tela("16_criador", TesteTelas::criador);
        for (String a : new String[]{"Lançar", "Caminho", "Cor"}) { passo(3, a, () -> diz("aba " + a + " " + TesteTelas.botao(a))); passo(20, a, () -> foto("16_criador_" + (int) a.charAt(1))); }
        tela("17_jogo0", () -> TesteTelas.jogo(0)); passo(60, "jogo0b", () -> foto("17_jogo0b")); tela("17_jogo1", () -> TesteTelas.jogo(1)); passo(40, "jogo1b", () -> foto("17_jogo1b"));
        tela("18_nave", TesteTelas::nave); tela("19_desejos", TesteTelas::desejos);
        passo(5, "fala", () -> { mc.displayGuiScreen(null); TesteTelas.falas(); }); passo(45, "fala", () -> foto("20_fala"));
        // blocos e fluido
        passo(5, "blocos", () -> noServidor(() -> {
            eu().teleport(eu().getServerWorld(), 200.5, 150, 200.5, 0, 35);
            net.minecraft.world.World w = eu().world;
            for (int x = 190; x <= 210; x++) for (int z = 198; z <= 216; z++) w.setBlockState(new BlockPos(x, 149, z), net.minecraft.block.Blocks.SMOOTH_STONE.getDefaultState());
            for (int i = 1; i <= 5; i++) for (int c = 0; c < 16; c++) w.setBlockState(new BlockPos(192 + c, 149 + i, 214), ModExtras.bloco("pattern_stone" + i + "_" + ModExtras.CORES[c]).getDefaultState());
            w.setBlockState(new BlockPos(197, 150, 208), ModExtras.bloco("namekian_throne").getDefaultState());
            w.setBlockState(new BlockPos(203, 150, 208), ModExtras.bloco("namekian_throne").getDefaultState().rotate(net.minecraft.util.Rotation.CLOCKWISE_90));
            w.setBlockState(new BlockPos(200, 151, 211), Medicinal.BLOCO.get().getDefaultState());
            w.setBlockState(new BlockPos(200, 150, 211), net.minecraft.block.Blocks.STONE.getDefaultState());
        }));
        passo(80, "blocos", () -> foto("21_blocos"));
        passo(5, "senta", () -> noServidor(() -> { BlockPos b = new BlockPos(197, 150, 208); diz("senta " + eu().world.getBlockState(b).onBlockActivated(eu().world, eu(), net.minecraft.util.Hand.MAIN_HAND, new BlockRayTraceResult(new Vec3d(b), net.minecraft.util.Direction.UP, b, false)) + " " + eu().isPassenger()); }));
        passo(20, "senta", () -> { mc.gameSettings.thirdPersonView = 2; }); passo(20, "senta", () -> foto("21_trono"));
        passo(5, "levanta", () -> { mc.gameSettings.thirdPersonView = 0; noServidor(() -> eu().stopRiding()); });
        // scouter e radar
        passo(5, "scouter", () -> noServidor(() -> { eu().teleport(eu().getServerWorld(), 200.5, 150, 200.5, 0, 5); eu().setItemStackToSlot(net.minecraft.inventory.EquipmentSlotType.HEAD, new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation("dragonblockc:scouter_green")))); eu().setHeldItem(net.minecraft.util.Hand.MAIN_HAND, new ItemStack(ModItems.DRAGON_RADAR.get()));
            LutadorEntity l = ModEntidades.LUTADOR.get().create(eu().world); l.vestir("vegeta"); l.fixar(new BlockPos(200, 150, 205)); l.setPosition(200.5, 150, 205.5); eu().world.addEntity(l); }));
        passo(130, "scouter0", () -> foto("22_scouter0"));
        for (int k = 1; k < 4; k++) { int q = k; passo(5, "f4", TesteTelas::scouter); passo(60, "scouter" + k, () -> foto("22_scouter" + q)); }
        // tecnicas, voo e teste
        passo(5, "teste", () -> { mc.gameSettings.thirdPersonView = 1; noServidor(() -> { eu().inventory.clear(); com.jinryuu.dragonblockc.treino.Treino.teste(eu(), true); CoreDados.dados(eu()).put("premios", new net.minecraft.nbt.CompoundNBT()); for (Tecnica t : Tecnica.values()) if (t.premio()) TecnicasKi.premios(eu()).putBoolean(t.id, true); }); });
        for (Tecnica t : new Tecnica[]{Tecnica.SOKIDAN, Tecnica.BIG_BANG, Tecnica.IMPACTO, Tecnica.KAMEHAMEHA, Tecnica.DISCO_DUPLO}) {
            passo(40, "tiro " + t.id, () -> noServidor(() -> { TecnicasKi.escolher(eu(), t.ordinal(), true); eu().rotationPitch = 0; TecnicasKi.disparar(eu()); }));
            passo(t.preparo + 5, "foto " + t.id, () -> foto("23_" + t.id));
        }
        passo(60, "fim teste", () -> noServidor(() -> com.jinryuu.dragonblockc.treino.Treino.teste(eu(), false)));
        // cenas: uma de cada estilo
        for (Forma f : new Forma[]{Forma.SSJ, Forma.SSJ3, Forma.SSJ_GOD, Forma.SSJ_BLUE}) {
            passo(20, "cena " + f.id, () -> noServidor(() -> { CoreDados.setKi(eu(), CoreRegras.kiMax(eu())); CoreRegras.escolherForma(eu(), f.ordinal()); }));
            for (int k : new int[]{0, 1, 2, 3}) { passo(k == 0 ? 30 : 38, "cena", () -> foto("24_" + f.id + k)); }
            passo(60, "depois", () -> noServidor(() -> { CoreDados.setForma(eu(), -1); }));
        }
        for (Object[] q : new Object[][]{{1, Forma.OOZARU}, {4, Forma.ARCO_NEGRA}, {6, Forma.ANDROIDE_SUPER}, {3, Forma.NAMEK_LARANJA}, {7, Forma.KAIO_ROSE}}) {
            Forma f = (Forma) q[1];
            passo(20, "cena " + f.id, () -> noServidor(() -> { Visual v = CoreDados.lerVisual(eu()); CoreDados.setRaca(eu(), (Integer) q[0]); v.corPele = Visual.pelePadrao(Raca.porIndice((Integer) q[0])); CoreDados.gravarVisual(eu(), v); CoreDados.setKi(eu(), CoreRegras.kiMax(eu())); Rede.enviarVisual(eu()); com.jinryuu.dragonblockc.cena.Cenas.iniciar(eu(), f); }));
            for (int k : new int[]{0, 1, 2, 3}) { passo(k == 0 ? 30 : 38, "cena", () -> foto("25_" + f.id + k)); }
            passo(60, "depois", () -> noServidor(() -> { CoreDados.setForma(eu(), -1); CoreDados.setRaca(eu(), 1); }));
        }
        // voo
        passo(5, "voo", () -> { mc.gameSettings.thirdPersonView = 0; noServidor(() -> { eu().setGameType(GameType.SURVIVAL); eu().teleport(eu().getServerWorld(), 200.5, 160, 200.5, 0, 0); CoreDados.setKi(eu(), CoreRegras.kiMax(eu())); }); });
        passo(25, "voa", () -> { Rede.CANAL.sendToServer(new PacoteMovimento(PacoteMovimento.VOO_ON)); });
        passo(20, "corre", () -> { diz("voando " + TesteTelas.voando()); vx = mc.player.getPosZ(); net.minecraft.client.settings.KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKey(), true); net.minecraft.client.settings.KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKey(), true); });
        passo(60, "voo foto", () -> { diz("VOO velocidade " + mc.player.getMotion().length() + " andou " + (mc.player.getPosZ() - vx)); foto("26_voo"); });
        passo(30, "voo servidor", () -> { diz("VOO cliente z " + mc.player.getPosZ()); noServidor(() -> diz("VOO servidor z " + eu().getPosZ())); net.minecraft.client.settings.KeyBinding.unPressAllKeys(); Rede.CANAL.sendToServer(new PacoteMovimento(PacoteMovimento.VOO_OFF)); });
        // construcoes
        lugar("kami", "kami"); lugar("casa_kame", "master_roshi"); lugar("casa_goku", "goku"); lugar("arena_cell", ""); lugar("nave_babidi", "babidi"); lugar("vila_namek", "namek01"); lugar("casa_patriarca", "guru"); lugar("nave_freeza", ""); lugar("zeno", "zeno");
        // saga inteira
        passo(10, "saga", () -> { mc.gameSettings.thirdPersonView = 0; noServidor(() -> { eu().setGameType(GameType.SURVIVAL); for (int k = 0; k < 5; k++) SagaServidor.pularPara(eu(), k, 0); CoreDados.dados(eu()).remove("premios"); TesteSaga.ativo = true; }); mc.gameSettings.renderDistanceChunks = 2; mc.gameSettings.framerateLimit = 10; mc.getMainWindow().setFramerateLimit(10); });
        passo(200, "luta", () -> foto("27_saga"));
        passo(40, "espera saga", () -> { if (!TesteSaga.fim && ++voltas < 1500) TesteNoJogo.i--; else diz("SAGA fim=" + TesteSaga.fim + " premios " + TecnicasKi.premios(eu())); });
        passo(20, "saga final", () -> TesteTelas.pagina(7)); passo(20, "foto", () -> foto("28_saga_fim"));
    }
    static int voltas; static double vx;
    static final boolean RAPIDO = true;
    static net.minecraft.item.Item item(String n) { return net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation("dragonblockc", n)); }
    static void traz(String skin, int alin) {
        passo(5, "traz " + skin, () -> { mc.displayGuiScreen(null); noServidor(() -> {
            for (LutadorEntity x : eu().world.getEntitiesWithinAABB(LutadorEntity.class, eu().getBoundingBox().grow(40))) x.remove();
            CoreDados.dados(eu()).putInt("alinhamento", alin); Rede.sincronizar(eu());
            LutadorEntity l = ModEntidades.LUTADOR.get().create(eu().world); l.vestir(skin); l.comoMorador(); l.fixar(eu().getPosition()); l.setPosition(eu().getPosX() + 1, eu().getPosY(), eu().getPosZ() + 3); eu().world.addEntity(l); }); });
        passo(20, "fala " + skin, () -> noServidor(() -> { for (LutadorEntity x : eu().world.getEntitiesWithinAABB(LutadorEntity.class, eu().getBoundingBox().grow(12))) x.processInteract(eu(), net.minecraft.util.Hand.MAIN_HAND); }));
        passo(20, "foto " + skin, () -> foto("30_" + skin + "_" + alin));
    }
    static void aperta(String b, String f) { passo(3, "aperta " + b, () -> diz("BOTAO " + b + " " + TesteTelas.botao(b) + " tela " + (mc.currentScreen == null ? "fechada" : mc.currentScreen.getClass().getSimpleName()))); passo(14, "foto " + f, () -> foto("31_" + f)); }
    static void estado(String o) { passo(5, "estado", () -> noServidor(() -> diz("ESTADO " + o + " tp=" + CoreDados.tp(eu()) + " raca=" + CoreDados.raca(eu()) + " attr0=" + CoreDados.attr(eu(), 0) + " medit=" + Habilidade.MEDITACAO.nivel(eu()) + " premios=" + TecnicasKi.premios(eu()) + " dados=" + CoreDados.dados(eu()).getBoolean("semCauda") + CoreDados.dados(eu()).getBoolean("majin") + " alin=" + Ficha.alinhamento(eu()) + " kg=" + com.jinryuu.dragonblockc.mundo.Gravidade.peso(eu()) + " g=" + CoreDados.dados(eu()).getInt("gravidade") + " dim=" + eu().dimension + " inv=" + eu().inventory.mainInventory.stream().filter(x -> !x.isEmpty()).map(x -> x + "" + (x.hasTag() ? x.getTag() : "")).collect(java.util.stream.Collectors.toList())))); }
    /** Etapa 10, segunda parte: janelas dos mestres, espacos extras, gravidade, receitas, desejos, nave e mira. */
    static void novo() {
        for (int k = 1; k <= 16; k++) { }
        passo(5, "limpa", () -> noServidor(() -> { eu().inventory.clear(); CoreDados.setTp(eu(), 3000); Rede.sincronizar(eu()); }));
        traz("kami", 80); aperta("Aprender hab", "kami_hab"); aperta("Medit", "kami_hab2"); aperta("<", "kami_volta"); aperta("Pedir um peso", "kami_peso"); aperta("Camiseta", "kami_peso2"); aperta("Cortar", "kami_cauda"); aperta("Sim", "kami_cauda2");
        estado("kami"); aperta("Fazer a cauda", "kami_cresce"); aperta("Sim", "kami_cresce2");
        traz("goku", 50); aperta("Aprender t", "goku_tec"); passo(3, "compra", () -> diz("BOTAO TP " + TesteTelas.botao("TP"))); passo(14, "foto", () -> foto("31_goku_tec2")); aperta("<", "goku_volta"); aperta("Li", "goku_licao"); estado("goku");
        traz("karin", 80); aperta("Pedir sementes", "karin_senzu"); aperta("Nuvem", "karin_nuvem"); traz("kaionorth", 60); aperta("Aprender t", "kaioh_tec"); traz("whis", 90); traz("guru", 60); traz("freeza1", 10); aperta("Aprender hab", "freeza_hab"); traz("cell3", 10); aperta("Aprender t", "cell_tec"); traz("cell3", 90);
        traz("babidi", 40); aperta("Receber", "babidi"); aperta("Sim", "babidi2"); estado("babidi"); passo(5, "selo", () -> { mc.displayGuiScreen(null); mc.gameSettings.thirdPersonView = 2; }); passo(20, "selo", () -> foto("31_selo")); passo(3, "fim selo", () -> mc.gameSettings.thirdPersonView = 0);
        traz("trunks1", 60); traz("gohan1", 60); traz("jin", 60); traz("piccolo1", 60); traz("vegeta2", 60); traz("master_roshi", 60); traz("chiaotzu_a", 60); traz("enma", 60);
        passo(5, "morre", () -> noServidor(() -> { CoreDados.dados(eu()).putBoolean("morto", true); CoreDados.iniciarRecarga(eu(), "julgamento", 1200); Rede.sincronizar(eu()); }));
        traz("enma", 80); aperta("Reencarnar", "enma_reencarna"); passo(215, "foto", () -> foto("31_enma_reencarna2")); aperta("N\u00e3o", "enma_volta"); passo(5, "vive", () -> noServidor(() -> { CoreDados.dados(eu()).putBoolean("morto", false); Rede.sincronizar(eu()); }));
        // espacos extras
        passo(5, "espacos", () -> { mc.displayGuiScreen(null); noServidor(() -> { com.jinryuu.dragonblockc.core.Espacos e = new com.jinryuu.dragonblockc.core.Espacos(eu()); eu().setGameType(GameType.SURVIVAL);
            e.setInventorySlotContents(0, new ItemStack(item("weight_cape"))); e.setInventorySlotContents(1, new ItemStack(item("roupa_bodysuit1_chest") == net.minecraft.item.Items.AIR ? item("weight_shirt") : item("roupa_bodysuit1_chest"))); e.setInventorySlotContents(2, new ItemStack(item("scouter_red"))); e.setInventorySlotContents(3, new ItemStack(item("vanity_halo"))); e.setInventorySlotContents(4, new ItemStack(item("roupa_vegetas_legs"))); }); });
        passo(20, "abre espacos", () -> com.jinryuu.dragonblockc.rede.PacoteComando.enviar(com.jinryuu.dragonblockc.rede.PacoteComando.Tipo.ESPACOS, 0, 0)); passo(20, "foto", () -> foto("32_espacos"));
        passo(5, "veste", () -> { mc.displayGuiScreen(null); mc.gameSettings.thirdPersonView = 2; }); passo(25, "veste", () -> foto("32_vestido")); passo(3, "x", () -> mc.gameSettings.thirdPersonView = 1); passo(15, "x", () -> foto("32_vestido2")); passo(3, "x", () -> mc.gameSettings.thirdPersonView = 0); passo(110, "x", () -> foto("32_scouter"));
        estado("espacos");
        // gravidade
        passo(5, "gravidade", () -> noServidor(() -> { eu().inventory.clear(); BlockPos b = eu().getPosition().add(2, 0, 0); eu().world.setBlockState(b, ModExtras.bloco("gravity_device").getDefaultState()); com.jinryuu.dragonblockc.mundo.GravidadeTile g = (com.jinryuu.dragonblockc.mundo.GravidadeTile) eu().world.getTileEntity(b); g.combustivel.setInventorySlotContents(0, new ItemStack(net.minecraft.item.Items.COAL, 5)); eu().world.getBlockState(b).onBlockActivated(eu().world, eu(), net.minecraft.util.Hand.MAIN_HAND, new BlockRayTraceResult(new Vec3d(b), net.minecraft.util.Direction.UP, b, false)); }));
        passo(20, "foto", () -> foto("33_gravidade")); passo(3, "sobe", () -> { for (int k = 0; k < 4; k++) TesteTelas.sinal(1); }); aperta("Atualizar", "gravidade_fechou"); passo(60, "x", () -> { }); estado("gravidade");
        passo(5, "reabre", () -> noServidor(() -> { BlockPos b = eu().getPosition().add(2, 0, 0); eu().world.getBlockState(b).onBlockActivated(eu().world, eu(), net.minecraft.util.Hand.MAIN_HAND, new BlockRayTraceResult(new Vec3d(b), net.minecraft.util.Direction.UP, b, false)); })); passo(20, "foto", () -> foto("33_gravidade2"));
        passo(3, "tira", () -> { mc.displayGuiScreen(null); noServidor(() -> eu().world.removeBlock(eu().getPosition().add(2, 0, 0), false)); });
        // ajuda, receitas, ajustes, desejos, nave
        tela("34_ajuda0", () -> TesteTelas.ajuda(0)); aperta("Receitas", "receitas"); aperta("Roupas", "receitas_roupas"); aperta("Blocos", "receitas_blocos"); tela("34_ajuda1", () -> TesteTelas.ajuda(1)); tela("34_ajuda18", () -> TesteTelas.ajuda(18)); tela("34_habilidades", () -> TesteTelas.pagina(2));
        tela("34_ajustes", () -> TesteTelas.pagina(9)); aperta("Tela", "ajustes2");
        tela("35_shenron", TesteTelas::desejos); passo(3, "rola", () -> mc.currentScreen.mouseScrolled(0, 0, -1)); passo(8, "x", () -> foto("35_shenron2")); aperta("aura", "cores"); tela("35_porunga", TesteTelas::porunga);
        tela("36_nave0", TesteTelas::nave); aperta("Ligar", "nave1"); passo(20, "x", () -> foto("36_nave2")); aperta("OK", "nave3"); aperta("Selecionar", "nave4");
        // mira
        for (int k = 1; k <= 6; k++) { int q = k; passo(5, "mira" + k, () -> { mc.displayGuiScreen(null); if (q == 1) TesteTelas.mirar(); TesteTelas.desenhoMira(q); }); passo(10, "foto", () -> foto("37_mira" + q)); }
        passo(5, "acoes", TesteTelas::acoes); for (int k = 0; k < 7; k++) { int q = k; passo(3, "pagina", () -> TesteTelas.clicar(mc.currentScreen.width / 2.0, mc.currentScreen.height / 2.0)); passo(5, "x", () -> foto("38_acoes" + q)); }
        // recomecar
        traz("kami", 60); aperta("Recome", "recomecar"); aperta("Sim", "recomecar2"); passo(20, "foto", () -> foto("31_recomecar3")); estado("recomecar");
        passo(5, "volta", () -> { mc.displayGuiScreen(null); Visual v = new Visual(); v.raca = 1; v.cabelo = 3; Rede.CANAL.sendToServer(new PacotePersonagem(v)); });
        passo(30, "pontos", () -> noServidor(() -> { eu().setGameType(GameType.CREATIVE); eu().inventory.clear(); for (int k = 0; k < 6; k++) CoreDados.setAttr(eu(), k, 400); CoreDados.setTp(eu(), 100000); CoreRegras.aplicarVida(eu()); eu().setHealth(200); Rede.sincronizar(eu()); for (LutadorEntity x : eu().world.getEntitiesWithinAABB(LutadorEntity.class, eu().getBoundingBox().grow(40))) x.remove(); }));
        estado("fim");
    }
}
