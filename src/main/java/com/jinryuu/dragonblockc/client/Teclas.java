package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.rede.PacoteAcao;
import com.jinryuu.dragonblockc.rede.PacoteMovimento;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.GameSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** Teclas do mod. F (voar), R (dash), Z (mira) e C (ki) ficam nos mesmos lugares do Dragon Mine Z. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class Teclas {
    private static final String CAT = "key.categories.dragonblockc";
    private static final int JANELA_DUPLO = 14;
    private static final java.util.List<KeyBinding> TODAS = new java.util.ArrayList<>();
    public static final KeyBinding CARREGAR = tecla("carregar_ki", GLFW.GLFW_KEY_C);
    public static final KeyBinding VOAR = tecla("voar", GLFW.GLFW_KEY_F);
    public static final KeyBinding DASH = tecla("dash", GLFW.GLFW_KEY_R);
    public static final KeyBinding MIRA = tecla("mira", GLFW.GLFW_KEY_Z);
    public static final KeyBinding DISPARAR = tecla("disparar_ki", GLFW.GLFW_KEY_X);
    public static final KeyBinding TECNICA = tecla("tecnica", GLFW.GLFW_KEY_V);
    public static final KeyBinding RACIAL = tecla("racial", GLFW.GLFW_KEY_H);
    public static final KeyBinding FORMA_SUBIR = tecla("forma_subir", GLFW.GLFW_KEY_G);
    public static final KeyBinding FORMA_DESCER = tecla("forma_descer", GLFW.GLFW_KEY_B);
    public static final KeyBinding LIB_MAIS = tecla("liberacao_mais", GLFW.GLFW_KEY_UP);
    public static final KeyBinding LIB_MENOS = tecla("liberacao_menos", GLFW.GLFW_KEY_DOWN);
    public static final KeyBinding SAGA = tecla("saga", GLFW.GLFW_KEY_J);
    public static final KeyBinding PERSONAGEM = tecla("personagem", GLFW.GLFW_KEY_P);
    public static final KeyBinding FUSAO = tecla("fusao", GLFW.GLFW_KEY_N);
    public static final KeyBinding STATUS = tecla("status", GLFW.GLFW_KEY_K);
    public static final KeyBinding TECNICAS = tecla("tecnicas", GLFW.GLFW_KEY_U);
    private static boolean carregando, bloqueando, criacaoAberta;
    private static int desdeDash = 100;

    private static KeyBinding tecla(String nome, int codigo) {
        KeyBinding k = new KeyBinding("key.dragonblockc." + nome, codigo, CAT);
        TODAS.add(k);
        return k;
    }

    public static void registrar() { for (KeyBinding k : TODAS) ClientRegistry.registerKeyBinding(k); }

    private static void enviar(int acao) { Rede.CANAL.sendToServer(new PacoteAcao(acao)); }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase == TickEvent.Phase.START) {
            // F tambem troca de mao no jogo normal: enquanto as teclas forem a mesma, so o voo responde.
            KeyBinding troca = mc.gameSettings.keyBindSwapHands;
            if (mc.player != null && ClienteEstado.raca >= 0 && troca.getKey().equals(VOAR.getKey())) while (troca.isPressed()) { }
            return;
        }
        if (mc.world == null) { criacaoAberta = false; if (ClienteEstado.recebido) ClienteEstado.limpar(); }
        if (mc.player == null) { carregando = bloqueando = false; return; }
        if (!mc.isGamePaused()) Voo.tick(mc, mc.player);
        desdeDash++;
        boolean livre = mc.currentScreen == null && !Cinema.ativo();

        boolean carrega = livre && CARREGAR.isKeyDown();
        if (carrega != carregando) {
            carregando = carrega;
            enviar(carrega ? PacoteAcao.CARREGAR_ON : PacoteAcao.CARREGAR_OFF);
        }
        // Bloqueio: botao direito com as duas maos vazias, como no Dragon Mine Z.
        GameSettings g = mc.gameSettings;
        boolean bloqueia = livre && ClienteEstado.raca >= 0 && g.keyBindUseItem.isKeyDown() && mc.player.getHeldItemMainhand().isEmpty()
                && mc.player.getHeldItemOffhand().isEmpty() && !mc.player.isPassenger();
        if (bloqueia != bloqueando) {
            bloqueando = bloqueia;
            Rede.CANAL.sendToServer(new PacoteMovimento(bloqueia ? PacoteMovimento.BLOQUEIO_ON : PacoteMovimento.BLOQUEIO_OFF));
        }
        if (!livre) { for (KeyBinding k : TODAS) while (k.isPressed()) { } return; }

        if (ClienteEstado.recebido && ClienteEstado.raca < 0 && !criacaoAberta) { // primeira vez neste mundo
            criacaoAberta = true;
            mc.displayGuiScreen(new TelaPersonagem());
            return;
        }
        while (VOAR.isPressed()) Voo.tecla(mc.player);
        while (MIRA.isPressed()) Mira.alternar(mc.player);
        while (DASH.isPressed()) {
            float frente = (g.keyBindForward.isKeyDown() ? 1 : 0) - (g.keyBindBack.isKeyDown() ? 1 : 0);
            float lado = (g.keyBindRight.isKeyDown() ? 1 : 0) - (g.keyBindLeft.isKeyDown() ? 1 : 0);
            boolean duplo = desdeDash <= JANELA_DUPLO;
            Rede.CANAL.sendToServer(new PacoteMovimento(duplo ? PacoteMovimento.DASH_DUPLO : PacoteMovimento.DASH, lado, frente));
            desdeDash = duplo ? 100 : 0;
        }
        while (LIB_MAIS.isPressed()) enviar(PacoteAcao.LIB_MAIS);
        while (LIB_MENOS.isPressed()) enviar(PacoteAcao.LIB_MENOS);
        while (DISPARAR.isPressed()) enviar(PacoteAcao.DISPARAR);
        while (FORMA_SUBIR.isPressed()) enviar(PacoteAcao.FORMA_SUBIR);
        while (FORMA_DESCER.isPressed()) enviar(PacoteAcao.FORMA_DESCER);
        while (TECNICA.isPressed()) enviar(PacoteAcao.TECNICA);
        while (RACIAL.isPressed()) enviar(PacoteAcao.RACIAL);
        while (FUSAO.isPressed()) enviar(PacoteAcao.FUSAO);
        if (SAGA.isPressed() && ClienteEstado.raca >= 0) mc.displayGuiScreen(new TelaSaga());
        else if (PERSONAGEM.isPressed()) mc.displayGuiScreen(new TelaPersonagem());
        else if (STATUS.isPressed() && ClienteEstado.raca >= 0) mc.displayGuiScreen(new TelaStatus());
        else if (TECNICAS.isPressed() && ClienteEstado.raca >= 0) mc.displayGuiScreen(new TelaTecnicas());
    }
}
