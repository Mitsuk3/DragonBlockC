package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.rede.PacoteAcao;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import com.jinryuu.dragonblockc.rede.PacoteMovimento;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.GameSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.nbt.ListNBT;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * Teclas do DBC original: Ctrl e Alt sao as teclas de funcao, C energia, X menu de acoes, Z mira, V ficha, R turbo, F voo, G transforma,
 * H desfaz ou baixa a liberacao, L saga, K ajuda, F4 scouter. As demais sao atalhos para o que tambem esta no menu de acoes.
 */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class Teclas {
    private static final String CAT = "key.categories.dragonblockc", CAT2 = "key.categories.dragonblockc.atalhos";
    private static final java.util.List<KeyBinding> TODAS = new java.util.ArrayList<>();
    // Os nomes ganharam "v10" para quem ja jogava nao ficar com as teclas antigas guardadas no options.txt.
    public static final KeyBinding FN2 = tecla("fn2", GLFW.GLFW_KEY_LEFT_CONTROL, CAT);
    public static final KeyBinding FN3 = tecla("fn3", GLFW.GLFW_KEY_LEFT_ALT, CAT);
    public static final KeyBinding CARREGAR = tecla("energia", GLFW.GLFW_KEY_C, CAT);
    public static final KeyBinding ACOES = tecla("acoes", GLFW.GLFW_KEY_X, CAT);
    public static final KeyBinding MIRA = tecla("mira", GLFW.GLFW_KEY_Z, CAT);
    public static final KeyBinding FICHA = tecla("ficha", GLFW.GLFW_KEY_V, CAT);
    public static final KeyBinding TURBO = tecla("turbo", GLFW.GLFW_KEY_R, CAT);
    public static final KeyBinding VOAR = tecla("voar", GLFW.GLFW_KEY_F, CAT);
    public static final KeyBinding SUBIR = tecla("transformar", GLFW.GLFW_KEY_G, CAT);
    public static final KeyBinding DESCER = tecla("descer", GLFW.GLFW_KEY_H, CAT);
    public static final KeyBinding SAGA = tecla("saga", GLFW.GLFW_KEY_L, CAT);
    public static final KeyBinding AJUDA = tecla("ajuda", GLFW.GLFW_KEY_K, CAT);
    public static final KeyBinding SCOUTER = tecla("scouter", GLFW.GLFW_KEY_F4, CAT);

    public static final KeyBinding DISPARAR = tecla("disparar", GLFW.GLFW_KEY_J, CAT2);
    public static final KeyBinding TECNICA = tecla("tecnica", GLFW.GLFW_KEY_N, CAT2);
    public static final KeyBinding RACIAL = tecla("racial", GLFW.GLFW_KEY_B, CAT2);
    public static final KeyBinding DASH = tecla("dash", GLFW.GLFW_KEY_M, CAT2);
    public static final KeyBinding FUSAO = tecla("fusao", GLFW.GLFW_KEY_U, CAT2);
    public static final KeyBinding TELEPORTE = tecla("teleporte", GLFW.GLFW_KEY_I, CAT2);
    public static final KeyBinding LIB_MAIS = tecla("liberacao_mais", GLFW.GLFW_KEY_UP, CAT2);
    public static final KeyBinding LIB_MENOS = tecla("liberacao_menos", GLFW.GLFW_KEY_DOWN, CAT2);
    public static final KeyBinding PERSONAGEM = tecla("personagem", GLFW.GLFW_KEY_UNKNOWN, CAT2);

    private static boolean carregando, bloqueando, criacaoAberta;
    private static final boolean[] ANDAVA = new boolean[4];
    private static int desdeDash = 100, descendo, esperaTiro;

    private static KeyBinding tecla(String nome, int codigo, String cat) {
        KeyBinding k = new KeyBinding("key.dragonblockc.v10." + nome, codigo, cat);
        TODAS.add(k);
        return k;
    }

    public static void registrar() { for (KeyBinding k : TODAS) ClientRegistry.registerKeyBinding(k); }
    private static void enviar(int acao) { Rede.CANAL.sendToServer(new PacoteAcao(acao)); }

    static boolean doMenu(int k, int scan) { return FICHA.matchesKey(k, scan) || SAGA.matchesKey(k, scan) || AJUDA.matchesKey(k, scan); }

    /** Colega de grupo mais no centro da mira, para o teletransporte; 0 = ninguem. */
    static int companheiro() {
        Minecraft mc = Minecraft.getInstance();
        ListNBT l = ClienteEstado.ficha.getCompound("grupo").getList("membros", 10);
        int melhor = 0;
        double nota = 0.95;
        for (int i = 0; i < l.size(); i++) {
            net.minecraft.entity.Entity e = mc.world.getEntityByID(l.getCompound(i).getInt("id"));
            if (e == null || e == mc.player) continue;
            double n = e.getPositionVec().subtract(mc.player.getPositionVec()).normalize().dotProduct(mc.player.getLookVec());
            if (n > nota) { nota = n; melhor = e.getEntityId(); }
        }
        return melhor;
    }

    static void dash(float lado, float frente) {
        boolean duplo = desdeDash <= 14;
        Rede.CANAL.sendToServer(new PacoteMovimento(duplo ? PacoteMovimento.DASH_DUPLO : PacoteMovimento.DASH, lado, frente));
        desdeDash = duplo ? 100 : 0;
    }

    /** As teclas do jogo que o original tambem ocupa: so o mod responde a elas depois que o personagem existe. */
    private static void calar(KeyBinding vanilla, KeyBinding nossa) { if (vanilla.getKey().equals(nossa.getKey())) while (vanilla.isPressed()) { } }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        GameSettings g = mc.gameSettings;
        if (e.phase == TickEvent.Phase.START) {
            if (mc.player != null && ClienteEstado.raca >= 0) { calar(g.keyBindSwapHands, VOAR); calar(g.keyBindAdvancements, SAGA);
                // Funcao 2 + inventario: espacos extras, como no original.
                if (FN2.isKeyDown() && mc.currentScreen == null && !Cinema.ativo() && g.keyBindInventory.isPressed()) { while (g.keyBindInventory.isPressed()) { } PacoteComando.enviar(PacoteComando.Tipo.ESPACOS, 0, 0); } }
            return;
        }
        if (mc.world == null) { criacaoAberta = false; if (ClienteEstado.recebido) ClienteEstado.limpar(); }
        if (mc.player == null) { carregando = bloqueando = false; return; }
        if (!mc.isGamePaused()) Voo.tick(mc, mc.player);
        desdeDash++;
        if (esperaTiro > 0) esperaTiro--;
        boolean livre = mc.currentScreen == null && !Cinema.ativo();
        boolean carrega = livre && CARREGAR.isKeyDown();
        if (carrega != carregando) { carregando = carrega; enviar(carrega ? PacoteAcao.CARREGAR_ON : PacoteAcao.CARREGAR_OFF); }
        // Bloqueio: botao direito com as duas maos vazias.
        boolean bloqueia = livre && ClienteEstado.raca >= 0 && g.keyBindUseItem.isKeyDown() && !FN2.isKeyDown() && !FN3.isKeyDown() && mc.player.getHeldItemMainhand().isEmpty()
                && mc.player.getHeldItemOffhand().isEmpty() && !mc.player.isPassenger();
        if (bloqueia != bloqueando) {
            bloqueando = bloqueia;
            Rede.CANAL.sendToServer(new PacoteMovimento(bloqueia ? PacoteMovimento.BLOQUEIO_ON : PacoteMovimento.BLOQUEIO_OFF));
        }
        if (!livre) { for (KeyBinding k : TODAS) while (k.isPressed()) { } return; }
        if (ClienteEstado.raca >= 0) criacaoAberta = false; // recomecar no Kami ou no Enma abre a criacao de novo
        if (ClienteEstado.recebido && ClienteEstado.raca < 0 && !criacaoAberta) { // primeira vez neste mundo
            criacaoAberta = true;
            mc.displayGuiScreen(new TelaPersonagem());
            return;
        }
        // Ctrl + direcao: dash. Para a frente so voando ou com alvo, porque Ctrl + W tambem e correr.
        KeyBinding[] dir = {g.keyBindForward, g.keyBindLeft, g.keyBindBack, g.keyBindRight};
        for (int i = 0; i < 4; i++) {
            boolean ja = dir[i].isKeyDown();
            if (ja && !ANDAVA[i] && FN2.isKeyDown() && ClienteEstado.raca >= 0 && (i != 0 || Voo.voando(mc.player) || Mira.alvo() != null)) dash(i == 1 ? -1 : i == 3 ? 1 : 0, i == 0 ? 1 : i == 2 ? -1 : 0);
            ANDAVA[i] = ja;
        }
        while (VOAR.isPressed()) Voo.tecla(mc.player);
        while (MIRA.isPressed()) Mira.alternar(mc.player);
        while (TURBO.isPressed()) enviar(PacoteAcao.TURBO);
        while (DASH.isPressed()) dash((g.keyBindRight.isKeyDown() ? 1 : 0) - (g.keyBindLeft.isKeyDown() ? 1 : 0), (g.keyBindForward.isKeyDown() ? 1 : 0) - (g.keyBindBack.isKeyDown() ? 1 : 0));
        while (LIB_MAIS.isPressed()) enviar(PacoteAcao.LIB_MAIS);
        while (LIB_MENOS.isPressed()) enviar(PacoteAcao.LIB_MENOS);
        while (DISPARAR.isPressed()) enviar(PacoteAcao.DISPARAR);
        while (SUBIR.isPressed()) enviar(PacoteAcao.FORMA_SUBIR);
        while (DESCER.isPressed()) if (ClienteEstado.forma >= 0) { enviar(PacoteAcao.FORMA_DESCER); descendo = -1000; }
        if (!DESCER.isKeyDown()) descendo = 0;
        else if (ClienteEstado.forma < 0 && ++descendo > 4 && descendo % 4 == 0) enviar(PacoteAcao.LIB_MENOS);
        while (TECNICA.isPressed()) enviar(mc.player.isSneaking() ? PacoteAcao.TECNICA_ANTES : PacoteAcao.TECNICA);
        while (RACIAL.isPressed()) enviar(PacoteAcao.RACIAL);
        while (FUSAO.isPressed()) enviar(PacoteAcao.FUSAO);
        while (TELEPORTE.isPressed()) PacoteComando.enviar(PacoteComando.Tipo.TELEPORTE, companheiro(), 0);
        while (SCOUTER.isPressed()) Scouter.trocar(mc);
        if (ClienteEstado.raca < 0) { while (ACOES.isPressed() || FICHA.isPressed()) criacaoAberta = false; return; }
        if (ACOES.isPressed()) mc.displayGuiScreen(new TelaAcoes());
        else if (FICHA.isPressed()) TelaDbc.abrirUltima();
        else if (SAGA.isPressed()) TelaDbc.abrir(TelaDbc.SAGA);
        else if (AJUDA.isPressed()) TelaDbc.abrir(TelaDbc.AJUDA);
        else if (PERSONAGEM.isPressed()) mc.displayGuiScreen(new TelaPersonagem());
    }

    /** Ctrl + roda do mouse: troca de tecnica. */
    @SubscribeEvent
    public static void roda(InputEvent.MouseScrollEvent e) {
        if (!FN2.isKeyDown() || ClienteEstado.raca < 0 || Minecraft.getInstance().currentScreen != null) return;
        e.setCanceled(true);
        enviar(e.getScrollDelta() > 0 ? PacoteAcao.TECNICA_ANTES : PacoteAcao.TECNICA);
    }

    /** Ctrl + botao direito dispara; Alt + botao direito teletransporta. */
    @SubscribeEvent
    public static void clique(InputEvent.ClickInputEvent e) {
        if (!e.isUseItem() || ClienteEstado.raca < 0 || !FN2.isKeyDown() && !FN3.isKeyDown()) return;
        e.setCanceled(true);
        e.setSwingHand(false);
        if (esperaTiro > 0) return;
        esperaTiro = 5;
        if (FN2.isKeyDown()) enviar(PacoteAcao.DISPARAR);
        else PacoteComando.enviar(PacoteComando.Tipo.TELEPORTE, companheiro(), 0);
    }
}
