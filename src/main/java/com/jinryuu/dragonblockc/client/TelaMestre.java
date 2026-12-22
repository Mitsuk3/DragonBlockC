package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Habilidade;
import com.jinryuu.dragonblockc.core.Mestre;
import com.jinryuu.dragonblockc.ki.Tecnica;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import com.jinryuu.dragonblockc.rede.PacoteConversa;
import com.jinryuu.dragonblockc.saga.Conversas;
import com.jinryuu.dragonblockc.saga.Conversas.Pedido;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.StringTextComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * Janela de conversa do DBC original (saa.png, 256 x 160; a do Enma e enma.png, 182 x 191), com os botoes nas mesmas posicoes:
 * o que se aprende embaixo a direita, o que se pede embaixo a esquerda e o X do lado de fora.
 */
public class TelaMestre extends Screen {
    private enum Pagina { CONVERSA, HABILIDADES, TECNICAS, PESOS, CONFIRMAR, ENMA, REENCARNAR }
    private static final String M = "dragonblockc.mestre.";

    /** Falas que ainda serao lidas: nome e texto. */
    private final List<String[]> falas = new ArrayList<>();
    private Mestre mestre;
    private int sinais;
    /** Momento em que o Enma libera, e em que a reencarnacao pode ser confirmada. */
    private long libera, confirma;
    private Pagina pagina = Pagina.CONVERSA;
    private Pedido pedido;
    private String resposta = "";
    private int cx, cy, x, y, direita, esquerda;
    private TextFieldWidget peso;
    private String pesoTexto = "5";
    private long tp = -1;

    private TelaMestre() { super(new StringTextComponent("")); }

    /** Chegou uma fala: junta a janela aberta (as da saga vem em sequencia) ou abre outra. */
    public static void receber(String nome, String fala, int mestre, int sinais, int espera) {
        Minecraft mc = Minecraft.getInstance();
        TelaMestre t = mc.currentScreen instanceof TelaMestre ? (TelaMestre) mc.currentScreen : new TelaMestre();
        if (mestre < 0) {
            if (t.mestre != null) t = new TelaMestre();
            t.falas.add(new String[]{nome, fala});
        } else {
            boolean outro = t.mestre == null || t.mestre.ordinal() != mestre;
            if (outro) t = new TelaMestre();
            t.mestre = Mestre.values()[Math.min(mestre, Mestre.values().length - 1)];
            t.sinais = sinais;
            t.libera = System.currentTimeMillis() + espera * 1000L;
            t.resposta = fala;
            if (outro || t.pagina == Pagina.CONFIRMAR || t.pagina == Pagina.PESOS) t.pagina = t.mestre == Mestre.ENMA ? Pagina.ENMA : Pagina.CONVERSA;
        }
        mc.displayGuiScreen(t);
    }

    private static String t(String k, Object... a) { return I18n.format(k, a); }
    private boolean sinal(int b) { return (sinais & b) != 0; }
    private int alinhamento() { return TelaDbc.ficha().contains("alin") ? TelaDbc.ficha().getInt("alin") : 50; }
    private String nome() { return t("dragonblockc.npc." + mestre.npc); }
    private String saudacao() { return t(M + mestre.npc + "." + Mestre.lado(alinhamento())); }

    private void ir(Pagina p) { pagina = p; resposta = ""; if (p == Pagina.REENCARNAR) confirma = System.currentTimeMillis() + 10000; init(minecraft, width, height); }
    private void pedir(Pedido q, int b) { com.jinryuu.dragonblockc.rede.Rede.CANAL.sendToServer(new PacoteComando(PacoteComando.Tipo.MESTRE, q.ordinal(), b, mestre.npc)); }
    /** Pedidos que levam o jogador embora fecham a janela. */
    private void partir(Pedido q) { pedir(q, 0); onClose(); }
    private void confirmar(Pedido q) { pedido = q; ir(Pagina.CONFIRMAR); }

    // ------------------------------------------------------------------ botoes

    private int largura(String s) { return font.getStringWidth(s) + 8; }
    /** Coluna da direita: o que o mestre ensina. */
    private Button dir(String chave, Runnable r) { String s = t(chave); int w = largura(s); return addButton(Botao.dbc(cx + 115 - w, cy + 15 + 21 * direita++, w, 20, s, b -> r.run())); }
    /** Coluna da esquerda: o que se pede a ele. */
    private Button esq(String chave, Runnable r) { String s = t(chave); int w = largura(s); return addButton(Botao.dbc(cx - 115, cy + 15 + 21 * esquerda++, w, 20, s, b -> r.run())); }
    private Button meio(int yy, String s, Button.IPressable r) { int w = font.getStringWidth(s) + 10; return addButton(Botao.dbc(cx - w / 2, yy, w, 20, s, r)); }

    @Override
    protected void init() {
        cx = width / 2; cy = height / 2;
        boolean e = pagina == Pagina.ENMA || pagina == Pagina.REENCARNAR;
        x = cx - (e ? 91 : 128); y = cy - (e ? 95 : 80);
        direita = esquerda = 0;
        peso = null;
        tp = ClienteEstado.tp;
        if (mestre == null) {
            if (falas.size() > 1) meio(cy + 55, t("dragonblockc.ajuda.proximo"), b -> { falas.remove(0); init(minecraft, width, height); });
            sair();
            return;
        }
        switch (pagina) {
            case CONVERSA: conversa(); break;
            case HABILIDADES: habilidades(); break;
            case TECNICAS: tecnicas(); break;
            case PESOS: pesos(); break;
            case CONFIRMAR:
                addButton(Botao.dbc(cx - 35, cy + 55, 80, 20, t("gui.no"), b -> ir(Pagina.CONVERSA)));
                addButton(Botao.dbc(cx - 120, cy + 55, 80, 20, t("gui.yes"), b -> { if (pedido == Pedido.RECOMECAR) partir(pedido); else pedir(pedido, 0); }));
                return;
            case ENMA: enma(); return;
            case REENCARNAR: reencarnar(); return;
        }
        if (pagina != Pagina.CONVERSA) addButton(Botao.dbc(cx + 130, cy + 65, 20, 20, "<", b -> ir(Pagina.CONVERSA)));
        sair();
    }

    private void sair() { addButton(Botao.dbc(cx - 150, cy + 65, 20, 20, "X", b -> onClose())); }

    private void conversa() {
        boolean ensina = mestre.ensina(alinhamento());
        if (mestre == Mestre.KAMI) {
            if (sinal(PacoteConversa.SEM_CAUDA)) dir(M + "cauda_cresce", () -> confirmar(Pedido.CRESCER_CAUDA));
            if (sinal(PacoteConversa.TEM_CAUDA)) dir(M + "cauda_corta", () -> confirmar(Pedido.CORTAR_CAUDA));
            dir(M + "recomecar", () -> confirmar(Pedido.RECOMECAR));
        }
        if (ensina && mestre.tecnicas.length > 0) dir(M + "tecnicas", () -> ir(Pagina.TECNICAS));
        if (ensina && mestre.habilidades.length > 0) dir(M + "habilidades", () -> ir(Pagina.HABILIDADES));
        if (mestre == Mestre.KAIOH && TelaDbc.ficha().getInt("dif") != 1) dir(M + "dificuldade", () -> confirmar(Pedido.FACILITAR));
        if (mestre == Mestre.BABIDI && !sinal(PacoteConversa.MAJIN) && ensina) dir(M + "majin", () -> confirmar(Pedido.MAJIN));

        if (!mestre.peso.isEmpty()) esq(M + "peso", () -> ir(Pagina.PESOS));
        if (mestre == Mestre.GURU && sinal(PacoteConversa.DESPERTAR)) esq(M + "despertar", () -> pedir(Pedido.DESPERTAR, 0));
        if (mestre == Mestre.KARIN && ensina) esq(M + "senzu", () -> pedir(Pedido.SENZU, 0)).active = sinal(PacoteConversa.SENZU);
        if (mestre == Mestre.KARIN && !sinal(PacoteConversa.NUVEM)) esq(M + (alinhamento() > 65 ? "nuvem" : "nuvem_negra"), () -> pedir(Pedido.NUVEM, 0));
        if (sinal(PacoteConversa.TREINO)) esq(M + "treinar", () -> pedir(Pedido.TREINAR, 0));
        if ((mestre == Mestre.KAIOH || mestre == Mestre.BABIDI) && sinal(PacoteConversa.MAJIN)) esq(M + "sem_majin", () -> pedir(Pedido.SEM_MAJIN, 0));
        if (mestre == Mestre.KAMI) esq(M + "alem", () -> partir(Pedido.VIAJAR));
        if (mestre == Mestre.WHIS) esq(M + (sinal(PacoteConversa.FORA) ? "terra" : "nulo"), () -> partir(Pedido.VIAJAR));
        if (mestre == Mestre.KAIOH) esq(M + "terra", () -> partir(Pedido.VIAJAR));
    }

    private int linha(int i) { return y + 25 + i * 21; }

    private void habilidades() {
        for (int i = 0; i < mestre.habilidades.length; i++) {
            Habilidade h = mestre.habilidades[i];
            boolean ja = ClienteEstado.hab(h) > 0;
            addButton(Botao.dbc(x + 5, linha(i), 100, 20, t("dragonblockc.hab." + h.id), b -> pedir(Pedido.HABILIDADE, h.ordinal()))).active = !ja && h.custo(ClienteEstado.raca, 0) <= ClienteEstado.tp && h.mente(0) <= ClienteEstado.menteLivre();
        }
    }

    private boolean sabe(Tecnica q) { return TelaTecnicas.liberadas().contains(q.ordinal()); }

    private void tecnicas() {
        for (int i = 0; i < mestre.tecnicas.length; i++) {
            Tecnica q = mestre.tecnicas[i];
            if (sabe(q)) continue;
            String s = Efeitos.curto(Mestre.preco(q)) + " TP";
            addButton(new Botao(x + 196, y + 17 + i * 14, 52, 13, s, b -> pedir(Pedido.TECNICA, q.ordinal()))).active = Mestre.preco(q) <= ClienteEstado.tp;
        }
    }

    private void pesos() {
        String s = t(M + "peso_quanto");
        int w = largura(s);
        peso = new TextFieldWidget(font, cx - 120 + w + 14, cy - 10, 40, 12, "");
        peso.setMaxStringLength(4);
        peso.setText(pesoTexto);
        peso.setValidator(q -> q.matches("[0-9]*"));
        peso.setResponder(q -> pesoTexto = q);
        children.add(peso);
        setFocusedDefault(peso);
        // No celular o teclado atrapalha: as setas dobram e cortam o peso pela metade.
        addButton(Botao.sinal(cx - 120 + w, cy - 9, '<', false, b -> peso.setText(String.valueOf(Math.max(1, valor() / 2)))));
        addButton(Botao.sinal(cx - 120 + w + 58, cy - 9, '>', false, b -> peso.setText(String.valueOf(Math.min(Conversas.PESO_MAXIMO, Math.max(1, valor()) * 2)))));
        String n = t("item.dragonblockc." + mestre.peso);
        addButton(Botao.dbc(cx - 120, cy + 6, largura(n), 20, n, b -> pedir(Pedido.PESO, valor())));
    }
    private int valor() { try { return Math.max(1, Math.min(Conversas.PESO_MAXIMO, Integer.parseInt(pesoTexto))); } catch (NumberFormatException e) { return 1; } }

    // ------------------------------------------------------------------ Enma

    private long falta() { return Math.max(0, (libera - System.currentTimeMillis() + 999) / 1000); }
    private int linhasEnma;
    private void enma() {
        boolean morto = sinal(PacoteConversa.REENCARNAR);
        String s = resposta.isEmpty() ? t(M + (morto ? "enma." + Mestre.lado(alinhamento()) : "enma.vivo")) : t(resposta);
        linhasEnma = font.listFormattedStringToWidth(s, 170).size();
        int yy = y + 22 + linhasEnma * 10;
        if (!morto) meio(yy, t(M + "terra"), b -> partir(Pedido.VIAJAR));
        else {
            meio(yy, t(M + "reencarnar"), b -> ir(Pagina.REENCARNAR));
            yy += falta() > 0 ? 33 : 21; // com espera, o relogio fica entre os dois
            Button r = meio(yy, t(M + "reviver"), b -> partir(Pedido.REVIVER));
            r.active = falta() <= 0;
            yy += 21;
            meio(yy, t(M + "inferno"), b -> partir(Pedido.INFERNO));
        }
        meio(yy + 21, t(M + (morto ? "ficar" : "fechar")), b -> onClose());
    }
    private void reencarnar() {
        int n = font.listFormattedStringToWidth(t(M + "reencarnar.texto", "25%"), 170).size();
        addButton(Botao.dbc(cx - 40, y + 14 + n * 10, 80, 20, t("gui.no"), b -> ir(Pagina.ENMA)));
        Button b2 = addButton(Botao.dbc(cx - 40, y + 35 + n * 10, 80, 20, t("gui.yes"), b -> partir(Pedido.REENCARNAR)));
        b2.visible = System.currentTimeMillis() >= confirma;
    }

    private int ultimo = -1;
    @Override
    public void tick() {
        if (peso != null) peso.tick();
        int agora = pagina == Pagina.ENMA ? (int) Math.min(1, falta()) : pagina == Pagina.REENCARNAR ? System.currentTimeMillis() < confirma ? 1 : 0 : 0;
        if (tp != ClienteEstado.tp && (pagina == Pagina.HABILIDADES || pagina == Pagina.TECNICAS) || ultimo >= 0 && ultimo != agora) init(minecraft, width, height);
        ultimo = agora;
    }

    // ------------------------------------------------------------------ desenho

    private int paragrafo(String s, int px, int py, int w, int cor) { for (String l : font.listFormattedStringToWidth(s, w)) { font.drawString(l, px, py, cor); py += 10; } return py; }

    @Override
    public void render(int mx, int my, float parcial) {
        renderBackground();
        boolean e = pagina == Pagina.ENMA || pagina == Pagina.REENCARNAR;
        Gui.usar(e ? "enma" : "saa");
        Gui.normal();
        // enma.png tem 256 x 300, saa.png tem 256 x 256.
        if (e) net.minecraft.client.gui.AbstractGui.blit(x, y, 0, 0, 182, 191, 256, 300); else Gui.parte(x, y, 0, 0, 256, 160);
        if (mestre == null) {
            if (!falas.isEmpty()) paragrafo(t(falas.get(0)[1]), x + 6, paragrafo(t(falas.get(0)[0]), x + 6, y + 6, 240, 0x555555) + 2, 243, 0);
        } else switch (pagina) {
            case CONVERSA:
                paragrafo(resposta.isEmpty() ? saudacao() : t(resposta), x + 6, paragrafo(nome(), x + 6, y + 6, 240, 0x555555) + 2, 243, 0);
                break;
            case HABILIDADES: {
                font.drawString("TP: " + Efeitos.curto(ClienteEstado.tp), x + 5, y + 5, 0);
                font.drawString(t("dragonblockc.hab.mente_livre") + ": " + ClienteEstado.menteLivre(), x + 5, y + 15, 0);
                for (int i = 0; i < mestre.habilidades.length; i++) {
                    Habilidade h = mestre.habilidades[i];
                    font.drawString(ClienteEstado.hab(h) > 0 ? t(M + "ja") : t(M + "custo") + ": " + h.custo(ClienteEstado.raca, 0) + " TP, " + h.mente(0) + " M", x + 125, linha(i) + 7, ClienteEstado.hab(h) > 0 ? 0x007000 : 0);
                }
                aviso();
                break;
            }
            case TECNICAS: {
                font.drawString(Efeitos.curto(ClienteEstado.tp) + " TP", x + 10, y + 5, 0);
                for (int i = 0; i < mestre.tecnicas.length; i++) {
                    Tecnica q = mestre.tecnicas[i];
                    int yy = y + 20 + i * 14;
                    net.minecraft.client.gui.AbstractGui.fill(x + 6, yy - 2, x + 19, yy + 11, 0xFF202838);
                    TelaTecnicas.icone(TelaTecnicas.golpe(q.ordinal()), x + 8, yy);
                    font.drawString(t("dragonblockc.tecnica." + q.id), x + 24, yy, 0);
                    if (sabe(q)) font.drawString(t(M + "ja"), x + 196, yy, 0x007000);
                }
                aviso();
                break;
            }
            case PESOS: {
                paragrafo(t(M + "peso_texto", Conversas.PESO_MAXIMO), x + 6, y + 6, 243, 0);
                font.drawString(t(M + "peso_quanto"), cx - 120, cy - 7, 0);
                font.drawString("= " + valor() * 100 + " kg (" + valor() + " G)", cx - 120 + largura(t(M + "peso_quanto")) + 74, cy - 7, 0x505050);
                break;
            }
            case CONFIRMAR: paragrafo(t(M + "confirma." + pedido.name().toLowerCase(java.util.Locale.ROOT)), x + 6, paragrafo(nome(), x + 6, y + 6, 240, 0x555555) + 2, 243, 0); break;
            case ENMA: {
                boolean morto = sinal(PacoteConversa.REENCARNAR);
                int yy = paragrafo(resposta.isEmpty() ? t(M + (morto ? "enma." + Mestre.lado(alinhamento()) : "enma.vivo")) : t(resposta), x + 6, y + 8, 170, 0);
                long f = falta();
                if (morto && f > 0) { String s = t(M + "enma.relogio", String.format("%d:%02d:%02d", f / 3600, f / 60 % 60, f % 60)); font.drawString(s, cx - font.getStringWidth(s) / 2f, y + 22 + linhasEnma * 10 + 23, 0); }
                break;
            }
            case REENCARNAR: {
                int yy = paragrafo(t(M + "reencarnar.texto", "25%"), x + 6, y + 8, 170, 0);
                long f = (confirma - System.currentTimeMillis() + 999) / 1000;
                if (f > 0) { String s = t(M + "reencarnar.espere", f); font.drawString(s, cx - font.getStringWidth(s) / 2f, yy + 34, 0); }
                break;
            }
        }
        if (peso != null) peso.render(mx, my, parcial);
        Gui.normal();
        super.render(mx, my, parcial);
        if (pagina == Pagina.HABILIDADES && mestre != null) for (int i = 0; i < mestre.habilidades.length; i++)
            if (TelaDbc.em(mx, my, x + 125, linha(i), 125, 20)) { renderTooltip(font.listFormattedStringToWidth(t("dragonblockc.hab." + mestre.habilidades[i].id + ".ajuda"), 190), mx, my); com.mojang.blaze3d.systems.RenderSystem.disableLighting(); }
    }

    private void aviso() { if (!resposta.isEmpty()) font.drawString(t(resposta), x + 246 - font.getStringWidth(t(resposta)), y + 5, 0x800000); }

    @Override public boolean isPauseScreen() { return false; }
}
