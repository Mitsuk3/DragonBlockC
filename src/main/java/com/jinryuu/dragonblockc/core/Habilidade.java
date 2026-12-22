package com.jinryuu.dragonblockc.core;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;

import java.util.function.ToIntFunction;

/**
 * Habilidades do JRMCore, com os precos do original (JGConfigSkillsDBC): TP pago uma vez e Mente que fica ocupada.
 * Comeca-se so com a racial; as outras se aprendem com os mestres. O numero de cada uma fica salvo: novas sempre no fim.
 */
public enum Habilidade {
    PULO("pulo", 40, 5, 2), DASH("dash", 50, 5, 2), VOO("voo", 60, 10, 5), RESISTENCIA("resistencia", 150, 10, 5),
    POTENCIAL("potencial", 400, 10, 5), SENTIR_KI("sentir_ki", 300, 10, 5), MEDITACAO("meditacao", 250, 10, 5), KAIOKEN("kaioken", 400, 10, 5),
    PROTECAO("protecao", 700, 10, 5), PUNHO("punho", 1000, 10, 5), IMPULSO("impulso", 800, 10, 5), PENETRACAO("penetracao", 600, 10, 5),
    TELEPORTE("teleporte", 5000, 10, 5), FUSAO("fusao", 300, 10, 5), INFUSAO("infusao", 200, 5, 5),
    /** A da raca: cada nivel libera transformacoes. Nao se esquece. */
    RACIAL("racial", 0, 15, 15),
    DIVINA("divina", 20000, 10, 5), MISTICA("mistica", 1500, 10, 5);

    private static final int[] HUMANO = {3500, 7500, 15000, 30000, 60000}, SAIYAJIN = {4000, 4500, 5000, 5500, 8000, 15000, 30000},
            ARCOSIANO = {3000, 7500, 11000, 22000, 33000, 44000}, MAJIN = {2000, 7000, 15000, 30000, 50000};

    public final String id;
    private final int tp, mente1, mente2;

    Habilidade(String id, int tp, int mente1, int mente2) { this.id = id; this.tp = tp; this.mente1 = mente1; this.mente2 = mente2; }

    private static int[] racial(int raca) {
        switch (Raca.porIndice(raca)) {
            case SAIYAJIN: case MEIO_SAIYAJIN: return SAIYAJIN;
            case ARCOSIANO: return ARCOSIANO;
            case MAJIN: return MAJIN;
            default: return HUMANO;
        }
    }

    public int maximo(int raca) { return this == RACIAL ? racial(raca).length : this == DIVINA ? Visual.temCaudaSaiyajin(raca) ? 2 : 1 : 10; }
    /** Preco em TP para sair do nivel dado. */
    public long custo(int raca, int nivel) { return this == RACIAL ? racial(raca)[Math.max(0, Math.min(racial(raca).length - 1, nivel))] : tp; }
    /** Mente que o proximo nivel vai ocupar. */
    public int mente(int nivel) { return nivel <= 0 ? mente1 : mente2; }
    /** Chave do nome: a racial muda com a raca. */
    public String chave(int raca) { return "dragonblockc.hab." + id + (this == RACIAL ? "." + Math.max(0, raca) : ""); }

    /** Kaioshins ja nascem sabendo se teletransportar; isso nao ocupa Mente. */
    public int comeco(int raca) { return this == TELEPORTE && raca == Raca.KAIOSHIN.ordinal() ? 3 : 0; }

    /** Mente ocupada por tudo o que ja se sabe. */
    public static long menteUsada(int raca, ToIntFunction<Habilidade> nivel) {
        long s = 0;
        for (Habilidade h : values()) for (int i = h.comeco(raca); i < nivel.applyAsInt(h); i++) s += h.mente(i);
        return s;
    }

    /**
     * Personagens feitos antes da 0.10.1 ficam com o que ja usavam: as seis habilidades que eram livres e o nivel racial das formas que alcancavam.
     * Tem de rodar antes de a raca ser escolhida, para os novos comecarem do zero.
     */
    public static void arrumar(PlayerEntity p) {
        CompoundNBT g = Ficha.grupo(p, "hab");
        if (g.contains("v")) return;
        g.putInt("v", 1);
        int raca = CoreDados.raca(p);
        if (raca < 0) return;
        for (Habilidade h : new Habilidade[]{PULO, DASH, VOO, SENTIR_KI, KAIOKEN, FUSAO}) g.putInt(h.id, g.getInt(h.id) + 1);
        long total = CoreDados.totalPontos(p);
        for (Forma f : Forma.da(Raca.porIndice(raca))) {
            if (f.limiar > total && !CoreDados.jaUsou(p, f)) continue;
            g.putInt(RACIAL.id, Math.max(g.getInt(RACIAL.id), f.racial()));
            g.putInt(DIVINA.id, Math.max(g.getInt(DIVINA.id), f.divina()));
            g.putInt(MISTICA.id, Math.max(g.getInt(MISTICA.id), f.mistica()));
        }
    }

    public int nivel(PlayerEntity p) { arrumar(p); int r = CoreDados.raca(p); return Math.min(maximo(r), comeco(r) + Ficha.grupo(p, "hab").getInt(id)); }
    public void nivel(PlayerEntity p, int n) { arrumar(p); int r = CoreDados.raca(p); Ficha.grupo(p, "hab").putInt(id, Math.max(0, Math.min(maximo(r), n) - comeco(r))); }

    /** Compra um nivel. Devolve a chave do aviso. */
    public static String melhorar(PlayerEntity p, int qual) {
        if (qual < 0 || qual >= values().length || !CoreDados.racaEscolhida(p)) return "dragonblockc.hab.erro";
        Habilidade h = values()[qual];
        int n = h.nivel(p), raca = CoreDados.raca(p);
        if (n >= h.maximo(raca)) return "dragonblockc.hab.maximo";
        if (CoreDados.attr(p, CoreRegras.MEN) < menteUsada(raca, x -> x.nivel(p)) + h.mente(n)) return "dragonblockc.hab.sem_mente";
        if (CoreDados.tp(p) < h.custo(raca, n)) return "dragonblockc.hab.sem_tp";
        CoreDados.setTp(p, CoreDados.tp(p) - h.custo(raca, n));
        h.nivel(p, n + 1);
        return n == 0 && h != RACIAL ? "dragonblockc.hab.aprendeu" : "dragonblockc.hab.subiu";
    }

    /** Devolve metade do TP gasto e toda a Mente. */
    public static void esquecer(PlayerEntity p, int qual) {
        if (qual < 0 || qual >= values().length || values()[qual] == RACIAL) return;
        Habilidade h = values()[qual];
        int raca = CoreDados.raca(p);
        long volta = 0;
        for (int n = h.comeco(raca); n < h.nivel(p); n++) volta += h.custo(raca, n);
        h.nivel(p, h.comeco(raca));
        CoreDados.setTp(p, CoreDados.tp(p) + volta / 2);
    }
}
