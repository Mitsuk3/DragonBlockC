package com.jinryuu.dragonblockc.saga;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Missoes do DBC original (data/dragonblockc/sagas.json), com os mesmos objetivos, inimigos, falas e premios:
 * 153 da saga principal, o filme do Broly e a Invasao dos Saibamen. O Caminho da Raca e novo e usa o mesmo formato.
 */
public class Missao {
    public enum Tipo { START, NEXT, SKIP, RESTART, LUGAR, BIOMA, FORMA, NIVEL, TP, ITEM, FALA, LUTA }

    public static class Objetivo {
        public Tipo tipo;
        /** Lugar, bioma, forma, item ou aparencia do personagem. */
        public String quem = "";
        public int quantos = 1;
        public double vida, dano;
        /** Condicao que precisa continuar valendo durante a luta (o "be in" do original). */
        public boolean continua;
        /** Chaves das falas de entrada e de derrota/resposta; podem ser vazias. */
        public String fala = "", fim = "";
        /** Transformacoes do inimigo, uma depois da outra: aparencia e multiplicador de dano. */
        public final List<String> formas = new ArrayList<>();
        public final List<Double> forca = new ArrayList<>();

        public boolean botao() { return tipo.ordinal() <= Tipo.RESTART.ordinal(); }
    }

    public String saga, titulo, texto;
    /** Um caminho para todos e, em algumas, outro so para saiyajins. */
    public final List<List<Objetivo>> caminhos = new ArrayList<>();
    public long tp;
    /** TP por nivel do jogador (saga do Broly). */
    public int tpNivel;
    /** Pergunta de alinhamento na hora do premio: proteger, por mim, mau. */
    public boolean escolha;
    /** Tecnica que so se aprende aqui (Tecnica.id), ou vazio. */
    public String tecnica = "";
    public final List<String> itens = new ArrayList<>();
    public final List<Integer> itensN = new ArrayList<>();

    public List<Objetivo> objetivos(boolean saiyajin) { return caminhos.get(saiyajin && caminhos.size() > 1 ? 1 : 0); }
    public boolean temPremio() { return escolha || tp > 0 || tpNivel > 0 || !itens.isEmpty() || !tecnica.isEmpty(); }

    // ------------------------------------------------------------------ leitura

    private static Map<String, List<Missao>> todas;

    /** Lista de uma trilha: principal, broly, saibaman ou raca0..7. */
    public static synchronized List<Missao> da(String trilha) {
        if (todas == null) {
            todas = new HashMap<>();
            try (InputStreamReader r = new InputStreamReader(Missao.class.getResourceAsStream("/data/dragonblockc/sagas.json"), StandardCharsets.UTF_8)) {
                for (Map.Entry<String, JsonElement> e : new JsonParser().parse(r).getAsJsonObject().entrySet()) {
                    List<Missao> l = new ArrayList<>();
                    for (JsonElement m : e.getValue().getAsJsonArray()) l.add(ler(m.getAsJsonObject()));
                    todas.put(e.getKey(), l);
                }
            } catch (Exception e) { throw new RuntimeException("Falha ao ler sagas.json", e); }
        }
        return todas.getOrDefault(trilha, Collections.emptyList());
    }

    private static String txt(JsonObject o, String k) { return o.has(k) ? o.get(k).getAsString() : ""; }

    private static Missao ler(JsonObject o) {
        Missao m = new Missao();
        m.saga = txt(o, "g"); m.titulo = txt(o, "t"); m.texto = txt(o, "x");
        for (JsonElement c : o.getAsJsonArray("o")) {
            List<Objetivo> l = new ArrayList<>();
            for (JsonElement q : c.getAsJsonArray()) {
                JsonObject j = q.getAsJsonObject();
                Objetivo b = new Objetivo();
                b.tipo = Tipo.valueOf(txt(j, "k").toUpperCase(java.util.Locale.ROOT));
                b.quem = txt(j, "w"); b.fala = txt(j, "s"); b.fim = txt(j, "d");
                if (j.has("n")) b.quantos = j.get("n").getAsInt();
                if (j.has("h")) { b.vida = j.get("h").getAsDouble(); b.dano = j.get("a").getAsDouble(); }
                b.continua = j.has("em") && j.get("em").getAsBoolean();
                if (j.has("t")) for (JsonElement t : j.getAsJsonArray("t")) { JsonArray a = t.getAsJsonArray(); b.formas.add(a.get(0).getAsString()); b.forca.add(a.get(2).getAsDouble()); }
                l.add(b);
            }
            m.caminhos.add(l);
        }
        JsonObject p = o.getAsJsonObject("p");
        if (p.has("tp")) m.tp = p.get("tp").getAsLong();
        if (p.has("tn")) m.tpNivel = p.get("tn").getAsInt();
        m.escolha = p.has("al");
        m.tecnica = txt(p, "tec");
        if (p.has("it")) for (JsonElement i : p.getAsJsonArray("it")) { m.itens.add(i.getAsJsonArray().get(0).getAsString()); m.itensN.add(i.getAsJsonArray().get(1).getAsInt()); }
        return m;
    }
}
