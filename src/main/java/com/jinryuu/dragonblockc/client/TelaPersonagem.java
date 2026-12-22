package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Mechas;
import com.jinryuu.dragonblockc.core.Raca;
import com.jinryuu.dragonblockc.core.Visual;
import com.jinryuu.dragonblockc.rede.PacotePersonagem;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.UUID;

/** Criacao e edicao do personagem, com previa ao vivo do proprio jogador. */
public class TelaPersonagem extends Screen {
    private static final int[] PALETA = {
            0xF5C6A0, 0xE0A878, 0xB87850, 0x7A4A30, 0x4A2C1C, 0x2A201C, 0x101010, 0x606060, 0xB0B0B0, 0xFFFFFF, 0xFFE030, 0xFF9020,
            0xFF3030, 0xA01828, 0xFF80C0, 0xF2A0C0, 0xA040FF, 0x8040A0, 0x3040C0, 0x30A0FF, 0x80D8FF, 0x30D0B0, 0x55B040, 0x206020};
    private static final int LARG = 170, PASSO = 22, AMOSTRA = 14;
    private final UUID eu;
    private final Visual original, v;
    private final boolean podeTrocarRaca;
    private int alvoCor = 1;
    private boolean confirmado;

    public TelaPersonagem() {
        super(new TranslationTextComponent("dragonblockc.personagem.titulo"));
        Minecraft mc = Minecraft.getInstance();
        eu = mc.player.getUniqueID();
        original = ClienteEstado.VISUAIS.get(eu);
        v = original == null ? new Visual() : original.copiar();
        v.forma = -1;
        podeTrocarRaca = original == null || original.raca < 0 || mc.player.hasPermissionLevel(2);
        if (v.raca < 0) v.raca = 0;
    }

    private int esquerda() { return width / 2 - 20; }
    private int topo() { return Math.max(24, height / 2 - 104); }
    private int linha(int i) { return topo() + i * PASSO; }
    private int amostraX(int i) { return esquerda() + (i % 12) * AMOSTRA; }
    private int amostraY(int i) { return linha(7) + 2 + (i / 12) * AMOSTRA; }

    @Override
    protected void init() {
        ClienteEstado.VISUAIS.put(eu, v); // a previa desenha o proprio jogador com estes valores
        int x = esquerda();
        Button menos = seta(0, "<", () -> trocarRaca(-1)), mais = seta(0, ">", () -> trocarRaca(1));
        menos.active = podeTrocarRaca;
        mais.active = podeTrocarRaca;
        boolean cabelo = Visual.temCabelo(v.raca);
        if (v.mechas.isEmpty()) v.mechas = Mechas.escrever(Mechas.modelo(0, null));
        seta(2, "<", () -> v.cabelo = (v.cabelo + Visual.CABELOS) % (Visual.CABELOS + 1)).active = cabelo;
        seta(2, ">", () -> v.cabelo = (v.cabelo + 1) % (Visual.CABELOS + 1)).active = cabelo;
        seta(3, "<", () -> v.rosto = (v.rosto + Visual.ROSTOS - 1) % Visual.ROSTOS).active = v.corpo;
        seta(3, ">", () -> v.rosto = (v.rosto + 1) % Visual.ROSTOS).active = v.corpo;
        meia(4, 0, v.corpo ? "dragonblockc.personagem.corpo_mod" : "dragonblockc.personagem.corpo_skin", () -> v.corpo = !v.corpo);
        meia(4, 1, "dragonblockc.personagem.sexo." + v.feminino, () -> v.feminino = (v.feminino + 1) % 4).active = v.corpo && Visual.temFeminino(v.raca);
        addButton(new Button(x + LARG / 2 + 2, linha(5), LARG / 2 - 2, 20, I18n.format("dragonblockc.personagem.editar"), b -> Minecraft.getInstance().displayGuiScreen(new TelaCabelo(this, v)))).active = cabelo;
        meia(5, 0, v.caudaEnrolada ? "dragonblockc.personagem.cauda_enrolada" : "dragonblockc.personagem.cauda_solta",
                () -> v.caudaEnrolada = !v.caudaEnrolada).active = Visual.temCaudaSaiyajin(v.raca);
        opcao(6, "dragonblockc.personagem.cor." + alvoCor, () -> alvoCor = (alvoCor + 1) % 4);
        int y = amostraY(12) + AMOSTRA + 5;
        addButton(new Button(x, y, LARG / 2 - 2, 20, I18n.format("dragonblockc.personagem.confirmar"), b -> confirmar()));
        addButton(new Button(x + LARG / 2 + 2, y, LARG / 2 - 2, 20, I18n.format("gui.cancel"), b -> onClose()));
    }

    private Button seta(int i, String texto, Runnable acao) {
        return addButton(new Button(texto.equals("<") ? esquerda() : esquerda() + LARG - 20, linha(i), 20, 20, texto, b -> { acao.run(); refazer(); }));
    }

    private Button opcao(int i, String chave, Runnable acao) {
        return addButton(new Button(esquerda(), linha(i), LARG, 20, I18n.format(chave), b -> { acao.run(); refazer(); }));
    }

    private Button meia(int i, int lado, String chave, Runnable acao) {
        return addButton(new Button(esquerda() + lado * (LARG / 2 + 2), linha(i), LARG / 2 - 2, 20, I18n.format(chave), b -> { acao.run(); refazer(); }));
    }

    private void refazer() { init(Minecraft.getInstance(), width, height); }

    private void trocarRaca(int d) {
        int n = Raca.values().length;
        v.raca = (v.raca + d + n) % n;
        v.corPele = Visual.pelePadrao(Raca.porIndice(v.raca));
        if (v.raca == Raca.ARCOSIANO.ordinal()) { v.corCabelo = 0x8040A0; v.corOlhos = 0xA01828; } // no arcosiano, "cabelo" e a placa da cabeca
        else if (v.raca == Raca.MAJIN.ordinal()) v.corOlhos = 0xFF3030;
        else { v.corCabelo = 0x2A201C; v.corOlhos = 0x101010; }
    }

    private void confirmar() {
        confirmado = true;
        Rede.CANAL.sendToServer(new PacotePersonagem(v));
        Minecraft.getInstance().displayGuiScreen(null);
    }

    /** Chamado sempre que a tela sai: sem confirmar, volta a aparencia anterior. */
    @Override
    public void removed() {
        restaurar();
        super.removed();
    }

    void restaurar() {
        if (confirmado) return;
        if (original != null) ClienteEstado.VISUAIS.put(eu, original);
        else ClienteEstado.VISUAIS.remove(eu);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        for (int i = 0; i < PALETA.length; i++) {
            if (mx >= amostraX(i) && mx < amostraX(i) + AMOSTRA && my >= amostraY(i) && my < amostraY(i) + AMOSTRA) {
                if (alvoCor == 0) v.corPele = PALETA[i];
                else if (alvoCor == 1) v.corCabelo = PALETA[i];
                else if (alvoCor == 2) v.corOlhos = PALETA[i];
                else v.corAura = PALETA[i];
                return true;
            }
        }
        return super.mouseClicked(mx, my, botao);
    }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        int meio = esquerda() + LARG / 2;
        drawCenteredString(font, title.getFormattedText(), width / 2, topo() - 16, 0xFFDD55);
        drawCenteredString(font, I18n.format("dragonblockc.personagem.raca", I18n.format("dragonblockc.raca." + v.raca)), meio, linha(0) + 6, 0xFFFFFF);
        drawCenteredString(font, I18n.format(podeTrocarRaca ? "dragonblockc.personagem.desc." + v.raca : "dragonblockc.personagem.fixa"), meio, linha(1) + 4, 0xAAAAAA);
        String cabelo = !Visual.temCabelo(v.raca) ? "-" : v.cabelo == 0 ? I18n.format("dragonblockc.personagem.careca") : v.cabelo == Visual.CABELO_PROPRIO ? I18n.format("dragonblockc.personagem.proprio") : String.valueOf(v.cabelo);
        drawCenteredString(font, I18n.format("dragonblockc.personagem.cabelo", cabelo), meio, linha(2) + 6, 0xFFFFFF);
        drawCenteredString(font, I18n.format("dragonblockc.personagem.rosto", v.rosto + 1), meio, linha(3) + 6, 0xFFFFFF);
        int atual = alvoCor == 0 ? v.corPele : alvoCor == 1 ? v.corCabelo : alvoCor == 2 ? v.corOlhos : v.corAura;
        for (int i = 0; i < PALETA.length; i++) {
            int x = amostraX(i), y = amostraY(i);
            fill(x, y, x + AMOSTRA, y + AMOSTRA, PALETA[i] == atual ? 0xFFFFFFFF : 0xFF000000);
            fill(x + 1, y + 1, x + AMOSTRA - 1, y + AMOSTRA - 1, 0xFF000000 | PALETA[i]);
        }
        int ly = topo() + 172; // dons da raca, embaixo da previa
        for (String l : font.listFormattedStringToWidth(I18n.format("dragonblockc.raca." + v.raca + ".desc"), 124)) {
            font.drawStringWithShadow(l, esquerda() - 130, ly, 0xC0E0FF);
            ly += 9;
        }
        super.render(mx, my, parcial);
        int px = esquerda() - 65, py = topo() + 165;
        v.carregando = alvoCor == 3; // mostra a aura enquanto ela e pintada
        InventoryScreen.drawEntityOnScreen(px, py, 65, (float) px - mx, (float) (py - 105) - my, Minecraft.getInstance().player);
        v.carregando = false;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
