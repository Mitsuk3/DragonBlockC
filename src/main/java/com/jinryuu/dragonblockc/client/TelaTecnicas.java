package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.ki.Golpe;
import com.jinryuu.dragonblockc.ki.TecnicasKi;
import com.jinryuu.dragonblockc.ki.TecnicasProprias;
import com.jinryuu.dragonblockc.rede.PacoteEditarTecnica;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.List;

/** Tecnicas criadas (tecla U): escolher, editar, apagar ou criar outra. */
public class TelaTecnicas extends Screen {
    private static final int COL = 190;
    private List<Golpe> vista;
    /** Apagar pede um segundo clique. */
    private int certeza = -1;

    public TelaTecnicas() { super(new TranslationTextComponent("dragonblockc.tecnicas.titulo")); }

    private int x(int i) { return width / 2 + (i % 2 == 0 ? -COL - 2 : 2); }
    private int y(int i) { return Math.max(34, height / 2 - 84) + i / 2 * 22; }

    @Override
    protected void init() {
        vista = ClienteEstado.tecnicas;
        for (int i = 0; i < vista.size(); i++) {
            int qual = i;
            Golpe g = vista.get(i);
            boolean usada = ClienteEstado.tecnica == TecnicasKi.PROPRIA + i;
            addButton(new Button(x(i) + 14, y(i), COL - 60, 20, (usada ? "> " : "") + g.nome, b -> { enviar(PacoteEditarTecnica.ESCOLHER, qual); Minecraft.getInstance().displayGuiScreen(null); }));
            addButton(new Button(x(i) + COL - 45, y(i), 22, 20, "...", b -> Minecraft.getInstance().displayGuiScreen(new TelaEditorTecnica(this, qual, g.copiar()))));
            addButton(new Button(x(i) + COL - 22, y(i), 22, 20, certeza == i ? "?" : "X", b -> {
                if (certeza == qual) { enviar(PacoteEditarTecnica.APAGAR, qual); certeza = -1; } else certeza = qual;
                init(Minecraft.getInstance(), width, height);
            }));
        }
        int b = y(Math.max(2, TecnicasProprias.MAXIMO)) + 6;
        addButton(new Button(width / 2 - COL - 2, b, COL, 20, I18n.format("dragonblockc.tecnicas.nova"), q -> Minecraft.getInstance().displayGuiScreen(new TelaEditorTecnica(this, -1, new Golpe().calcular()))))
                .active = vista.size() < TecnicasProprias.MAXIMO;
        addButton(new Button(width / 2 + 2, b, COL, 20, I18n.format("gui.done"), q -> onClose()));
    }

    private static void enviar(int acao, int qual) { Rede.CANAL.sendToServer(new PacoteEditarTecnica(acao, qual, null)); }

    /** A resposta do servidor troca a lista inteira. */
    @Override
    public void tick() { if (vista != ClienteEstado.tecnicas) init(Minecraft.getInstance(), width, height); }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        drawCenteredString(font, title.getFormattedText(), width / 2, 12, 0xFFDD55);
        drawCenteredString(font, I18n.format(vista.isEmpty() ? "dragonblockc.tecnicas.vazia" : certeza >= 0 ? "dragonblockc.tecnicas.certeza" : "dragonblockc.tecnicas.ajuda"), width / 2, 23, 0xAAAAAA);
        for (int i = 0; i < vista.size(); i++) {
            fill(x(i), y(i) + 4, x(i) + 12, y(i) + 16, 0xFF000000);
            fill(x(i) + 1, y(i) + 5, x(i) + 11, y(i) + 15, 0xFF000000 | vista.get(i).cor);
            fill(x(i) + 4, y(i) + 8, x(i) + 8, y(i) + 12, 0xFF000000 | vista.get(i).corNucleo());
        }
        super.render(mx, my, parcial);
    }

    @Override public boolean isPauseScreen() { return false; }
}
