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
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.UUID;

/** Criacao e edicao do personagem, na janela original: previa a esquerda e, a direita, uma opcao por linha com setas dos dois lados. */
public class TelaPersonagem extends Screen {
    private static final int[] PALETA = {
            0xF5C6A0, 0xE0A878, 0xB87850, 0x7A4A30, 0x4A2C1C, 0x2A201C, 0x101010, 0x606060, 0xB0B0B0, 0xFFFFFF, 0xFFE030, 0xFF9020,
            0xFF3030, 0xA01828, 0xFF80C0, 0xF2A0C0, 0xC8A8E0, 0x8040A0, 0x3040C0, 0x30A0FF, 0x80D8FF, 0x30D0B0, 0x55B040, 0x206020};
    private static final int L = 300, A = 196, LINHA = 14, AMOSTRA = 14;
    private static final String P = "dragonblockc.personagem.";
    private final UUID eu;
    private final Visual original, v;
    private final boolean podeTrocarRaca;
    private int alvoCor = 1, gl, gt;
    private boolean confirmado;

    public TelaPersonagem() {
        super(new TranslationTextComponent(P + "titulo"));
        Minecraft mc = Minecraft.getInstance();
        eu = mc.player.getUniqueID();
        original = ClienteEstado.VISUAIS.get(eu);
        v = original == null ? new Visual() : original.copiar();
        v.forma = -1;
        podeTrocarRaca = original == null || original.raca < 0 || mc.player.hasPermissionLevel(2);
        if (v.raca < 0) v.raca = 0;
    }

    private int meio() { return gl + 208; }
    private int linha(int i) { return gt + 20 + i * LINHA; }
    private int amostraX(int i) { return gl + 124 + i % 12 * AMOSTRA; }
    private int amostraY(int i) { return linha(7) + 1 + i / 12 * AMOSTRA; }

    @Override
    protected void init() {
        gl = (width - L) / 2; gt = Math.max(0, (height - A) / 2);
        ClienteEstado.VISUAIS.put(eu, v); // a previa desenha o proprio jogador com estes valores
        if (v.mechas.isEmpty()) v.mechas = Mechas.escrever(Mechas.modelo(0, null));
        boolean cabelo = Visual.temCabelo(v.raca), fem = v.corpo && Visual.temFeminino(v.raca), cauda = Visual.temCaudaSaiyajin(v.raca);
        setas(0, podeTrocarRaca, this::trocarRaca);
        setas(1, true, d -> v.corpo = !v.corpo);
        setas(2, fem, d -> v.feminino = Math.floorMod(v.feminino + d, 4));
        setas(3, cabelo, d -> v.cabelo = Math.floorMod(v.cabelo + d, Visual.CABELOS + 1));
        setas(4, v.corpo, d -> v.rosto = Math.floorMod(v.rosto + d, Visual.ROSTOS));
        setas(5, cauda, d -> v.caudaEnrolada = !v.caudaEnrolada);
        setas(6, true, d -> alvoCor = Math.floorMod(alvoCor + d, 4));
        addButton(new Botao(gl + 124, amostraY(12) + AMOSTRA + 6, 168, 16, I18n.format(P + "editar"), b -> Minecraft.getInstance().displayGuiScreen(new TelaCabelo(this, v)))).active = cabelo;
        addButton(Botao.sinal(gl + 8, gt + A - 22, 'x', true, b -> onClose()));
        addButton(new Botao(gl + L - 88, gt + A - 24, 80, 18, I18n.format(P + "confirmar"), b -> confirmar()));
    }

    private interface Muda { void em(int d); }
    private void setas(int i, boolean ativa, Muda m) {
        addButton(Botao.sinal(gl + 124, linha(i) - 1, '<', false, b -> { m.em(-1); refazer(); })).active = ativa;
        addButton(Botao.sinal(gl + 282, linha(i) - 1, '>', false, b -> { m.em(1); refazer(); })).active = ativa;
    }

    private void refazer() { init(Minecraft.getInstance(), width, height); }

    private void trocarRaca(int d) {
        v.raca = Math.floorMod(v.raca + d, Raca.values().length);
        Raca r = Raca.porIndice(v.raca);
        v.corPele = Visual.pelePadrao(r);
        if (r == Raca.ARCOSIANO) { v.corCabelo = 0x8040A0; v.corOlhos = 0xA01828; } // no arcosiano, "cabelo" e a placa da cabeca
        else if (r == Raca.MAJIN) v.corOlhos = 0xFF3030;
        else if (r == Raca.KAIOSHIN) { v.corCabelo = 0xFFFFFF; v.corOlhos = 0x101010; }
        else if (r == Raca.ANDROIDE) { v.corCabelo = 0x101010; v.corOlhos = 0x30A0FF; }
        else { v.corCabelo = 0x2A201C; v.corOlhos = 0x101010; }
    }

    private void confirmar() {
        confirmado = true;
        Rede.CANAL.sendToServer(new PacotePersonagem(v));
        Minecraft.getInstance().displayGuiScreen(null);
    }

    /** Chamado sempre que a tela sai: sem confirmar, volta a aparencia anterior. */
    @Override public void removed() { restaurar(); super.removed(); }

    void restaurar() {
        if (confirmado) return;
        if (original != null) ClienteEstado.VISUAIS.put(eu, original); else ClienteEstado.VISUAIS.remove(eu);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        for (int i = 0; i < PALETA.length; i++) {
            if (mx < amostraX(i) || mx >= amostraX(i) + AMOSTRA || my < amostraY(i) || my >= amostraY(i) + AMOSTRA) continue;
            if (alvoCor == 0) v.corPele = PALETA[i];
            else if (alvoCor == 1) v.corCabelo = PALETA[i];
            else if (alvoCor == 2) v.corOlhos = PALETA[i];
            else v.corAura = PALETA[i];
            return true;
        }
        return super.mouseClicked(mx, my, botao);
    }

    private void centro(String s, int y) { s = font.trimStringToWidth(s, 146); font.drawString(s, meio() - font.getStringWidth(s) / 2f, y, 0); }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        Gui.janela("gui", gl, gt, L, A, 256, 159);
        font.drawString("\u00a71" + title.getFormattedText(), gl + 8, gt + 6, 0);
        String[] s = {I18n.format(P + "raca", I18n.format("dragonblockc.raca." + v.raca)), I18n.format(v.corpo ? P + "corpo_mod" : P + "corpo_skin"),
                Visual.temFeminino(v.raca) ? I18n.format(P + "sexo." + v.feminino) : "-",
                I18n.format(P + "cabelo", !Visual.temCabelo(v.raca) ? "-" : v.cabelo == 0 ? I18n.format(P + "careca") : v.cabelo == Visual.CABELO_PROPRIO ? I18n.format(P + "proprio") : String.valueOf(v.cabelo)),
                I18n.format(P + "rosto", v.rosto + 1), Visual.temCaudaSaiyajin(v.raca) ? I18n.format(v.caudaEnrolada ? P + "cauda_enrolada" : P + "cauda_solta") : "-", I18n.format(P + "cor." + alvoCor)};
        for (int i = 0; i < s.length; i++) centro(s[i], linha(i));
        int atual = alvoCor == 0 ? v.corPele : alvoCor == 1 ? v.corCabelo : alvoCor == 2 ? v.corOlhos : v.corAura;
        for (int i = 0; i < PALETA.length; i++) {
            int x = amostraX(i), y = amostraY(i);
            fill(x, y, x + AMOSTRA, y + AMOSTRA, PALETA[i] == atual ? 0xFFFFFFFF : 0xFF000000);
            fill(x + 1, y + 1, x + AMOSTRA - 1, y + AMOSTRA - 1, 0xFF000000 | PALETA[i]);
        }
        fill(gl + 8, gt + 18, gl + 116, gt + 122, 0xFF385878);
        fill(gl + 9, gt + 19, gl + 115, gt + 121, 0xFF6EA8D8);
        int y = gt + 125;
        for (String l : font.listFormattedStringToWidth(I18n.format(podeTrocarRaca ? "dragonblockc.raca." + v.raca + ".desc" : P + "fixa"), 112)) { if (y > gt + A - 32) break; font.drawString(l, gl + 8, y, 0x102040); y += 9; }
        super.render(mx, my, parcial);
        int px = gl + 62, py = gt + 117;
        v.carregando = alvoCor == 3; // mostra a aura enquanto ela e pintada
        InventoryScreen.drawEntityOnScreen(px, py, 46, (float) px - mx, (float) (py - 75) - my, Minecraft.getInstance().player);
        v.carregando = false;
    }

    @Override public boolean isPauseScreen() { return false; }
}
