package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.Raca;
import com.jinryuu.dragonblockc.rede.PacoteComando;
import com.jinryuu.dragonblockc.rede.PacoteComando.Tipo;
import com.jinryuu.dragonblockc.saga.Missao;
import com.jinryuu.dragonblockc.saga.Missao.Objetivo;
import com.jinryuu.dragonblockc.saga.SagaServidor;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

/** Sistema de sagas (L), como no original: titulo, historia, objetivos com progresso e o botao da missao; no fim, a escolha do premio. */
class TelaSaga extends TelaDbc {
    private static int aba, paralela = 1;
    private int rola, alto;
    private String antes = "";

    TelaSaga() { super(SAGA); int a = ficha().getCompound("saga").getInt("atual"); if (aba != 2) { aba = a == 0 ? 0 : 1; if (a > 0) paralela = a; } }

    private int trilha() { return aba == 0 ? 0 : paralela; }

    // ------------------------------------------------------------------ usado tambem na barra da tela

    static CompoundNBT estado(int t) { return ficha().getCompound("saga").getCompound(SagaServidor.TRILHAS[t]); }
    static List<Missao> lista(int t) { return Missao.da(SagaServidor.TRILHAS[t] + (t == SagaServidor.RACA ? Math.max(0, ClienteEstado.raca) : "")); }
    static Missao atual(int t) { int m = estado(t).getInt("m"); return m < lista(t).size() ? lista(t).get(m) : null; }
    static List<Objetivo> objetivos(Missao m) { return m.objetivos(ClienteEstado.raca == Raca.SAIYAJIN.ordinal() || ClienteEstado.raca == Raca.MEIO_SAIYAJIN.ordinal()); }
    /** Vale a partir da segunda linha: a primeira e o botao. */
    static String frase(Objetivo o, int conta, boolean feito) {
        String k = "dragonblockc.objetivo." + o.tipo.name().toLowerCase(java.util.Locale.ROOT), n = "";
        switch (o.tipo) {
            case LUTA: n = t(k + (o.quantos > 1 ? "s" : ""), t("dragonblockc.npc." + o.quem), o.quantos); break;
            case FALA: n = t(k, t("dragonblockc.npc." + o.quem)); break;
            case LUGAR: case BIOMA: n = t(k + (o.continua ? "_em" : ""), t("dragonblockc.mundo." + o.quem)); break;
            case FORMA: n = t(k, t("dragonblockc.forma." + o.quem)); break;
            case ITEM: n = t(k, o.quantos, t("item.dragonblockc." + o.quem)); break;
            default: n = t(k, o.quantos);
        }
        if (feito) return n + " \u00a72" + t("dragonblockc.objetivo.feito");
        return o.quantos > 1 && o.tipo != Missao.Tipo.NIVEL ? n + " \u00a78" + conta + "/" + o.quantos : n;
    }

    // ------------------------------------------------------------------ tela

    @Override
    protected void montar() {
        addButton(Botao.aba(gl + 18, gt - 19, 60, t("dragonblockc.saga.aba.0"), aba == 0, b -> trocar(0)));
        addButton(Botao.aba(gl + 79, gt - 19, 60, t("dragonblockc.saga.aba.1"), aba == 1, b -> trocar(1)));
        addButton(Botao.aba(gl + 140, gt - 19, 60, t("dragonblockc.saga.aba.2"), aba == 2, b -> trocar(2)));
        antes = estado(trilha()).toString() + aba;
        if (aba == 2) return;
        if (aba == 1) {
            addButton(Botao.sinal(gl + 8, gt + 4, '<', false, b -> { paralela = paralela <= 1 ? SagaServidor.TRILHAS.length - 1 : paralela - 1; rola = 0; refazer(); }));
            addButton(Botao.sinal(gl + 238, gt + 4, '>', false, b -> { paralela = paralela >= SagaServidor.TRILHAS.length - 1 ? 1 : paralela + 1; rola = 0; refazer(); }));
        }
        int t = trilha();
        Missao m = atual(t);
        CompoundNBT s = estado(t);
        if (m == null) {
            if (t != SagaServidor.RACA) addButton(new Botao(gl + 188, gt + 134, 62, 20, t("dragonblockc.saga.restart"), b -> PacoteComando.enviar(Tipo.SAGA, t, 0)));
            return;
        }
        Missao.Tipo tipo = objetivos(m).get(0).tipo;
        if (s.getBoolean("pronto") && m.escolha) {
            for (int i = 0; i < 3; i++) { int e = i; addButton(new Botao(gl + 6 + i * 82, gt + 134, 80, 20, t("dragonblockc.saga.escolha." + i), b -> PacoteComando.enviar(Tipo.PREMIO_SAGA, t, e)).cor(i == 0 ? 0x70A8FF : i == 1 ? 0xD0D0D8 : 0xFF7070).dica(t("dragonblockc.saga.escolha." + i + ".ajuda"))); }
            return;
        }
        boolean ativo = s.getBoolean("ativo");
        Botao b = addButton(new Botao(gl + 188, gt + 134, 62, 20, t("dragonblockc.saga." + (ativo && !s.getBoolean("pronto") ? "abandonar" : tipo.name().toLowerCase(java.util.Locale.ROOT))),
                q -> PacoteComando.enviar(Tipo.SAGA, t, ativo && !s.getBoolean("pronto") ? 1 : 0)));
        if (s.getBoolean("pronto")) b.setMessage(t("dragonblockc.saga.next"));
        else if (tipo == Missao.Tipo.NEXT && objetivos(m).size() > 1) b.active = false; // primeiro cumprir o objetivo
    }

    private void trocar(int a) { aba = a; rola = 0; refazer(); }
    @Override public void tick() { if (!antes.equals(estado(trilha()).toString() + aba)) { rola = 0; refazer(); } }
    @Override public boolean mouseScrolled(double x, double y, double d) { rola = MathHelper.clamp(rola - (int) Math.signum(d) * 2, 0, Math.max(0, alto - 13)); return true; }

    @Override
    protected void pintar(int mx, int my, float parcial) {
        if (aba == 2) {
            escrever("\u00a71" + t("dragonblockc.saga.aba.2"), gl + 8, gt + 6);
            net.minecraft.nbt.ListNBT l = ficha().getCompound("grupo").getList("membros", 10);
            int y = paragrafo(t(l.isEmpty() ? "dragonblockc.saga.grupo_vazio" : "dragonblockc.saga.grupo"), gl + 8, gt + 20, 238) + 5;
            for (int i = 0; i < l.size(); i++) { escrever(l.getCompound(i).getString("nome") + ": \u00a79" + font.trimStringToWidth(t(l.getCompound(i).getString("missao")), 160), gl + 8, y); y += 10; }
            return;
        }
        int t = trilha();
        Missao m = atual(t);
        CompoundNBT s = estado(t);
        String cabeca = m != null ? m.saga : lista(t).isEmpty() ? "" : lista(t).get(0).saga;
        if (aba == 1) meio("\u00a71" + t(cabeca), gl + 128, gt + 6); else escrever("\u00a71" + t(cabeca), gl + 8, gt + 6);
        direita("\u00a78" + Math.min(s.getInt("m") + 1, lista(t).size()) + "/" + lista(t).size(), gl + (aba == 1 ? 232 : 248), gt + 6 + (aba == 1 ? 10 : 0));
        if (m == null) { paragrafo(t(t == SagaServidor.RACA ? "dragonblockc.saga.fim_raca" : "dragonblockc.saga.fim"), gl + 8, gt + 30, 238); return; }
        List<String> l = new ArrayList<>();
        for (String q : font.listFormattedStringToWidth("\u00a78" + t(m.titulo), aba == 1 ? 215 : 238)) l.add(q);
        l.add("");
        for (String p : t(m.texto).split("\n")) l.addAll(p.isEmpty() ? lista("") : font.listFormattedStringToWidth(p, 238));
        l.add("");
        List<Objetivo> o = objetivos(m);
        boolean vale = s.getBoolean("ativo") || o.get(0).tipo == Missao.Tipo.NEXT, pronto = s.getBoolean("pronto");
        if (o.size() > 1) l.add("\u00a79" + t("dragonblockc.saga.objetivos"));
        for (int i = 1; i < o.size(); i++) {
            boolean feito = pronto || vale && i < s.getInt("passo");
            for (String q : font.listFormattedStringToWidth("\u00a79- " + frase(o.get(i), vale && i == s.getInt("passo") ? s.getInt("conta") : 0, feito), 238)) l.add(q.startsWith("\u00a7") ? q : "\u00a79" + q);
        }
        StringBuilder r = new StringBuilder();
        if (m.tp > 0) r.append(m.tp).append(" TP  ");
        if (m.tpNivel > 0) r.append(m.tpNivel).append(" TP x ").append(t("dragonblockc.ficha.nivel")).append("  ");
        for (int i = 0; i < m.itens.size(); i++) r.append(nomeItem(m.itens.get(i))).append(m.itensN.get(i) > 1 ? " x" + m.itensN.get(i) : "").append("  ");
        if (!m.tecnica.isEmpty()) r.append("\u00a75").append(t("dragonblockc.tecnica." + m.tecnica));
        if (r.length() > 0) l.addAll(font.listFormattedStringToWidth("\u00a72" + t("dragonblockc.saga.premios") + " " + r, 238));
        alto = l.size();
        rola = MathHelper.clamp(rola, 0, Math.max(0, alto - 13));
        for (int i = rola; i < Math.min(alto, rola + 13); i++) escrever(l.get(i), gl + 8, gt + 17 + (i - rola) * 9);
        if (alto > 13) { // barra de rolagem
            fill(gl + 249, gt + 17, gl + 251, gt + 131, 0x40000000);
            int h = 114 * 13 / alto, y = gt + 17 + (114 - h) * rola / Math.max(1, alto - 13);
            fill(gl + 249, y, gl + 251, y + h, 0xFF203060);
        }
        if (pronto && m.escolha) return;
        if (t == 0 && s.getInt("m") > 0) escrever("\u00a78" + t("dragonblockc.saga.dica_loc"), gl + 8, gt + 141);
    }

    private static String nomeItem(String id) {
        return id.equals("!terra") ? t("dragonblockc.saga.esfera") : id.equals("!namek") ? t("dragonblockc.saga.esfera_namek") : id.equals("!gi") ? t("dragonblockc.saga.gi") : t("item.dragonblockc." + id);
    }

    @Override
    public boolean mouseDragged(double x, double y, int b, double dx, double dy) { // arrastar o dedo tambem rola
        if (y > gt + 15 && y < gt + 132 && Math.abs(dy) > 0) { acumulado -= dy; int q = (int) (acumulado / 9); if (q != 0) { acumulado -= q * 9; rola = MathHelper.clamp(rola + q, 0, Math.max(0, alto - 13)); } return true; }
        return super.mouseDragged(x, y, b, dx, dy);
    }
    private double acumulado;
}
