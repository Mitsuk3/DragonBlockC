package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.ki.Golpe;
import com.jinryuu.dragonblockc.ki.SonsKi;
import com.jinryuu.dragonblockc.ki.TecnicasProprias;
import com.jinryuu.dragonblockc.rede.PacoteEditarTecnica;
import com.jinryuu.dragonblockc.rede.Rede;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.Vector3f;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.IntConsumer;

/** Criador de tecnicas: seis abas, com o personagem na pose e o poder se formando e saindo ao lado. */
public class TelaEditorTecnica extends Screen {
    private static final int LARG = 196, LINHA = 21, AMOSTRA = 16;
    private static final String C = "dragonblockc.golpe.";
    private static final String[] ABAS = {"forma", "lancar", "caminho", "dano", "cor", "nome"};
    private static final int[] PALETA = {0xFFFFFF, 0xB0B0B0, 0x505050, 0x181818, 0xFFF080, 0xFFE030, 0xFF9020, 0xFF5010, 0xFF3030, 0xA01828, 0xFF80C0, 0xFF40FF,
            0xC050FF, 0x8030D0, 0x4030C0, 0x3060FF, 0x30A0FF, 0x50C8FF, 0x80F0FF, 0x30E0B0, 0x40FF60, 0x80FF30, 0x208030, 0x806030};
    /** Pose mostrada no proprio jogador enquanto a tela esta aberta (lida por Anim), ou -1. */
    static int pose = -1;

    private final TelaTecnicas pai;
    private final int qual;
    private final Golpe g, antes;
    private int aba, idade;
    private boolean nucleo;
    private TextFieldWidget nome, grito;

    TelaEditorTecnica(TelaTecnicas pai, int qual, Golpe g) {
        super(new TranslationTextComponent("dragonblockc.tecnicas.titulo"));
        this.pai = pai;
        this.qual = qual;
        this.g = g;
        antes = qual < 0 ? null : g.copiar();
    }

    private int x() { return Math.max(width / 2 - 10, 128); }
    private int y() { return Math.max(4, height / 2 - 112); }
    private int linha(int i) { return y() + 24 + i * LINHA; }

    @Override
    protected void init() {
        guardarTexto();
        nome = grito = null;
        g.calcular();
        int larg = LARG / 3;
        for (int i = 0; i < ABAS.length; i++) {
            int a = i;
            addButton(new Botao(x() - 126 + i * 54, y(), 53, 18, I18n.format(C + "aba." + ABAS[i]), b -> { guardarTexto(); aba = a; refazer(); })).active = i != aba;
        }
        switch (aba) {
            case 0:
                lista(0, "tipo", Golpe.Tipo.values(), g.tipo, i -> g.tipo = Golpe.Tipo.values()[i]);
                lista(1, "estilo", Golpe.Estilo.values(), g.estilo, i -> g.estilo = Golpe.Estilo.values()[i]);
                nivel(2, "tamanho", g.nTamanho, 1, Golpe.NIVEL, i -> g.nTamanho = i);
                if (!g.noCorpo()) {
                    nivel(3, "tiros", g.tiros, 1, Golpe.TIROS, i -> g.tiros = i);
                    nivel(4, "espalha", g.nEspalha, 0, Golpe.NIVEL, i -> g.nEspalha = i);
                    marca(5, "perfura", g.perfura, () -> g.perfura = !g.perfura);
                }
                break;
            case 1:
                lista(0, "lancamento", Golpe.Lancamento.values(), g.lancamento, i -> g.lancamento = Golpe.Lancamento.values()[i]);
                nivel(1, "preparo", g.nPreparo, 0, Golpe.NIVEL, i -> g.nPreparo = i);
                marca(2, "andar", g.andar, () -> g.andar = !g.andar);
                marca(3, "aparecer", g.aparecer, () -> g.aparecer = !g.aparecer);
                som(4, "som_carga", SonsKi.CARGA, g.somCarga, i -> { g.somCarga = i; tocar(g.somDaCarga()); });
                som(5, "som_disparo", SonsKi.DISPARO, g.somDisparo, i -> { g.somDisparo = i; tocar(g.somDoDisparo()); });
                break;
            case 2:
                if (!g.noCorpo()) lista(0, "trajetoria", Golpe.Trajetoria.values(), g.trajetoria, i -> g.trajetoria = Golpe.Trajetoria.values()[i]);
                nivel(1, "velocidade", g.nVelocidade, 1, Golpe.NIVEL, i -> g.nVelocidade = i);
                nivel(2, "alcance", g.nAlcance, 1, Golpe.NIVEL, i -> g.nAlcance = i);
                marca(3, "quebra", g.quebra, () -> g.quebra = !g.quebra);
                break;
            case 3:
                nivel(0, "dano", g.nDano, 1, Golpe.NIVEL, i -> g.nDano = i);
                nivel(1, "explosao", g.nExplosao, 0, Golpe.NIVEL, i -> g.nExplosao = i);
                lista(2, "efeito", Golpe.Efeito.values(), g.efeito, i -> g.efeito = Golpe.Efeito.values()[i]);
                break;
            case 4:
                addButton(new Botao(x(), linha(0), LARG / 2 - 1, 20, I18n.format(C + "cor_fora"), b -> { nucleo = false; refazer(); })).active = nucleo;
                addButton(new Botao(x() + LARG / 2 + 1, linha(0), LARG / 2 - 1, 20, I18n.format(C + "cor_nucleo"), b -> { nucleo = true; refazer(); })).active = !nucleo;
                if (nucleo) addButton(new Botao(x(), linha(4), LARG, 20, I18n.format(C + "cor_auto"), b -> { g.nucleo = -1; refazer(); })).active = g.nucleo >= 0;
                break;
            default:
                nome = campo(1, g.nome, Golpe.NOME);
                grito = campo(3, g.grito, Golpe.GRITO);
        }
        int b = linha(6) + 34;
        addButton(new Botao(x(), b, LARG / 2 - 1, 20, I18n.format(qual < 0 ? C + "criar" : C + "salvar"), q -> salvar())).active = podeSalvar();
        addButton(new Botao(x() + LARG / 2 + 1, b, LARG / 2 - 21, 20, I18n.format("gui.cancel"), q -> onClose()));
        addButton(new Botao(x() + LARG - 18, b, 18, 20, "?", q -> Ajustes.mudar(Ajustes.DICAS, !Ajustes.DICAS.get())).dica(I18n.format(C + "dica")));
    }

    private TextFieldWidget campo(int i, String texto, int max) {
        TextFieldWidget t = new TextFieldWidget(font, x() + 1, linha(i) - 6, LARG - 2, 18, "");
        t.setMaxStringLength(max);
        t.setText(texto);
        return addButton(t);
    }

    private void guardarTexto() {
        if (nome != null) g.nome = nome.getText().trim();
        if (grito != null) g.grito = grito.getText().trim();
    }

    private void refazer() { init(Minecraft.getInstance(), width, height); }

    private void seta(int i, int lado, String t, Runnable r, boolean ativa) {
        addButton(new Botao(lado == 0 ? x() + 76 : x() + LARG - 18, linha(i), 18, 18, t, b -> { r.run(); refazer(); })).active = ativa;
    }

    private <T extends Enum<T>> void lista(int i, String id, T[] v, T atual, IntConsumer muda) {
        int n = v.length, o = atual.ordinal();
        seta(i, 0, "<", () -> muda.accept((o + n - 1) % n), true);
        seta(i, 1, ">", () -> muda.accept((o + 1) % n), true);
    }

    private void som(int i, String id, String[] v, int o, IntConsumer muda) {
        seta(i, 0, "<", () -> muda.accept((o + v.length - 1) % v.length), true);
        seta(i, 1, ">", () -> muda.accept((o + 1) % v.length), true);
    }

    private void nivel(int i, String id, int o, int min, int max, IntConsumer muda) {
        seta(i, 0, "-", () -> muda.accept(Math.max(min, o - 1)), o > min);
        seta(i, 1, "+", () -> muda.accept(Math.min(max, o + 1)), o < max);
    }

    private void marca(int i, String id, boolean sim, Runnable troca) {
        addButton(new Botao(x() + 76, linha(i), LARG - 76, 18, I18n.format(sim ? "gui.yes" : "gui.no"), b -> { troca.run(); refazer(); }));
    }

    private static void tocar(SoundEvent s) { if (s != null) Minecraft.getInstance().player.playSound(s, 0.7f, 1.0f); }

    private long preco() { return Minecraft.getInstance().player.isCreative() ? 0 : TecnicasProprias.preco(g, antes); }
    private boolean podeSalvar() { return ClienteEstado.tp >= preco(); }

    private void salvar() {
        guardarTexto();
        Rede.CANAL.sendToServer(new PacoteEditarTecnica(PacoteEditarTecnica.SALVAR, qual, g));
        Minecraft.getInstance().displayGuiScreen(pai);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        if (aba == 4) for (int i = 0; i < PALETA.length; i++) {
            int cx = x() + 2 + i % 12 * AMOSTRA, cy = linha(1) + 8 + i / 12 * AMOSTRA;
            if (mx < cx || mx >= cx + AMOSTRA || my < cy || my >= cy + AMOSTRA) continue;
            if (nucleo) g.nucleo = PALETA[i]; else g.cor = PALETA[i];
            refazer();
            return true;
        }
        return super.mouseClicked(mx, my, botao);
    }

    @Override
    public void tick() {
        idade++;
        if (nome != null) nome.tick();
        if (grito != null) grito.tick();
    }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        int x = x();
        Gui.janela("gui", x - 132, y() + 16, 128, linha(6) + 42 - y(), 256, 159);
        fill(x - 127, y() + 21, x - 9, y() + 196, 0xFF182030);
        previa();
        Gui.janela("gui", x - 6, y() + 16, LARG + 12, linha(6) + 42 - y(), 256, 159);
        if (Ajustes.DICAS.get()) { // tutorial: o que decidir em cada aba
            int dy = 2 + y() + 20;
            for (String s : font.listFormattedStringToWidth(I18n.format(C + "dica." + ABAS[aba]), 112)) { font.drawStringWithShadow(s, x - 124, dy, 0xFFE890); dy += 9; }
        }
        switch (aba) {
            case 0:
                valor(0, "tipo", nomeDe("tipo", g.tipo)); valor(1, "estilo", nomeDe("estilo", g.estilo)); valor(2, "tamanho", "" + g.nTamanho);
                if (!g.noCorpo()) { valor(3, "tiros", "" + g.tiros); valor(4, "espalha", "" + g.nEspalha); rotulo(5, "perfura"); }
                break;
            case 1:
                valor(0, "lancamento", nomeDe("lancamento", g.lancamento)); valor(1, "preparo", String.format("%.1f s", g.preparo / 20.0)); rotulo(2, "andar"); rotulo(3, "aparecer");
                valor(4, "som_carga", I18n.format("dragonblockc.som." + SonsKi.CARGA[g.somCarga])); valor(5, "som_disparo", I18n.format("dragonblockc.som." + SonsKi.DISPARO[g.somDisparo]));
                break;
            case 2:
                if (!g.noCorpo()) valor(0, "trajetoria", nomeDe("trajetoria", g.trajetoria));
                valor(1, "velocidade", "" + g.nVelocidade); valor(2, "alcance", "" + g.nAlcance); rotulo(3, "quebra");
                break;
            case 3: valor(0, "dano", "" + g.nDano); valor(1, "explosao", "" + g.nExplosao); valor(2, "efeito", nomeDe("efeito", g.efeito)); break;
            case 4:
                for (int i = 0; i < PALETA.length; i++) {
                    int cx = x + 2 + i % 12 * AMOSTRA, cy = linha(1) + 8 + i / 12 * AMOSTRA;
                    fill(cx, cy, cx + AMOSTRA, cy + AMOSTRA, PALETA[i] == (nucleo ? g.nucleo : g.cor) ? 0xFFFFFFFF : 0xFF000000);
                    fill(cx + 1, cy + 1, cx + AMOSTRA - 1, cy + AMOSTRA - 1, 0xFF000000 | PALETA[i]);
                }
                break;
            default:
                font.drawString(I18n.format(C + "nome"), x, linha(0) + 4, 0);
                font.drawString(I18n.format(C + "grito"), x, linha(2) + 4, 0);
                int gy = linha(4) - 2;
                for (String s : font.listFormattedStringToWidth(I18n.format(C + "grito_ajuda"), LARG)) { font.drawString(s, x, gy, 0x404040); gy += 10; }
        }
        int b = linha(6);
        font.drawString(I18n.format(C + "resumo", String.format("%.1f", g.dano * g.tiros), Math.round(g.custo * 100), String.format("%.1f", g.recarga / 20.0)), x, b, 0x003080);
        font.drawString(I18n.format(C + "exige", g.pontos()), x, b + 11, 0x303030);
        font.drawString(I18n.format(C + "preco", preco(), Efeitos.curto(ClienteEstado.tp)), x, b + 22, podeSalvar() ? 0x006000 : 0xA00000);
        super.render(mx, my, parcial);
    }

    private static String nomeDe(String grupo, Enum<?> e) { return I18n.format(C + grupo + "." + e.name().toLowerCase(Locale.ROOT)); }
    private void rotulo(int i, String id) { font.drawString(I18n.format(C + id), x(), linha(i) + 5, 0); }
    private void valor(int i, String id, String v) { rotulo(i, id); v = font.trimStringToWidth(v, LARG - 114); font.drawString(v, x() + 76 + (LARG - 76 - font.getStringWidth(v)) / 2f, linha(i) + 5, 0x0000A0); }

    /** Em cima, o personagem na pose; embaixo, o poder carrega e sai, em repeticao. */
    private void previa() {
        int cx = x() - 67, base = y() + 128;
        pose = g.lancamento.ordinal();
        InventoryScreen.drawEntityOnScreen(cx - 14, base, 42, -40, 0, Minecraft.getInstance().player);

        int carga = Math.max(20, g.preparo), ciclo = carga + 45, t = idade % ciclo;
        boolean solto = t >= carga;
        float tam = solto ? g.tipo == Golpe.Tipo.EXPLOSAO ? Math.min(1, (1 + (t - carga) / 2) / 5f) : 1 : 0.25f + 0.75f * (t * 8 / carga) / 8f;
        // Encolhe os poderes grandes para caberem no quadro.
        float s = (float) Math.min(26, 24 / Math.max(0.4, g.raio * 1.3));
        float larg = 108 / s, meio = larg / 2;
        MatrixStack p = new MatrixStack();
        p.translate(cx, y() + 172, 400);
        p.scale(s, -s, s);
        p.rotate(Vector3f.XP.rotationDegrees(18));
        IRenderTypeBuffer.Impl b = Minecraft.getInstance().getRenderTypeBuffers().getBufferSource();
        float anda = g.noCorpo() || !solto ? 0 : Math.min(1, (t - carga) / 14f) * larg;
        float ponta = g.noCorpo() ? 0 : -meio + (g.raioContinuo() ? 0.3f : 0) + anda * (g.raioContinuo() ? 0.85f : 1);
        if (!g.noCorpo() && !solto) ponta = -meio + Math.min(meio, (float) g.raio + 0.3f);
        p.push();
        p.translate(ponta, 0, 0);
        KiRenderer.desenhar(p, b, g, idade, tam, solto, solto && g.raioContinuo() ? Arrays.asList(new Vec3d(-meio + 0.3 - ponta, 0, 0), Vec3d.ZERO) : null, 1);
        p.pop();
        b.finish();
    }

    @Override public void removed() { pose = -1; super.removed(); }
    @Override public void onClose() { Minecraft.getInstance().displayGuiScreen(pai); }
    @Override public boolean isPauseScreen() { return false; }
}
