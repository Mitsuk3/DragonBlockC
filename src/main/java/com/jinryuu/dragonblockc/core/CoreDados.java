package com.jinryuu.dragonblockc.core;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;

/** Dados do JRMCore guardados no NBT persistente do jogador. Nenhum atributo tem limite maximo. */
public class CoreDados {
    private static final String TAG = "jrmc";
    public static final String[] ATRIBUTOS = {"forca", "destreza", "constituicao", "vontade", "mente", "espirito"};
    public static final String[] ATRIBUTOS_NOME = {"Força", "Destreza", "Constituição", "Vontade", "Mente", "Espírito"};

    public static CompoundNBT dados(PlayerEntity p) {
        CompoundNBT raiz = p.getPersistentData();
        if (!raiz.contains(TAG)) raiz.put(TAG, new CompoundNBT());
        return raiz.getCompound(TAG);
    }

    public static boolean racaEscolhida(PlayerEntity p) { return dados(p).contains("raca"); }
    public static int raca(PlayerEntity p) { return racaEscolhida(p) ? dados(p).getInt("raca") : -1; }
    public static void setRaca(PlayerEntity p, int r) { Habilidade.arrumar(p); dados(p).putInt("raca", r); }

    public static long attr(PlayerEntity p, int i) { return dados(p).getLong("attr" + i); }
    public static void setAttr(PlayerEntity p, int i, long v) { dados(p).putLong("attr" + i, Math.max(0, v)); }

    public static long tp(PlayerEntity p) { return dados(p).getLong("tp"); }
    public static void setTp(PlayerEntity p, long v) { dados(p).putLong("tp", Math.max(0, v)); }

    public static long ki(PlayerEntity p) { return dados(p).getLong("ki"); }
    public static void setKi(PlayerEntity p, long v) { dados(p).putLong("ki", Math.max(0, v)); }

    public static int lib(PlayerEntity p) { return dados(p).contains("lib") ? dados(p).getInt("lib") : 100; }
    public static void setLib(PlayerEntity p, int v) { dados(p).putInt("lib", Math.max(5, Math.min(Ficha.liberacaoMax(p), v))); }

    public static int forma(PlayerEntity p) { return dados(p).contains("forma") ? dados(p).getInt("forma") : -1; }
    public static void setForma(PlayerEntity p, int o) { dados(p).putInt("forma", o); }

    /** Cor RGB da aura escolhida num desejo, ou -1 se nunca foi escolhida. */
    public static int corAura(PlayerEntity p) { return dados(p).contains("corAura") ? dados(p).getInt("corAura") : -1; }
    public static void setCorAura(PlayerEntity p, int cor) { dados(p).putInt("corAura", cor & 0xFFFFFF); }

    public static int tecnica(PlayerEntity p) { return dados(p).getInt("tecnica"); }
    public static void setTecnica(PlayerEntity p, int t) { dados(p).putInt("tecnica", t); }

    /** Aparencia guardada; o que nunca foi escolhido vem com o padrao da raca. */
    public static Visual lerVisual(PlayerEntity p) {
        CompoundNBT d = dados(p);
        Visual v = new Visual();
        v.raca = raca(p);
        v.forma = forma(p);
        v.corAura = corAura(p);
        v.corPele = d.contains("corPele") ? d.getInt("corPele") : Visual.pelePadrao(Raca.porIndice(v.raca));
        if (d.contains("cabelo")) v.cabelo = d.getInt("cabelo");
        if (d.contains("corCabelo")) v.corCabelo = d.getInt("corCabelo");
        else if (v.raca == Raca.ARCOSIANO.ordinal()) v.corCabelo = 0x8040A0;
        if (d.contains("corOlhos")) v.corOlhos = d.getInt("corOlhos");
        v.rosto = d.getInt("rosto");
        v.feminino = d.getInt("feminino");
        v.mechas = d.getString("mechas");
        v.corpo = !d.contains("corpo") || d.getBoolean("corpo");
        v.caudaEnrolada = d.getBoolean("caudaEnrolada");
        v.idade = d.getInt("idade");
        return v;
    }

    /** Grava so a aparencia; raca e forma tem regras proprias. */
    public static void gravarVisual(PlayerEntity p, Visual v) {
        CompoundNBT d = dados(p);
        d.putInt("cabelo", v.cabelo);
        d.putInt("rosto", v.rosto);
        d.putInt("feminino", v.feminino);
        d.putString("mechas", v.mechas);
        d.putInt("corPele", v.corPele);
        d.putInt("corCabelo", v.corCabelo);
        d.putInt("corOlhos", v.corOlhos);
        d.putBoolean("corpo", v.corpo);
        d.putBoolean("caudaEnrolada", v.caudaEnrolada);
        if (v.corAura >= 0) setCorAura(p, v.corAura);
    }

    private static CompoundNBT grupo(PlayerEntity p, String nome) {
        CompoundNBT d = dados(p);
        if (!d.contains(nome)) d.put(nome, new CompoundNBT());
        return d.getCompound(nome);
    }

    /** A primeira vez em cada forma tem cena propria. */
    public static boolean jaUsou(PlayerEntity p, Forma f) { return grupo(p, "vistas").getBoolean(f.id); }
    public static void marcarUsada(PlayerEntity p, Forma f) { grupo(p, "vistas").putBoolean(f.id, true); }

    /** 0 a 100: usar a forma reduz o gasto de ki e, no fim, aumenta o poder. */
    public static double maestria(PlayerEntity p, Forma f) { return f == null ? 0 : grupo(p, "maestria").getDouble(f.id); }
    public static void somarMaestria(PlayerEntity p, Forma f, double v) {
        grupo(p, "maestria").putDouble(f.id, Math.max(0, Math.min(100, maestria(p, f) + v)));
    }

    /** Vidas guardadas pelo desejo de reviver. */
    public static int vidasExtras(PlayerEntity p) { return dados(p).getInt("vidas"); }
    public static void setVidasExtras(PlayerEntity p, int n) { dados(p).putInt("vidas", Math.max(0, n)); }

    /** Morto: vive no Outro Mundo ate ser liberado (ver mundo.Morte). */
    public static boolean morto(PlayerEntity p) { return dados(p).getBoolean("morto"); }

    /** Progresso da saga (ver o pacote saga). */
    public static CompoundNBT saga(PlayerEntity p) { return grupo(p, "saga"); }

    /** Momento do mundo em que algo volta a ficar disponivel. */
    public static boolean emRecarga(PlayerEntity p, String nome) { return restaRecarga(p, nome) > 0; }
    public static long restaRecarga(PlayerEntity p, String nome) {
        long resta = grupo(p, "recargas").getLong(nome) - p.world.getGameTime();
        return Math.max(0, resta);
    }
    public static void iniciarRecarga(PlayerEntity p, String nome, long ticks) { grupo(p, "recargas").putLong(nome, p.world.getGameTime() + ticks); }

    public static long totalPontos(PlayerEntity p) {
        long s = 0;
        for (int i = 0; i < ATRIBUTOS.length; i++) s += attr(p, i) + Fusao.extra(p, i);
        return s < 0 ? Long.MAX_VALUE : s; // estourou o maior numero que cabe
    }
}
