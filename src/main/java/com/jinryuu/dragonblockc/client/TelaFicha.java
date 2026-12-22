package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Visual;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import com.jinryuu.dragonblockc.rede.PacoteMelhorar;
import com.jinryuu.dragonblockc.rede.PacoteStatus;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.Minecraft;

/** Ficha de dados (V): a pagina principal do original, com os atributos a esquerda e o que eles rendem a direita. */
class TelaFicha extends TelaDbc {
    private static final String S = "dragonblockc.ficha.";
    private static final long[] MULT = {1, 10, 100, 1000, 0};
    private static int mult;
    private int espera;

    TelaFicha() { super(FICHA); }

    private static void pedir(int atributo, long n) { Rede.CANAL.sendToServer(new PacoteMelhorar(atributo, n)); }

    @Override
    protected void montar() {
        if (ClienteEstado.status == null || espera == 0) pedir(-1, 0);
        for (int i = 0; i < 6; i++) { int a = i; addButton(Botao.sinal(gl + 3, gt + 84 + i * 10, '+', false, b -> pedir(a, MULT[mult]))); }
        addButton(Botao.sinal(gl + 3, gt + 145, '>', false, b -> { mult = (mult + 1) % MULT.length; }).dica(t(S + "multiplicador")));
        addButton(new Botao(gl + 168, gt + 135, 82, 18, t(S + "dificuldade." + ficha().getInt("dif")), b -> {
            PacoteComando.enviar(PacoteComando.Tipo.DIFICULDADE, (ficha().getInt("dif") + 1) % 4, 0);
            b.setMessage(t(S + "dificuldade." + (ficha().getInt("dif") + 1) % 4));
        }).dica(t(S + "dificuldade.ajuda")));
        if (ficha().getInt("classe") < 0) for (int i = 0; i < 3; i++) { int c = i; addButton(Botao.texto(gl + 130 + (i % 2) * 58, gt + 114 + i / 2 * 10, t(S + "classe." + i), b -> PacoteComando.enviar(PacoteComando.Tipo.CLASSE, c, 0)).dica(t(S + "classe." + i + ".ajuda"))); }
        addButton(Botao.sinal(gl + 112, gt + 24, 'o', false, b -> Minecraft.getInstance().displayGuiScreen(new TelaPersonagem())).dica(t(S + "aparencia")));
    }

    private int classeAntes = -2;
    @Override public void tick() {
        if (++espera % 20 == 0) pedir(-1, 0);
        int c = ficha().getInt("classe");
        if (classeAntes != -2 && c != classeAntes) refazer();
        classeAntes = c;
    }

    @Override
    protected void pintar(int mx, int my, float parcial) {
        PacoteStatus s = ClienteEstado.status;
        if (s == null) return;
        int x = gl + 5, y = gt + 5, d = gl + 133;
        Visual v = ClienteEstado.VISUAIS.get(Minecraft.getInstance().player.getUniqueID());
        Forma f = Forma.porOrdinal(ClienteEstado.forma);
        escrever(t(S + "nivel") + ": \u00a78" + Efeitos.curto(ficha().getLong("nivel")), x, y);
        escrever("TP: \u00a78" + Efeitos.curto(ClienteEstado.tp), x, y + 10);
        int fim = escrever(t(S + "raca") + ": \u00a78" + t("dragonblockc.raca." + ClienteEstado.raca), x, y + 20);
        Gui.usar("icons3"); Gui.normal();
        if (v != null && v.raca != 3 && v.raca != 4) { com.mojang.blaze3d.systems.RenderSystem.pushMatrix(); com.mojang.blaze3d.systems.RenderSystem.translatef(fim + 1, y + 19, 0); com.mojang.blaze3d.systems.RenderSystem.scalef(0.6f, 0.6f, 1); Gui.parte(0, 0, 0, v.feminino > 0 ? 111 : 127, 16, 16); com.mojang.blaze3d.systems.RenderSystem.popMatrix(); }
        escrever(t(S + "forma") + ": \u00a78" + (f == null ? t(S + "base") : font.trimStringToWidth(t("dragonblockc.forma." + f.id), 60) + " " + (int) ClienteEstado.maestria + "%"), x, y + 30);
        int c = ficha().getInt("classe");
        escrever(t(S + "classe") + ": \u00a78" + (c < 0 ? t(S + "escolha") : t(S + "classe." + c)), x, y + 40);
        int a = ficha().getInt("alin");
        escrever(t(S + "alinhamento") + ": " + (a > 66 ? "\u00a71" + t(S + "bom") : a < 34 ? "\u00a74" + t(S + "mau") : "\u00a78" + t(S + "neutro")) + " " + a, x, y + 50);
        escrever("\u00a71" + t(S + "atributos"), x, y + 70);
        long total = 0, custo = 0;
        for (int i = 0; i < 6; i++) {
            total += s.atributos[i];
            int yy = y + 80 + i * 10;
            escrever(t("dragonblockc.status.atributo." + i) + ": \u00a78" + Efeitos.curto(s.atributos[i]), x + 10, yy);
            long q = MULT[mult] == 0 ? CoreRegras.maximoPagavel(s.atributos[i], ClienteEstado.tp) : MULT[mult], preco = CoreRegras.custoMelhoria(s.atributos[i], Math.max(1, q));
            if (em(mx, my, gl + 3, yy - 1, 120, 10)) { dica = t("dragonblockc.status.ajuda." + i) + "\n" + t(S + "custo", Efeitos.curto(preco), Math.max(1, q)); custo = preco; }
        }
        escrever(t(S + "melhorar") + ": \u00a78" + (MULT[mult] == 0 ? t(S + "maximo") : "x" + MULT[mult]) + (custo > 0 ? " = " + Efeitos.curto(custo) + " TP" : ""), x + 10, y + 141);

        escrever(t(S + "liberacao") + ": \u00a78" + ClienteEstado.lib + "%", d, y);
        escrever("BP: \u00a78" + Efeitos.curto(s.poder), d, y + 10);
        escrever("\u00a71" + t(S + "status"), d, y + 20);
        String[] r = {t(S + "golpe"), Efeitos.curto(s.golpe), t(S + "ki"), Efeitos.curto(s.espirito), t(S + "defesa"), String.format("%.0f%%", s.defesa * 100), t(S + "vida"), Efeitos.curto(s.vida),
                t(S + "energia"), Efeitos.curto(ClienteEstado.kiMax), t(S + "vigor"), Efeitos.curto(ficha().getInt("vigM")), t(S + "velocidade"), Math.round(ClienteEstado.velocidade * 100) + "%", t(S + "gravidade"), Efeitos.curto(s.gravidade) + " G"};
        for (int i = 0; i < 8; i++) escrever(r[i * 2] + ": \u00a78" + r[i * 2 + 1], d, y + 30 + i * 10);
        if (c < 0) escrever("\u00a74" + t(S + "escolha_classe"), gl + 130, gt + 105 + 0);
        else escrever(t(S + "total") + ": \u00a78" + Efeitos.curto(total), d, y + 112);
        if (em(mx, my, d, y + 40, 118, 10)) dica = t(S + "ki.ajuda");
    }
}
