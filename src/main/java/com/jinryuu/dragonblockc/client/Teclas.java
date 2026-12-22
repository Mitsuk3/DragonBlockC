package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.rede.PacoteAcao;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** Teclas do core: C carregar ki (segurar), R/V liberacao de poder, X disparar ki, Z trocar tecnica, G/B formas, P personagem. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID, value = Dist.CLIENT)
public class Teclas {
    private static final String CAT = "key.categories.dragonblockc";
    public static final KeyBinding CARREGAR = new KeyBinding("key.dragonblockc.carregar_ki", GLFW.GLFW_KEY_C, CAT);
    public static final KeyBinding LIB_MAIS = new KeyBinding("key.dragonblockc.liberacao_mais", GLFW.GLFW_KEY_R, CAT);
    public static final KeyBinding LIB_MENOS = new KeyBinding("key.dragonblockc.liberacao_menos", GLFW.GLFW_KEY_V, CAT);
    public static final KeyBinding DISPARAR = new KeyBinding("key.dragonblockc.disparar_ki", GLFW.GLFW_KEY_X, CAT);
    public static final KeyBinding FORMA_SUBIR = new KeyBinding("key.dragonblockc.forma_subir", GLFW.GLFW_KEY_G, CAT);
    public static final KeyBinding FORMA_DESCER = new KeyBinding("key.dragonblockc.forma_descer", GLFW.GLFW_KEY_B, CAT);
    public static final KeyBinding TECNICA = new KeyBinding("key.dragonblockc.tecnica", GLFW.GLFW_KEY_Z, CAT);
    public static final KeyBinding PERSONAGEM = new KeyBinding("key.dragonblockc.personagem", GLFW.GLFW_KEY_P, CAT);
    private static boolean carregando, criacaoAberta;

    public static void registrar() {
        ClientRegistry.registerKeyBinding(CARREGAR);
        ClientRegistry.registerKeyBinding(LIB_MAIS);
        ClientRegistry.registerKeyBinding(LIB_MENOS);
        ClientRegistry.registerKeyBinding(DISPARAR);
        ClientRegistry.registerKeyBinding(FORMA_SUBIR);
        ClientRegistry.registerKeyBinding(FORMA_DESCER);
        ClientRegistry.registerKeyBinding(TECNICA);
        ClientRegistry.registerKeyBinding(PERSONAGEM);
    }

    private static void enviar(int acao) { Rede.CANAL.sendToServer(new PacoteAcao(acao)); }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.world == null) { criacaoAberta = false; if (ClienteEstado.recebido) ClienteEstado.limpar(); }
        if (mc.player == null || mc.currentScreen != null) {
            if (carregando) { carregando = false; enviar(PacoteAcao.CARREGAR_OFF); }
            return;
        }
        if (ClienteEstado.recebido && ClienteEstado.raca < 0 && !criacaoAberta) { // primeira vez neste mundo
            criacaoAberta = true;
            mc.displayGuiScreen(new TelaPersonagem());
            return;
        }
        boolean agora = CARREGAR.isKeyDown();
        if (agora != carregando) {
            carregando = agora;
            enviar(agora ? PacoteAcao.CARREGAR_ON : PacoteAcao.CARREGAR_OFF);
        }
        while (LIB_MAIS.isPressed()) enviar(PacoteAcao.LIB_MAIS);
        while (LIB_MENOS.isPressed()) enviar(PacoteAcao.LIB_MENOS);
        while (DISPARAR.isPressed()) enviar(PacoteAcao.DISPARAR);
        while (FORMA_SUBIR.isPressed()) enviar(PacoteAcao.FORMA_SUBIR);
        while (FORMA_DESCER.isPressed()) enviar(PacoteAcao.FORMA_DESCER);
        while (TECNICA.isPressed()) enviar(PacoteAcao.TECNICA);
        if (PERSONAGEM.isPressed()) mc.displayGuiScreen(new TelaPersonagem());
    }
}
