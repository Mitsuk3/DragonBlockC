package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.mundo.ModMundos;
import com.jinryuu.dragonblockc.mundo.ModNamek;
import com.jinryuu.dragonblockc.rede.PacoteViagem;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/** Por dentro da Nave Espacial: o painel verde do original, com Selecionar, Ligar/Desligar e OK. Tocar num destino tambem o escolhe. */
public class TelaNave extends Screen {
    private static final String[] PLANETAS = {"terra", "namek", "vegeta"};
    private static final int AMARELO = 0xFFFF55, CARREGA = 20;
    /** -1 desligado, 0 ligando, 1 menu, 2 destinos. */
    private int estado = -1, tempo, escolha;
    private final List<Integer> destinos = new ArrayList<>();
    private Botao a, b, c;

    private TelaNave() { super(new StringTextComponent("")); }

    public static void abrir() { Minecraft.getInstance().displayGuiScreen(new TelaNave()); }

    private static String t(String k) { return I18n.format("dragonblockc.nave." + k); }
    private static String planeta(int i) { return I18n.format("dragonblockc.lugar." + PLANETAS[i]); }
    private static int aqui(World w) { return ModNamek.ehNamek(w) ? 1 : ModMundos.ehVegeta(w) ? 2 : w.getDimension().isSurfaceWorld() ? 0 : -1; }

    @Override
    protected void init() {
        int x = width / 2, y = height / 2, onde = aqui(Minecraft.getInstance().world);
        destinos.clear();
        for (int i = 0; i < PLANETAS.length; i++) if (i != onde && onde >= 0) destinos.add(i);
        a = addButton(Botao.nave(x - 90, y + 29, 50, 15, false, "", q -> { if (estado == 2) escolha = (escolha + 1) % (destinos.size() + 1); }));
        b = addButton(Botao.nave(x - 35, y + 29, 30, 15, true, "", q -> { if (estado >= 0) onClose(); else { estado = 0; tempo = CARREGA; rotulos(); } }));
        c = addButton(Botao.nave(x, y + 29, 50, 15, false, "", q -> ok()));
        rotulos();
    }

    private void rotulos() {
        boolean menu = estado > 0;
        a.setMessage(menu ? t("selecionar") : ""); b.setMessage(estado == 0 ? "" : t(menu ? "desligar" : "ligar")); c.setMessage(menu ? "OK" : "");
        a.active = estado == 2; c.active = menu;
    }

    private void ok() {
        if (estado == 1) { estado = 2; escolha = 0; }
        else if (estado == 2) {
            if (escolha > 0 && escolha <= destinos.size()) {
                Rede.CANAL.sendToServer(new PacoteViagem(destinos.get(escolha - 1)));
                Minecraft.getInstance().displayGuiScreen(null);
                return;
            }
            estado = 1; escolha = 0;
        }
        rotulos();
    }

    @Override public void tick() { if (estado == 0 && --tempo <= 0) { estado = 1; rotulos(); } }

    @Override
    public boolean mouseClicked(double mx, double my, int q) {
        int x = width / 2, y = height / 2;
        if (mx >= x - 80 && mx < x + 48 && estado == 1 && my >= y - 24 && my < y - 8) { ok(); return true; }
        int l = (int) Math.floor((my - (y - 31)) / 11);
        if (mx >= x - 80 && mx < x + 48 && estado == 2 && l >= 0 && l <= destinos.size()) { if (escolha == l) ok(); else escolha = l; return true; }
        return super.mouseClicked(mx, my, q);
    }

    @Override
    public void render(int mx, int my, float parcial) {
        Gui.usar("spacepodgui01"); Gui.normal();
        Gui.inteira(0, 0, width, height);
        int x = width / 2, y = height / 2;
        Gui.usar("sppanel");
        Gui.parte(x - 90, y - 44, 0, estado < 0 ? 0 : 70, 140, 70);
        World m = Minecraft.getInstance().world;
        if (estado == 0) font.drawString(t("carregando"), x - 70, y - 30, 0x003000);
        else if (estado == 1) {
            font.drawStringWithShadow(t("planeta") + ": \u00a7e" + (aqui(m) < 0 ? "-" : planeta(aqui(m))), x - 80, y - 40, 0xFFFFFF);
            font.drawStringWithShadow("> " + I18n.format("dragonblockc.nave.destino"), x - 70, y - 20, 0xFFFFFF);
        } else if (estado == 2) {
            font.drawStringWithShadow(I18n.format("dragonblockc.nave.destino"), x - 80, y - 41, 0xFFFFFF);
            font.drawStringWithShadow(">", x - 70, y - 30 + escolha * 11, AMARELO);
            font.drawStringWithShadow(I18n.format("gui.back"), x - 60, y - 30, AMARELO);
            for (int i = 0; i < destinos.size(); i++) font.drawStringWithShadow(planeta(destinos.get(i)), x - 60, y - 19 + i * 11, 0xFFFFFF);
        }
        Gui.normal();
        super.render(mx, my, parcial);
    }

    @Override public boolean isPauseScreen() { return false; }
}
