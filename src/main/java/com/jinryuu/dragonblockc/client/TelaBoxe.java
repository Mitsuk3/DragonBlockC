package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.ModSons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.GameSettings;
import net.minecraft.client.settings.KeyBinding;

import java.util.ArrayList;
import java.util.List;

/** Boxe Aereo: as teclas chegam pela direita; aperte a certa (ou toque nela, embaixo) quando estiver dentro do quadro. */
class TelaBoxe extends TelaMinijogo {
    private static class Nota { float x; int tecla; }
    private final List<Nota> notas = new ArrayList<>();
    private int combo, golpe;

    TelaBoxe() { super(1); }

    private float veloz() { return 1.6f + nivel() * 0.28f; }

    @Override
    protected void init() { super.init(); }

    @Override
    void passo() {
        if (golpe > 0) golpe--;
        if (ticks % Math.max(9, 26 - nivel() * 2) == 1) { Nota n = new Nota(); n.x = 156; n.tecla = sorte.nextInt(4); notas.add(n); }
        for (Nota n : notas) n.x -= veloz();
        if (!notas.isEmpty() && notas.get(0).x < -8) { notas.remove(0); combo = 0; perder(); }
    }

    private void apertar(int t) {
        if (fim) return;
        for (int i = 0; i < notas.size(); i++) {
            Nota n = notas.get(i);
            if (n.x > 18) break;
            notas.remove(i);
            if (n.tecla == t) {
                combo++; golpe = 5;
                ponto(1 + Math.min(3, combo / 8));
                som(combo % 8 == 0 ? ModSons.LUTA_FINALIZADOR.get() : ModSons.LUTA_SOCO.get(), 0.9f + combo % 8 * 0.04f);
            } else { combo = 0; perder(); }
            return;
        }
        combo = 0;
    }

    @Override
    public boolean keyPressed(int k, int scan, int m) {
        GameSettings g = Minecraft.getInstance().gameSettings;
        KeyBinding[] t = {g.keyBindForward, g.keyBindLeft, g.keyBindBack, g.keyBindRight};
        for (int i = 0; i < 4; i++) if (t[i].matchesKey(k, scan) || k == "WASD".charAt(i)) { apertar(i); return true; }
        return super.keyPressed(k, scan, m);
    }

    private int bx(int i) { return gl + 14 + i * 40; }
    @Override
    public boolean mouseClicked(double x, double y, int b) {
        for (int i = 0; i < 4; i++) if (x >= bx(i) && x < bx(i) + 34 && y >= gt + 112 && y < gt + 150) { apertar(i); return true; }
        return super.mouseClicked(x, y, b);
    }

    @Override
    void campo(int mx, int my, float parcial) {
        int y = gt + 50;
        fill(gl + 8, gt + 20, gl + 174, gt + 100, 0xFF182848);
        Gui.usar("training1"); Gui.normal();
        Gui.parte(gl + 12, y, 0, 202, 22, 22);
        Gui.parte(gl + 34, y, 23, 202, 122, 22);
        Gui.parte(gl + 156, y, 23, 202, 14, 22);
        for (Nota n : notas) { int x = (int) (gl + 15 + n.x - veloz() * parcial); if (x > gl + 6 && x < gl + 158) Gui.parte(x, y + 2, 106 + n.tecla * 17, 237, 16, 19); }
        if (golpe > 0) { Gui.cor(0xFFE060, golpe / 6f); Gui.parte(gl + 12, y, 0, 202, 22, 22); Gui.normal(); }
        for (int i = 0; i < 4; i++) { // botoes grandes, para o celular
            boolean em = TelaDbc.em(mx, my, bx(i), gt + 112, 34, 38);
            net.minecraft.client.gui.AbstractGui.blit(bx(i), gt + 112, 34, 38, 174 + i * 17, 236, 16, 19, 256, 256);
            if (em) fill(bx(i), gt + 112, bx(i) + 34, gt + 150, 0x30FFFFFF);
        }
        if (combo > 1) font.drawStringWithShadow("Combo x" + combo, gl + 14, gt + 26, combo >= 8 ? 0xFFD040 : 0xFFFFFF);
    }
}
