package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.ki.Golpe;
import com.jinryuu.dragonblockc.ki.TecnicasKi;
import com.jinryuu.dragonblockc.ki.Tecnica;
import com.jinryuu.dragonblockc.ki.TecnicasProprias;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import com.jinryuu.dragonblockc.rede.PacoteEditarTecnica;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

/** Tecnicas de ki: quatro por pagina, primeiro as do jogo que ja estao liberadas e depois as criadas. */
class TelaTecnicas extends TelaDbc {
    private static int pagina;
    private List<Integer> todas;
    private int certeza = -1;

    TelaTecnicas() { super(TECNICAS); }

    /** Numeros (ver TecnicasKi.PROPRIA) de tudo o que o jogador pode usar agora. */
    static List<Integer> liberadas() {
        List<Integer> l = new ArrayList<>();
        long total = 0;
        if (ClienteEstado.status != null) for (long a : ClienteEstado.status.atributos) total += a;
        for (Tecnica t : Tecnica.values()) if (t.serve(ClienteEstado.raca) && t.pontos <= total && (!t.premio() || ficha().getCompound("premios").getBoolean(t.id))) l.add(t.ordinal());
        for (int i = 0; i < ClienteEstado.tecnicas.size(); i++) l.add(TecnicasKi.PROPRIA + i);
        return l;
    }
    static Golpe golpe(int i) {
        if (i < TecnicasKi.PROPRIA) { Tecnica t = Tecnica.porOrdinal(i); return Golpe.de(t, t.cor >= 0 ? t.cor : 0x80C8FF); }
        return i - TecnicasKi.PROPRIA < ClienteEstado.tecnicas.size() ? ClienteEstado.tecnicas.get(i - TecnicasKi.PROPRIA) : new Golpe().calcular();
    }
    static String nome(int i) { return i < TecnicasKi.PROPRIA ? t("dragonblockc.tecnica." + Tecnica.porOrdinal(i).id) : golpe(i).nome; }

    /** Icone do original: coluna = tamanho (0 a 4), linha = formato. */
    static void icone(Golpe g, int x, int y) {
        int linha = new int[]{2, 5, 7, 3, 4, 5, 6, 8, 1}[g.tipo.ordinal()], densidade = (int) Math.max(0, Math.min(4, g.raio * 3));
        Gui.usar("icons5");
        Gui.cor(g.cor, 1);
        Gui.parte(x, y, 187 + densidade * 9, linha * 9, 9, 9);
        Gui.normal();
    }

    @Override
    protected void montar() {
        todas = liberadas();
        int paginas = Math.max(1, (todas.size() + 3) / 4);
        pagina = Math.max(0, Math.min(paginas - 1, pagina));
        for (int k = 0; k < 4 && pagina * 4 + k < todas.size(); k++) {
            int i = todas.get(pagina * 4 + k), y = gt + 14 + k * 30;
            Botao u = addButton(new Botao(gl + 200, y + 2, 49, 15, t("dragonblockc.tecnicas.usar"), b -> PacoteComando.enviar(PacoteComando.Tipo.TECNICA, i, 0)));
            u.ligado = ClienteEstado.tecnica == i;
            if (i < TecnicasKi.PROPRIA) continue;
            int q = i - TecnicasKi.PROPRIA;
            addButton(new Botao(gl + 200, y + 17, 33, 12, t("dragonblockc.tecnicas.editar"), b -> Minecraft.getInstance().displayGuiScreen(new TelaEditorTecnica(this, q, golpe(i).copiar()))));
            addButton(Botao.sinal(gl + 237, y + 18, '-', false, b -> {
                if (certeza == q) { Rede.CANAL.sendToServer(new PacoteEditarTecnica(PacoteEditarTecnica.APAGAR, q, null)); certeza = -1; } else certeza = q;
            }).dica(t("dragonblockc.tecnicas.certeza")));
        }
        addButton(Botao.sinal(gl + 8, gt + 137, '<', true, b -> { pagina = (pagina + paginas - 1) % paginas; refazer(); }));
        addButton(Botao.sinal(gl + 50, gt + 137, '>', true, b -> { pagina = (pagina + 1) % paginas; refazer(); }));
        addButton(new Botao(gl + 72, gt + 136, 90, 18, t("dragonblockc.tecnicas.nova"), b -> Minecraft.getInstance().displayGuiScreen(new TelaEditorTecnica(this, -1, new Golpe().calcular())))).active = ClienteEstado.tecnicas.size() < TecnicasProprias.MAXIMO;
        addButton(new Botao(gl + 166, gt + 136, 83, 18, t("dragonblockc.tecnicas.tutorial"), b -> TelaTexto.ajuda(TelaTexto.CRIADOR)));
        vista = ClienteEstado.tecnicas; usada = ClienteEstado.tecnica;
    }

    private List<Golpe> vista;
    private int usada;
    @Override public void tick() { if (vista != ClienteEstado.tecnicas || usada != ClienteEstado.tecnica) refazer(); }

    @Override
    protected void pintar(int mx, int my, float parcial) {
        escrever("\u00a71" + t(M + TECNICAS), gl + 8, gt + 4);
        direita("TP: \u00a78" + Efeitos.curto(ClienteEstado.tp), gl + 248, gt + 4);
        meio((pagina + 1) + "/" + Math.max(1, (todas.size() + 3) / 4), gl + 37, gt + 141);
        double esp = ClienteEstado.status == null ? 0 : ClienteEstado.status.espirito;
        for (int k = 0; k < 4 && pagina * 4 + k < todas.size(); k++) {
            int i = todas.get(pagina * 4 + k), y = gt + 14 + k * 30;
            Golpe g = golpe(i);
            fill(gl + 5, y, gl + 251, y + 1, 0x30000000);
            fill(gl + 6, y + 3, gl + 19, y + 16, 0xFF202838);
            icone(g, gl + 8, y + 5);
            escrever(font.trimStringToWidth(nome(i), 108), gl + 23, y + 4);
            escrever("\u00a78" + t("dragonblockc.golpe.tipo." + g.tipo.name().toLowerCase(java.util.Locale.ROOT)), gl + 23, y + 15);
            escrever(t("dragonblockc.tecnicas.dano") + " \u00a74" + Efeitos.curto(esp * g.dano) + (g.tiros > 1 ? "x" + g.tiros : ""), gl + 132, y + 3);
            escrever("Ki \u00a71" + Math.round(g.custo * 100) + "%", gl + 132, y + 12);
            escrever("\u00a78" + String.format("%.1fs", (g.preparo + g.recarga) / 20.0), gl + 168, y + 12);
        }
    }
}
