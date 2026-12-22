package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.rede.PacoteMelhorar;
import com.jinryuu.dragonblockc.rede.PacoteStatus;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TranslationTextComponent;

/** Atributos do personagem (tecla K): gastar TP e ver o que cada ponto muda. Nao ha maximo para nenhum deles. */
public class TelaStatus extends Screen {
    private static final int LARG = 300, LINHA = 19;
    private static final long[] PASSOS = {1, 10, 100, 0};
    private static final String S = "dragonblockc.status.";
    private int espera;

    public TelaStatus() { super(new TranslationTextComponent(S + "titulo")); }

    private int x() { return (width - LARG) / 2; }
    private int y() { return Math.max(16, height / 2 - 102); }
    private int linha(int i) { return y() + 30 + i * LINHA; }

    private static void pedir(int atributo, long quanto) { Rede.CANAL.sendToServer(new PacoteMelhorar(atributo, quanto)); }

    @Override
    protected void init() {
        if (ClienteEstado.status == null || espera == 0) pedir(-1, 0);
        for (int i = 0; i < 6; i++) for (int k = 0; k < PASSOS.length; k++) {
            int atributo = i;
            long quanto = PASSOS[k];
            addButton(new Button(x() + LARG - 138 + k * 34 + (k == 3 ? 2 : 0), linha(i) - 5, k == 3 ? 34 : 32, 16, quanto == 0 ? I18n.format(S + "maximo") : "+" + quanto, b -> pedir(atributo, quanto)));
        }
        int b = linha(6) + 44;
        addButton(new Button(x(), b, LARG / 2 - 2, 20, I18n.format("dragonblockc.tecnicas.titulo"), q -> Minecraft.getInstance().displayGuiScreen(new TelaTecnicas())));
        addButton(new Button(x() + LARG / 2 + 2, b, LARG / 2 - 2, 20, I18n.format("gui.done"), q -> onClose()));
    }

    @Override
    public void tick() { if (++espera % 20 == 0) pedir(-1, 0); }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        int x = x(), y = y();
        fill(x - 6, y - 4, x + LARG + 6, linha(6) + 68, 0xC0101018);
        PacoteStatus s = ClienteEstado.status;
        drawCenteredString(font, title.getFormattedText(), width / 2, y, 0xFFDD55);
        if (s != null) {
            long total = 0;
            for (long a : s.atributos) total += a;
            font.drawStringWithShadow(I18n.format("dragonblockc.raca." + ClienteEstado.raca) + "   " + I18n.format(S + "total", Efeitos.curto(total)), x, y + 12, 0xFFFFFF);
            String tp = "TP " + Efeitos.curto(ClienteEstado.tp);
            font.drawStringWithShadow(tp, x + LARG - font.getStringWidth(tp), y + 12, 0xFFDD55);
            for (int i = 0; i < 6; i++) {
                font.drawStringWithShadow(I18n.format(S + "atributo." + i), x, linha(i), 0xFFFFFF);
                font.drawStringWithShadow(Efeitos.curto(s.atributos[i]), x + 72, linha(i), 0x90FF90);
                long custo = CoreRegras.custoMelhoria(s.atributos[i], 1);
                font.drawStringWithShadow(Efeitos.curto(custo) + " TP", x + 112, linha(i), custo <= ClienteEstado.tp ? 0xFFDD55 : 0x888888);
            }
            int b = linha(6), meio = x + LARG / 2 + 4;
            font.drawStringWithShadow(I18n.format(S + "poder", Efeitos.curto(s.poder)), x, b, 0xFF9040);
            font.drawStringWithShadow(I18n.format(S + "vida", Efeitos.curto(s.vida)), meio, b, 0xFF6060);
            font.drawStringWithShadow(I18n.format(S + "golpe", Efeitos.curto(s.golpe)), x, b + 12, 0xFFFFFF);
            font.drawStringWithShadow(I18n.format(S + "ki", Efeitos.curto(s.espirito)), meio, b + 12, 0x80D8FF);
            font.drawStringWithShadow(I18n.format(S + "defesa", String.format("%.1f%%", s.defesa * 100)), x, b + 24, 0xC0C0C0);
            font.drawStringWithShadow(I18n.format(S + "gravidade", Efeitos.curto(s.gravidade)), meio, b + 24, 0xC0A0FF);
        }
        super.render(mx, my, parcial);
        for (int i = 0; i < 6; i++) if (mx >= x && mx < x + 105 && my >= linha(i) - 4 && my < linha(i) + 13) renderTooltip(I18n.format(S + "ajuda." + i), mx, my);
    }

    @Override public boolean isPauseScreen() { return false; }
}
