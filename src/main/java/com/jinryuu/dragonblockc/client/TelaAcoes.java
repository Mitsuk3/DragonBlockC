package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Ficha;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Habilidade;
import com.jinryuu.dragonblockc.core.Raca;
import com.jinryuu.dragonblockc.rede.PacoteAcao;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import com.jinryuu.dragonblockc.rede.PacoteComando.Tipo;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.StringTextComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * Menu de acoes (segurar X), como no original: grade de 3 x 3, o meio troca de pagina e soltar a tecla usa o que estiver sob o ponteiro.
 * Um toque curto deixa o menu aberto, para escolher com um clique ou com o dedo.
 */
class TelaAcoes extends Screen {
    private static final int W = 74, H = 34;
    private static int pagina;
    private static class Acao {
        final String nome; final int icone; final boolean ligada, pode; final Runnable faz;
        Acao(String n, int icone, boolean ligada, boolean pode, Runnable f) { nome = n; this.icone = icone; this.ligada = ligada; this.pode = pode; faz = f; }
    }
    private List<List<Acao>> paginas;
    private List<String> titulos;
    private int ticks;

    TelaAcoes() { super(new StringTextComponent("")); }

    private static String t(String k) { return I18n.format("dragonblockc.acao." + k); }
    private static Runnable acao(int a) { return () -> Rede.CANAL.sendToServer(new PacoteAcao(a)); }
    private static Acao opcao(String k, int icone, int bit, Habilidade h) {
        boolean l = ClienteEstado.op(bit);
        return new Acao(t(k), icone, l, h == null || ClienteEstado.hab(h) > 0, () -> PacoteComando.enviar(Tipo.OPCAO, bit, l ? 0 : 1));
    }
    private static Acao abre(int p, int icone) { return new Acao(I18n.format("dragonblockc.menu." + p), icone, false, true, () -> TelaDbc.abrir(p)); }

    /** Refeito a cada tick, para mostrar o que esta ligado. */
    private void encher() {
        paginas = new ArrayList<>(); titulos = new ArrayList<>();
        Forma f = Forma.porOrdinal(ClienteEstado.forma);
        List<Acao> l = new ArrayList<>();
        l.add(new Acao(t("transformar"), 18, false, true, acao(PacoteAcao.FORMA_SUBIR)));
        l.add(new Acao(I18n.format("dragonblockc.racial." + ClienteEstado.raca), 15, false, ClienteEstado.recargaRacial <= 0, acao(PacoteAcao.RACIAL)));
        l.add(new Acao(t("descer"), 19, false, f != null, acao(PacoteAcao.FORMA_DESCER)));
        // Como no original, so aparece o que ja se aprendeu.
        if (ClienteEstado.hab(Habilidade.PROTECAO) > 0) l.add(opcao("protecao", 0, Ficha.PROTECAO, Habilidade.PROTECAO));
        if (ClienteEstado.hab(Habilidade.PUNHO) + ClienteEstado.hab(Habilidade.INFUSAO) > 0) l.add(opcao("punho", 1, Ficha.PUNHO, ClienteEstado.hab(Habilidade.PUNHO) > 0 ? Habilidade.PUNHO : Habilidade.INFUSAO));
        l.add(new Acao(t("turbo"), 4, ClienteEstado.op(Ficha.TURBO), true, acao(PacoteAcao.TURBO)));
        if (ClienteEstado.hab(Habilidade.TELEPORTE) > 0) l.add(new Acao(t("teleporte"), 22, false, true, () -> PacoteComando.enviar(Tipo.TELEPORTE, Teclas.companheiro(), 0)));
        l.add(new Acao(t("disparar"), 17, false, true, acao(PacoteAcao.DISPARAR)));
        por("combate", l);

        l = new ArrayList<>();
        for (Forma x : Forma.da(Raca.porIndice(ClienteEstado.raca))) {
            if (x.falta(ClienteEstado::hab) != null || x == Forma.SSJ4 && !TelaDbc.ficha().getCompound("formas").contains(Forma.OOZARU_DOURADO.id)) continue;
            boolean ja = TelaDbc.ficha().getCompound("formas").contains(x.id);
            l.add(new Acao(I18n.format("dragonblockc.forma." + x.id) + (ja ? " " + TelaDbc.ficha().getCompound("formas").getInt(x.id) + "%" : ""), x == Forma.KAIOKEN ? 3 : 18, f == x, true, () -> PacoteComando.enviar(Tipo.FORMA, x.ordinal(), 0)));
        }
        por("formas", l);

        l = new ArrayList<>();
        for (int i : TelaTecnicas.liberadas()) { int q = i; l.add(new Acao(TelaTecnicas.nome(i), 1000 + i, ClienteEstado.tecnica == i, true, () -> PacoteComando.enviar(Tipo.TECNICA, q, 0))); }
        por("tecnicas", l);

        l = new ArrayList<>();
        l.add(new Acao(t("lib_mais"), 2, false, true, acao(PacoteAcao.LIB_MAIS)));
        if (ClienteEstado.hab(Habilidade.FUSAO) > 0 || net.minecraft.client.Minecraft.getInstance().player.getHeldItemMainhand().getItem() == com.jinryuu.dragonblockc.ModItems.POTARA.get() || ClienteEstado.raca == Raca.NAMEKUSEIJIN.ordinal()) l.add(new Acao(t("fusao"), 23, false, true, acao(PacoteAcao.FUSAO)));
        l.add(new Acao(t("lib_menos"), 10, false, true, acao(PacoteAcao.LIB_MENOS)));
        l.add(opcao("destruicao", 7, Ficha.SEM_DESTRUICAO, null));
        l.add(new Acao(t("teste"), 12, ClienteEstado.op(Ficha.TESTE), true, () -> PacoteComando.enviar(Tipo.TESTE, ClienteEstado.op(Ficha.TESTE) ? 0 : 1, 0)));
        l.add(new Acao(t("mira"), 13, Mira.alvo() != null, true, () -> Mira.alternar(net.minecraft.client.Minecraft.getInstance().player)));
        if (ClienteEstado.hab(Habilidade.DASH) > 0) l.add(new Acao(t("dash"), 4, false, true, () -> Teclas.dash(0, 1)));
        if (ClienteEstado.hab(Habilidade.VOO) > 0) l.add(new Acao(t("voar"), 21, false, true, () -> Voo.tecla(net.minecraft.client.Minecraft.getInstance().player)));
        por("outros", l);

        l = new ArrayList<>();
        l.add(abre(TelaDbc.FICHA, -1)); l.add(abre(TelaDbc.HABILIDADES, -2)); l.add(abre(TelaDbc.TECNICAS, -3)); l.add(abre(TelaDbc.SAGA, -7));
        l.add(abre(TelaDbc.TREINO, -6)); l.add(abre(TelaDbc.GRUPO, -4)); l.add(new Acao(I18n.format("dragonblockc.espacos"), 200, false, true, () -> PacoteComando.enviar(Tipo.ESPACOS, 0, 0))); l.add(abre(TelaDbc.AJUDA, -8));
        l.add(abre(TelaDbc.AJUSTES, -9));
        por("menus", l);
        pagina = Math.floorMod(pagina, paginas.size());
    }

    private void por(String titulo, List<Acao> l) {
        for (int i = 0; i < Math.max(1, l.size()); i += 8) { paginas.add(l.subList(i, Math.min(l.size(), i + 8))); titulos.add(t("pagina." + titulo)); }
    }

    @Override protected void init() { encher(); }
    @Override public void tick() { ticks++; if (ticks % 5 == 0) encher(); }

    private int x(int c) { return width / 2 - W * 3 / 2 - 2 + c * (W + 2); }
    private int y(int l) { return height / 2 - H * 3 / 2 - 2 + l * (H + 2); }
    /** Casa sob o ponteiro (4 = meio), ou -1. */
    private int casa(double mx, double my) { for (int i = 0; i < 9; i++) if (mx >= x(i % 3) && mx < x(i % 3) + W && my >= y(i / 3) && my < y(i / 3) + H) return i; return -1; }

    private boolean usar(int c) {
        if (c < 0) return false;
        if (c == 4) { pagina = (pagina + 1) % paginas.size(); return false; }
        int i = c > 4 ? c - 1 : c;
        if (i >= paginas.get(pagina).size() || !paginas.get(pagina).get(i).pode) return false;
        minecraft.displayGuiScreen(null);
        paginas.get(pagina).get(i).faz.run();
        return true;
    }

    @Override public boolean mouseClicked(double mx, double my, int b) { if (b == 1) { pagina = Math.floorMod(pagina - 1, paginas.size()); return true; } usar(casa(mx, my)); return true; }
    @Override public boolean mouseScrolled(double mx, double my, double d) { pagina = Math.floorMod(pagina - (int) Math.signum(d), paginas.size()); return true; }

    @Override
    public boolean keyPressed(int k, int scan, int m) {
        if (Teclas.ACOES.matchesKey(k, scan)) { if (ticks > 6) onClose(); return true; }
        return super.keyPressed(k, scan, m);
    }

    @Override
    public boolean keyReleased(int k, int scan, int m) {
        if (!Teclas.ACOES.matchesKey(k, scan) || ticks <= 6) return false;
        int c = casa(minecraft.mouseHelper.getMouseX() * width / minecraft.getMainWindow().getWidth(), minecraft.mouseHelper.getMouseY() * height / minecraft.getMainWindow().getHeight());
        if (!usar(c) && c != 4) onClose();
        return true;
    }

    @Override
    public void render(int mx, int my, float parcial) {
        List<Acao> l = paginas.get(pagina);
        int sobre = casa(mx, my);
        for (int i = 0; i < 9; i++) {
            int x = x(i % 3), y = y(i / 3), k = i > 4 ? i - 1 : i;
            Acao a = i == 4 || k >= l.size() ? null : l.get(k);
            Gui.usar("button1");
            Gui.cor(i == 4 ? sobre == i ? 0xFFF0A0 : 0xFFD040 : a == null ? 0x606870 : a.ligada ? 0x90F090 : sobre == i ? 0xC8E8FF : 0x7EC3FA, a == null && i != 4 ? 0.35f : 0.88f);
            for (int q = 0; q < 2; q++) { Gui.parte(x, y + q * (H - 10), 0, 66 + q * 10, W / 2, 10); Gui.parte(x + W / 2, y + q * (H - 10), 200 - W / 2, 66 + q * 10, W / 2, 10); }
            for (int q = 10; q < H - 10; q += 10) { Gui.parte(x, y + q, 0, 71, W / 2, Math.min(10, H - 10 - q)); Gui.parte(x + W / 2, y + q, 200 - W / 2, 71, W / 2, Math.min(10, H - 10 - q)); }
            Gui.normal();
            if (i == 4) {
                texto(titulos.get(pagina), x, y + 7, 0x202020);
                texto((pagina + 1) + "/" + paginas.size() + "  >", x, y + 19, 0x404040);
            } else if (a != null) {
                desenho(a.icone, x + W / 2 - 8, y + 3, a.pode ? 1 : 0.4f);
                texto(a.nome, x, y + 22, a.pode ? 0x101828 : 0x808080);
            }
        }
        drawCenteredString(font, I18n.format("dragonblockc.acao.dica"), width / 2, y(2) + H + 6, 0xFFFFFF);
    }

    private void texto(String s, int x, int y, int cor) {
        float q = Math.max(0.55f, Math.min(1, (W - 6f) / Math.max(1, font.getStringWidth(s))));
        s = font.trimStringToWidth(s, (int) ((W - 4) / q));
        com.mojang.blaze3d.systems.RenderSystem.pushMatrix();
        com.mojang.blaze3d.systems.RenderSystem.translatef(x + (W - font.getStringWidth(s) * q) / 2f, y + (1 - q) * 4, 0);
        com.mojang.blaze3d.systems.RenderSystem.scalef(q, q, 1);
        font.drawString(s, 0, 0, cor);
        com.mojang.blaze3d.systems.RenderSystem.popMatrix();
    }

    /** 0 a 31 icons4 (estados), negativos icons3 (paginas), 200 espacos extras, 1000+ tecnica. */
    private static void desenho(int i, int x, int y, float a) {
        if (i == 200) { Gui.usar("icons3"); Gui.cor(0xFFFFFF, a); Gui.parte(x, y, 16, 0, 16, 16); Gui.normal(); return; }
        if (i >= 1000) { net.minecraft.client.gui.AbstractGui.fill(x + 1, y + 1, x + 14, y + 14, 0xFF202838); TelaTecnicas.icone(TelaTecnicas.golpe(i - 1000), x + 3, y + 3); return; }
        Gui.usar(i < 0 ? "icons3" : "icons4");
        Gui.cor(0xFFFFFF, a);
        if (i < 0) Gui.parte(x, y, -i * 16, 0, 16, 16); else Gui.parte(x, y, i % 16 * 16, i / 16 * 16, 16, 16);
        Gui.normal();
    }

    @Override public boolean isPauseScreen() { return false; }
}
