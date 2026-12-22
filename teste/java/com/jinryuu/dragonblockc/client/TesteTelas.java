package com.jinryuu.dragonblockc.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
public class TesteTelas {
    static Minecraft mc = Minecraft.getInstance();
    public static void pagina(int p) { TelaDbc.abrir(p); }
    public static void ajuda(int g) { TelaTexto.ajuda(g); }
    public static void acoes() { mc.displayGuiScreen(new TelaAcoes()); }
    public static void clicar(double x, double y) { if (mc.currentScreen != null) mc.currentScreen.mouseClicked(x, y, 0); }
    /** Clica no botao que contem o texto. */
    public static boolean botao(String t) {
        for (net.minecraft.client.gui.IGuiEventListener w : mc.currentScreen.children()) if (w instanceof net.minecraft.client.gui.widget.Widget && ((net.minecraft.client.gui.widget.Widget) w).getMessage().contains(t)) {
            net.minecraft.client.gui.widget.Widget b = (net.minecraft.client.gui.widget.Widget) w;
            return b.mouseClicked(b.x + 2, b.y + 2, 0);
        }
        return false;
    }
    public static void criador() { mc.displayGuiScreen(new TelaEditorTecnica(new TelaTecnicas(), -1, new com.jinryuu.dragonblockc.ki.Golpe().calcular())); }
    public static void jogo(int j) { com.jinryuu.dragonblockc.rede.PacoteComando.enviar(com.jinryuu.dragonblockc.rede.PacoteComando.Tipo.TREINO, j, 0); mc.displayGuiScreen(j == 0 ? new TelaConcentracao() : new TelaBoxe()); }
    public static void personagem(int raca) { TelaPersonagem t = new TelaPersonagem(); mc.displayGuiScreen(t); for (int i = 0; i < raca; i++) t.mouseClicked(t.children().isEmpty() ? 0 : ((net.minecraft.client.gui.widget.Widget) t.children().get(1)).x + 2, ((net.minecraft.client.gui.widget.Widget) t.children().get(1)).y + 2, 0); }
    public static void nave() { TelaNave.abrir(); }
    public static void desejos() { TelaDesejos.abrir(0, false, 1, new java.util.ArrayList<>()); }
    public static void porunga() { TelaDesejos.abrir(0, true, 3, new java.util.ArrayList<>()); }
    public static void mirar() { Mira.soltar(); mc.player.rotationPitch = 0; for (net.minecraft.entity.Entity e : mc.world.getAllEntities()) if (e instanceof com.jinryuu.dragonblockc.LutadorEntity) mc.player.lookAt(net.minecraft.command.arguments.EntityAnchorArgument.Type.EYES, e.getEyePosition(1)); Mira.alternar(mc.player); System.out.println("TESTE MIRA " + Mira.alvo()); }
    public static void desenhoMira(int i) { Ajustes.mudar(Ajustes.MIRA, i); }
    /** Aperta o n-esimo botao sem texto. */
    public static void sinal(int n) { int k = 0; for (net.minecraft.client.gui.IGuiEventListener w : mc.currentScreen.children()) if (w instanceof Botao && ((Botao) w).getMessage().isEmpty() && k++ == n) { ((Botao) w).mouseClicked(((Botao) w).x + 2, ((Botao) w).y + 2, 0); return; } }
    public static void hud(int e, int c) { Ajustes.mudar(Ajustes.ENERGIA, e); Ajustes.mudar(Ajustes.CORPO, c); }
    public static void scouter() { Scouter.trocar(mc); }
    public static void voar() { Voo.tecla(mc.player); }
    public static boolean voando() { return Voo.voando(mc.player); }
    public static void falas() { Efeitos.texto(true, "dragonblockc.npc.vegeta", "dbc.itemSaiySagaVeg.line2"); }

    private static void perto(int x, int n) { int k = 0; for (net.minecraft.client.gui.IGuiEventListener w : new java.util.ArrayList<>(mc.currentScreen.children())) if (w instanceof Botao && ((Botao) w).x == (mc.currentScreen.width - 256) / 2 + x && ((Botao) w).getHeight() == 10 && k++ == n) { ((Botao) w).onPress(); return; } }
    public static void sinalMais(int n) { perto(-10, n); }
    public static void lixeira(int n) { perto(243, n); }
}
