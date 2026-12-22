package com.jinryuu.dragonblockc.core;

import net.minecraft.entity.player.PlayerEntity;

/** Habilidades do JRMCore, com niveis comprados com TP. O numero de cada uma fica salvo: novas sempre no fim. */
public enum Habilidade {
    PULO("pulo", 10, 20, 0, 1), DASH("dash", 10, 25, 0, 1), VOO("voo", 10, 40, 5, 1), RESISTENCIA("resistencia", 10, 60, 10, 0),
    POTENCIAL("potencial", 10, 120, 20, 0), SENTIR_KI("sentir_ki", 10, 30, 10, 1), MEDITACAO("meditacao", 10, 50, 15, 0), KAIOKEN("kaioken", 10, 100, 20, 1),
    PROTECAO("protecao", 10, 80, 20, 0), PUNHO("punho", 10, 80, 15, 0), IMPULSO("impulso", 10, 90, 20, 0), PENETRACAO("penetracao", 10, 90, 20, 0),
    TELEPORTE("teleporte", 10, 200, 40, 0), FUSAO("fusao", 10, 150, 20, 1), INFUSAO("infusao", 10, 80, 15, 0);

    public final String id;
    public final int maximo;
    private final int tp, mente;
    /** Nivel com que todos comecam (o que ja era livre continua livre). */
    public final int inicial;

    Habilidade(String id, int maximo, int tp, int mente, int inicial) { this.id = id; this.maximo = maximo; this.tp = tp; this.mente = mente; this.inicial = inicial; }

    /** Preco em TP para sair do nivel dado. */
    public long custo(int nivel) { return (long) tp * (nivel + 1) * (nivel + 2) / 2; }
    /** Pontos de Mente exigidos para sair do nivel dado. */
    public long mente(int nivel) { return (long) mente * nivel * (nivel + 1) / 2; }

    /** Kaioshins ja nascem sabendo se teletransportar. */
    private int comeco(PlayerEntity p) { return this == TELEPORTE && CoreDados.raca(p) == Raca.KAIOSHIN.ordinal() ? 3 : inicial; }
    public int nivel(PlayerEntity p) { return Math.min(maximo, comeco(p) + Ficha.grupo(p, "hab").getInt(id)); }
    public void nivel(PlayerEntity p, int n) { Ficha.grupo(p, "hab").putInt(id, Math.max(0, Math.min(maximo, n) - comeco(p))); }

    /** Compra um nivel. Devolve a chave do aviso. */
    public static String melhorar(PlayerEntity p, int qual) {
        if (qual < 0 || qual >= values().length || !CoreDados.racaEscolhida(p)) return "dragonblockc.hab.erro";
        Habilidade h = values()[qual];
        int n = h.nivel(p);
        if (n >= h.maximo) return "dragonblockc.hab.maximo";
        if (CoreDados.attr(p, CoreRegras.MEN) < h.mente(n)) return "dragonblockc.hab.sem_mente";
        if (CoreDados.tp(p) < h.custo(n)) return "dragonblockc.hab.sem_tp";
        CoreDados.setTp(p, CoreDados.tp(p) - h.custo(n));
        h.nivel(p, n + 1);
        return "dragonblockc.hab.subiu";
    }

    /** Devolve metade do TP gasto. */
    public static void esquecer(PlayerEntity p, int qual) {
        if (qual < 0 || qual >= values().length) return;
        Habilidade h = values()[qual];
        long volta = 0;
        for (int n = h.comeco(p); n < h.nivel(p); n++) volta += h.custo(n);
        h.nivel(p, h.comeco(p));
        CoreDados.setTp(p, CoreDados.tp(p) + volta / 2);
    }
}
