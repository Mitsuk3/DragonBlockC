package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.ModSons;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Concentracao: pegar as bolas azuis com o ponteiro (ou o dedo), fugir das vermelhas (perdem pontos) e das pretas (tiram vida). */
class TelaConcentracao extends TelaMinijogo {
    private static final int CAMPO = 150;
    private static class Bola { float x, y, vx, vy, ax, ay; int tipo, idade; }
    private final List<Bola> bolas = new ArrayList<>();
    private int mx = -99, my = -99;

    TelaConcentracao() { super(0); }

    @Override
    void passo() {
        if (ticks % Math.max(6, 20 - nivel() * 2) == 1) {
            Bola b = new Bola();
            int r = sorte.nextInt(10);
            b.tipo = r < 6 ? 1 : r < 9 - Math.min(2, nivel() / 4) ? 0 : 2;
            double a = sorte.nextDouble() * Math.PI * 2, v = 0.6 + nivel() * 0.14 + sorte.nextDouble() * 0.6;
            b.x = b.ax = (float) (CAMPO / 2f + Math.cos(a) * 68); b.y = b.ay = (float) (CAMPO / 2f + Math.sin(a) * 68);
            double q = a + Math.PI + (sorte.nextDouble() - 0.5) * 1.3;
            b.vx = (float) (Math.cos(q) * v); b.vy = (float) (Math.sin(q) * v);
            bolas.add(b);
        }
        for (Iterator<Bola> i = bolas.iterator(); i.hasNext(); ) {
            Bola b = i.next();
            b.ax = b.x; b.ay = b.y; b.x += b.vx; b.y += b.vy; b.idade++;
            if (b.x < 5 || b.y < 5 || b.x > CAMPO - 5 || b.y > CAMPO - 5) { if (b.idade > 12) { i.remove(); continue; } }
            double dx = b.x - (mx - gl - 5), dy = b.y - (my - gt - 5);
            if (dx * dx + dy * dy > 72) continue;
            i.remove();
            if (b.tipo == 1) { ponto(1); som(ModSons.KI_RAJADA.get(), 1.4f + sorte.nextFloat() * 0.3f); }
            else if (b.tipo == 0) { ponto(-2); som(ModSons.LUTA_SOCO.get(), 1); }
            else { perder(); if (fim) return; }
        }
    }

    @Override
    void campo(int x, int y, float parcial) {
        mx = x; my = y;
        fill(gl + 5, gt + 5, gl + 5 + CAMPO, gt + 5 + CAMPO, 0xFF000000);
        fill(gl + 6, gt + 6, gl + 4 + CAMPO, gt + 4 + CAMPO, 0xFF182848);
        Gui.usar("training1"); Gui.normal();
        for (Bola b : bolas) Gui.parte((int) (gl + 5 + b.ax + (b.x - b.ax) * parcial) - 5, (int) (gt + 5 + b.ay + (b.y - b.ay) * parcial) - 5, b.idade / 3 % 6 * 10, 226 + b.tipo * 10, 10, 10);
        if (TelaDbc.em(x, y, gl + 5, gt + 5, CAMPO, CAMPO)) { Gui.cor(0x80FFFF, 0.8f); Gui.parte(x - 7, y - 7, 242, 230, 14, 14); }
        Gui.normal();
    }
}
