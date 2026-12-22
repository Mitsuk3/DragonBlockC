package com.jinryuu.dragonblockc.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.button.Button;

/** Botoes do JRMCore: faixa clara tingida, aba, so texto, setas, "+", lixeira e os icones do menu. */
class Botao extends Button {
    enum Estilo { FAIXA, ABA, TEXTO, ICONE, MENU, DBC, NAVE }
    private final Estilo estilo;
    private int u, v, passo, cor = 0x7EC3FA;
    /** Marcado (aba aberta, opcao escolhida). */
    boolean ligado;
    String dica;

    Botao(int x, int y, int w, int h, String t, IPressable p) { this(Estilo.FAIXA, x, y, w, h, t, p); }
    private Botao(Estilo e, int x, int y, int w, int h, String t, IPressable p) { super(x, y, w, h, t, p); estilo = e; }

    static Botao aba(int x, int y, int w, String t, boolean aberta, IPressable p) { Botao b = new Botao(Estilo.ABA, x, y, w, 20, t, p); b.ligado = aberta; return b; }
    static Botao texto(int x, int y, String t, IPressable p) { return new Botao(Estilo.TEXTO, x, y, Minecraft.getInstance().fontRenderer.getStringWidth(t) + 2, 10, t, p); }
    /** Botoes vermelhos do DBC (dialogos, nave, desejos). */
    static Botao dbc(int x, int y, int w, int h, String t, IPressable p) { return new Botao(Estilo.DBC, x, y, w, h, t, p); }

    /** Botoes do painel da nave: verdes, e o de ligar vermelho. */
    static Botao nave(int x, int y, int w, int h, boolean vermelho, String t, IPressable p) { Botao b = new Botao(Estilo.NAVE, x, y, w, h, t, p); b.ligado = vermelho; return b; }

    private static Botao icone(int x, int y, int w, int h, int u, int v, int passo, IPressable p) {
        Botao b = new Botao(Estilo.ICONE, x, y, w, h, "", p);
        b.u = u; b.v = v; b.passo = passo;
        return b;
    }
    /** < > ^ v x o + e a lixeira, nos desenhos originais de 10 e 15 pixels. */
    static Botao sinal(int x, int y, char c, boolean grande, IPressable p) {
        if (grande) {
            int u = c == '<' ? 0 : c == '>' ? 15 : c == '^' || c == 'x' ? 120 : 135;
            return icone(x, y, 15, 15, u, c == '^' || c == 'v' ? 91 : 0, 15, p);
        }
        switch (c) {
            case '+': return icone(x, y, 10, 10, 0, 106, 10, p);
            case '-': return icone(x, y, 10, 10, 50, 106, 10, p);
            default: return icone(x, y, 10, 10, c == '<' ? 30 : c == '>' ? 40 : c == '^' ? 50 : c == 'v' ? 60 : c == '«' ? 70 : c == '»' ? 80 : c == 'x' ? 150 : c == 'o' ? 160 : 170, 5, 10, p);
        }
    }
    /** Icone da barra do menu (icons3.png). */
    static Botao menu(int x, int y, int qual, boolean aberta, String dica, IPressable p) {
        Botao b = new Botao(Estilo.MENU, x, y, 20, 20, "", p);
        b.u = qual * 16; b.ligado = aberta; b.dica = dica;
        return b;
    }
    Botao cor(int c) { cor = c; return this; }
    Botao dica(String d) { dica = d; return this; }

    @Override
    public void renderButton(int mx, int my, float parcial) {
        Minecraft mc = Minecraft.getInstance();
        int s = !active ? 0 : isHovered() ? 2 : 1;
        switch (estilo) {
            case FAIXA: case DBC: {
                Gui.usar(estilo == Estilo.DBC ? "guibutton01" : "button1");
                if (estilo == Estilo.DBC) Gui.normal(); else Gui.cor(!active ? 0xFFFFFF : s == 2 ? 0x90F090 : ligado ? 0xFFE070 : cor, 1);
                int m = width / 2;
                for (int dy = 0; dy < height; dy += 10) { // alturas diferentes de 20 usam so as bordas
                    int alto = dy == 0 ? Math.min(10, height) : height - 10, vy = 46 + s * 20 + (dy == 0 ? 0 : 20 - alto);
                    if (dy > 0 && dy + 10 < height) continue;
                    int yy = dy == 0 ? y : y + 10;
                    Gui.parte(x, yy, 0, vy, m, alto);
                    Gui.parte(x + m, yy, 200 - (width - m), vy, width - m, alto);
                }
                String t = getMessage();
                int lt = mc.fontRenderer.getStringWidth(t);
                if (lt > width - 4) t = mc.fontRenderer.trimStringToWidth(t, width - 4);
                lt = mc.fontRenderer.getStringWidth(t);
                if (estilo == Estilo.DBC || !active) mc.fontRenderer.drawStringWithShadow(t, x + (width - lt) / 2f, y + (height - 8) / 2f, !active ? 0xA0A0A0 : s == 2 ? 0xFFFFA0 : 0xFFFFFF);
                else mc.fontRenderer.drawString(t, x + (width - lt) / 2f, y + (height - 8) / 2f, 0x101828);
                break;
            }
            case NAVE: {
                Gui.usar(ligado ? "guibutton05" : "guibutton06"); Gui.normal();
                Gui.parte(x, y, 0, 46 + s * 20, width / 2, height);
                Gui.parte(x + width / 2, y, 200 - width / 2, 46 + s * 20, width / 2, height);
                String t = getMessage();
                float q = Math.min(1, (width - 4f) / Math.max(1, mc.fontRenderer.getStringWidth(t)));
                com.mojang.blaze3d.systems.RenderSystem.pushMatrix();
                com.mojang.blaze3d.systems.RenderSystem.translatef(x + (width - mc.fontRenderer.getStringWidth(t) * q) / 2f, y + (height - 8 * q) / 2f, 0);
                com.mojang.blaze3d.systems.RenderSystem.scalef(q, q, 1);
                mc.fontRenderer.drawStringWithShadow(t, 0, 0, !active ? 0xA0A0A0 : s == 2 ? 0xFFFFA0 : 0xE0E0E0);
                com.mojang.blaze3d.systems.RenderSystem.popMatrix();
                break;
            }
            case ABA: {
                Gui.usar("button1");
                Gui.normal();
                int vy = 196 + (ligado ? 2 : s == 2 ? 1 : 0) * 20, m = width / 2;
                Gui.parte(x, y, 0, vy, m, 20);
                Gui.parte(x + m, y, 200 - (width - m), vy, width - m, 20);
                String t = mc.fontRenderer.trimStringToWidth(getMessage(), width - 4);
                mc.fontRenderer.drawString(t, x + (width - mc.fontRenderer.getStringWidth(t)) / 2f, y + 6, 0);
                break;
            }
            case TEXTO: mc.fontRenderer.drawString(getMessage(), x + 1, y + 1, !active ? 0x707070 : s == 2 ? 0x008000 : 0x0000A0); break;
            case MENU:
                Gui.usar("button1");
                Gui.cor(ligado ? 0xFFE070 : s == 2 ? 0xA8F0A8 : 0x9CCBEF, 1);
                Gui.parte(x, y, 40, 156, 20, 20);
                Gui.usar("icons3");
                Gui.normal();
                Gui.parte(x + 2, y + 2, u, 0, 16, 16);
                break;
            default:
                Gui.usar("button1");
                Gui.cor(0xFFFFFF, active ? 1 : 0.35f);
                Gui.parte(x, y, u, v + (active ? s : 1) * passo, width, height);
        }
        Gui.normal();
    }
}
