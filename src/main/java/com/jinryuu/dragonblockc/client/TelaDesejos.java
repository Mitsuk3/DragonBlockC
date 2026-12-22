package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.Desejo;
import com.jinryuu.dragonblockc.rede.PacoteDesejo;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.StringTextComponent;

import java.util.ArrayList;
import java.util.List;

/** Janela de desejos do original: amarela (wish.png) para o Shenron, verde (wish2.png) para o Porunga, seis desejos por vez e a barra de rolagem do lado. */
public class TelaDesejos extends Screen {
    private static final String[] CORES_ID = {"branca", "azul", "vermelha", "amarela", "verde", "roxa", "rosa", "laranja"};
    private static final int[] CORES = {0xFFFFFF, 0x30A0FF, 0xFF3030, 0xFFE030, 0x40FF50, 0xA040FF, 0xFF80C0, 0xFF9020};
    private static final int L = 182, A = 191, LINHAS = 6;
    private final int entidade, restantes;
    private final boolean porunga;
    /** 0 lista de desejos, 1 cores, 2 mortos, 3 planetas. */
    private final int etapa;
    private final List<String> mortos;
    private static final String[] PLANETAS = {"terra", "namek", "vegeta"};
    private int x, y, topo;

    private static class Opcao { String nome; Runnable faz; int cor = -1; boolean pode = true; Opcao(String n, Runnable f) { nome = n; faz = f; } }
    private final List<Opcao> opcoes = new ArrayList<>();

    private TelaDesejos(int entidade, boolean porunga, int restantes, int etapa, List<String> mortos) {
        super(new StringTextComponent(porunga ? "Porunga" : "Shenron"));
        this.entidade = entidade; this.porunga = porunga; this.restantes = restantes; this.etapa = etapa; this.mortos = mortos;
        if (etapa == 1) for (int i = 0; i < CORES.length; i++) { int c = CORES[i]; Opcao o = new Opcao(I18n.format("dragonblockc.cor." + CORES_ID[i]), () -> pedir(Desejo.COR_AURA, c, "")); o.cor = c; opcoes.add(o); }
        else if (etapa == 2) for (int i = 0; i + 1 < mortos.size(); i += 2) { String id = mortos.get(i); opcoes.add(new Opcao(mortos.get(i + 1), () -> pedir(Desejo.REVIVER_OUTRO, 0, id))); }
        else if (etapa == 3) for (int i = 0; i < PLANETAS.length; i++) { int p = i; opcoes.add(new Opcao(I18n.format("dragonblockc.lugar." + PLANETAS[i]), () -> pedir(Desejo.PLANETA, p, ""))); }
        else for (Desejo d : Desejo.lista(porunga)) { Opcao o = new Opcao(I18n.format("dragonblockc.desejo." + d.id), () -> escolher(d)); o.pode = d != Desejo.REVIVER_OUTRO && d != Desejo.REVIVER_TODOS || !mortos.isEmpty(); opcoes.add(o); }
    }

    public static void abrir(int entidade, boolean porunga, int restantes, List<String> mortos) {
        Minecraft.getInstance().displayGuiScreen(new TelaDesejos(entidade, porunga, restantes, 0, mortos));
    }

    private int maximo() { return Math.max(0, opcoes.size() - LINHAS); }
    private void rolar(int d) { int t = MathHelper.clamp(topo + d, 0, maximo()); if (t != topo) { topo = t; init(minecraft, width, height); } }

    @Override
    protected void init() {
        x = (width - L) / 2; y = Math.max(2, (height - A) / 2);
        for (int i = topo; i < Math.min(opcoes.size(), topo + LINHAS); i++) {
            Opcao o = opcoes.get(i);
            int w = Math.min(L - 6, font.getStringWidth(o.nome) + 10 + (o.cor >= 0 ? 14 : 0));
            addButton(Botao.dbc(width / 2 - w / 2, y + 26 + (i - topo) * 21, w, 20, o.nome, b -> o.faz.run())).active = o.pode;
        }
        String s = I18n.format(etapa > 0 ? "gui.back" : "dragonblockc.desejo.depois");
        int w = font.getStringWidth(s) + 10;
        addButton(Botao.dbc(width / 2 - w / 2, y + 164, w, 20, s, b -> voltar()));
        if (maximo() == 0) return;
        if (topo > 0) addButton(Botao.sinal(barra(), y + 8, '^', true, b -> rolar(-1)));
        if (topo < maximo()) addButton(Botao.sinal(barra(), y + 140, 'v', true, b -> rolar(1)));
    }
    private int barra() { return Math.min(width - 17, x + L + 6); }

    @Override public boolean mouseScrolled(double mx, double my, double d) { rolar(d > 0 ? -1 : 1); return true; }
    private double arrasto;
    /** Com o dedo: a barra segue o toque, e a lista rola ao ser arrastada. */
    @Override
    public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (maximo() == 0) return false;
        if (mx >= barra() - 4) { rolar((int) Math.round((my - y - 30) / 100 * maximo()) - topo); return true; }
        arrasto -= dy;
        if (Math.abs(arrasto) >= 21) { rolar((int) Math.signum(arrasto)); arrasto = 0; }
        return true;
    }

    private void escolher(Desejo d) {
        int e = d == Desejo.COR_AURA ? 1 : d == Desejo.REVIVER_OUTRO ? 2 : d == Desejo.PLANETA ? 3 : 0;
        if (e > 0) Minecraft.getInstance().displayGuiScreen(new TelaDesejos(entidade, porunga, restantes, e, mortos));
        else pedir(d, 0, "");
    }

    private void pedir(Desejo d, int cor, String quem) {
        Rede.CANAL.sendToServer(new PacoteDesejo(entidade, d.ordinal(), cor, quem));
        Minecraft.getInstance().displayGuiScreen(null); // com desejos sobrando, o servidor reabre a tela
    }

    private void voltar() {
        if (etapa > 0) abrir(entidade, porunga, restantes, mortos);
        else Minecraft.getInstance().displayGuiScreen(null);
    }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        Gui.usar(porunga ? "wish2" : "wish"); Gui.normal();
        blit(x, y, 0, 0, L, A, 256, 300); // as duas imagens tem 256 x 300
        int cor = porunga ? 0xFFFFFF : 0;
        font.drawString(title.getFormattedText(), x + 7, y + 6, cor);
        font.drawString(I18n.format(etapa == 1 ? "dragonblockc.desejo.qual_cor" : etapa == 2 ? "dragonblockc.desejo.quem" : etapa == 3 ? "dragonblockc.nave.destino" : "dragonblockc.desejo.restantes", restantes), x + 7, y + 16, cor);
        if (maximo() > 0) { // trilho e marcador
            fill(barra() + 5, y + 26, barra() + 10, y + 137, 0xA0000000);
            int h = Math.max(12, 111 * LINHAS / opcoes.size()), yy = y + 26 + (111 - h) * topo / maximo();
            fill(barra() + 4, yy, barra() + 11, yy + h, porunga ? 0xFF20C020 : 0xFFD02020);
        }
        super.render(mx, my, parcial);
        for (int i = topo; i < Math.min(opcoes.size(), topo + LINHAS); i++) if (opcoes.get(i).cor >= 0) { int yy = y + 31 + (i - topo) * 21; fill(x + 14, yy, x + 24, yy + 10, 0xFF000000); fill(x + 15, yy + 1, x + 23, yy + 9, 0xFF000000 | opcoes.get(i).cor); }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
