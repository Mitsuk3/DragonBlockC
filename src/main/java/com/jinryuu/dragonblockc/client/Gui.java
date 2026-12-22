package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/** Desenho com as texturas de interface do JRMCore/DBC originais. */
class Gui {
    private static final Map<String, ResourceLocation> TEX = new HashMap<>();

    static ResourceLocation tex(String n) { return TEX.computeIfAbsent(n, k -> new ResourceLocation(DragonBlockC.MODID, "textures/gui/" + k + ".png")); }
    static void usar(String n) { Minecraft.getInstance().getTextureManager().bindTexture(tex(n)); }

    static void cor(int rgb, float a) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f, a);
    }
    static void normal() { cor(0xFFFFFF, 1); }

    /** Pedaco de uma textura de 256 x 256, no tamanho original. */
    static void parte(int x, int y, int u, int v, int w, int h) { if (w > 0 && h > 0) AbstractGui.blit(x, y, u, v, w, h, 256, 256); }
    /** Textura inteira esticada. */
    static void inteira(int x, int y, int w, int h) { AbstractGui.blit(x, y, w, h, 0, 0, 1, 1, 1, 1); }

    /** Janela de cantos arredondados de qualquer tamanho, tirada de uma textura cuja janela ocupa lt x at. */
    static void janela(String n, int x, int y, int w, int h, int lt, int at) {
        usar(n);
        normal();
        int e = Math.min(w / 2, lt / 2), t = Math.min(h / 2, at / 2);
        for (int cx = 0; cx < w; ) { // laterais inteiras e o meio repetido
            int larg = Math.min(w - cx, cx < e ? e : cx >= w - e ? w - cx : Math.min(lt - 2 * 12, w - e - cx));
            int u = cx < e ? 0 : cx >= w - e ? lt - (w - cx) : 12;
            parte(x + cx, y, u, 0, larg, t);
            for (int cy = t; cy < h - t; cy += 40) parte(x + cx, y + cy, u, at / 2 - 20, larg, Math.min(40, h - t - cy));
            parte(x + cx, y + h - t, u, at - t, larg, t);
            cx += larg;
        }
    }

    static int texto(FontRenderer f, String t, int x, int y, int cor) { return f.drawString(t, x, y, cor); }

    /** Encolhe so o que nao couber em w. */
    static void cabe(FontRenderer f, String t, int x, int y, int w, int cor) {
        float q = Math.min(1, w / (float) Math.max(1, f.getStringWidth(t)));
        RenderSystem.pushMatrix();
        RenderSystem.translatef(x, y + (1 - q) * 4, 0);
        RenderSystem.scalef(q, q, 1);
        f.drawString(t, 0, 0, cor);
        RenderSystem.popMatrix();
    }

    /** Numero curto com contorno, como nas barras originais. */
    static void contorno(FontRenderer f, String t, float x, float y, int cor, int fora) {
        f.drawString(t, x + 1, y, fora); f.drawString(t, x - 1, y, fora); f.drawString(t, x, y + 1, fora); f.drawString(t, x, y - 1, fora);
        f.drawString(t, x, y, cor);
    }
}
