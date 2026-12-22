package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.StringTextComponent;

import java.util.Random;

/** Parte comum dos minijogos: janela, vidas, nivel, pontos e o fim. */
abstract class TelaMinijogo extends net.minecraft.client.gui.screen.Screen {
    final Random sorte = new Random();
    final int jogo;
    int gl, gt, pontos, vidas = 3, ticks;
    boolean fim;

    TelaMinijogo(int jogo) { super(new StringTextComponent("")); this.jogo = jogo; }

    int nivel() { return 1 + pontos / 15; }

    @Override
    protected void init() {
        gl = (width - 256) / 2; gt = Math.max(2, (height - 180) / 2);
        addButton(new Botao(gl + 182, gt + 134, 66, 18, I18n.format("dragonblockc.treino.parar"), b -> { acabar(); TelaDbc.abrir(TelaDbc.TREINO); }));
    }

    void ponto(int n) { pontos = Math.max(0, pontos + n); }
    void perder() { if (--vidas <= 0) acabar(); som(ModSons.MOV_BLOQUEIO.get(), 0.8f); }
    void acabar() { if (fim) return; fim = true; PacoteComando.enviar(PacoteComando.Tipo.TREINO_FIM, jogo, pontos); }
    static void som(SoundEvent s, float tom) { Minecraft.getInstance().getSoundHandler().play(SimpleSound.master(s, tom)); }

    @Override public void tick() { if (!fim) { ticks++; passo(); } }
    abstract void passo();
    abstract void campo(int mx, int my, float parcial);

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        Gui.usar("training1gui"); Gui.normal();
        Gui.parte(gl, gt, 0, 0, 256, 159);
        String[] l = {"\u00a71" + I18n.format("dragonblockc.treino.jogo." + jogo), "", I18n.format("dragonblockc.treino.pontos", pontos), I18n.format("dragonblockc.treino.fase", nivel()), I18n.format("dragonblockc.treino.vidas", Math.max(0, vidas))};
        for (int i = 0; i < l.length; i++) font.drawString(l[i], gl + 182, gt + 8 + i * 11, 0);
        int y = gt + 70;
        for (String s : font.listFormattedStringToWidth("\u00a78" + I18n.format("dragonblockc.treino.jogo." + jogo + ".curta"), 68)) { font.drawString(s, gl + 182, y, 0); y += 9; }
        campo(mx, my, fim ? 0 : parcial);
        if (fim) {
            fill(gl + 20, gt + 55, gl + 160, gt + 95, 0xE0000000);
            drawCenteredString(font, I18n.format("dragonblockc.treino.acabou"), gl + 90, gt + 62, 0xFFDD55);
            drawCenteredString(font, I18n.format("dragonblockc.treino.pontos", pontos), gl + 90, gt + 78, 0xFFFFFF);
        }
        super.render(mx, my, parcial);
    }

    @Override public void removed() { acabar(); super.removed(); }
    @Override public boolean isPauseScreen() { return false; }
}
