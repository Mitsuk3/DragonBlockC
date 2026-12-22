package com.jinryuu.dragonblockc.core;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Formulas do core (aproximadas: o codigo original e ofuscado). Sem limite de atributos. */
public class CoreRegras {
    public static final int FOR = 0, DES = 1, CON = 2, VON = 3, MEN = 4, ESP = 5;
    private static final UUID VIDA_UUID = UUID.fromString("a3f0b7c2-6d1e-4a58-9c34-1b2d5e7f8a90");
    public static final Set<UUID> CARREGANDO = ConcurrentHashMap.newKeySet();

    public static double efetivo(PlayerEntity p, int i) {
        Raca r = Raca.porIndice(CoreDados.raca(p));
        double v = (5.0 + CoreDados.attr(p, i) + Fusao.extra(p, i)) * r.mult[i] * Fusao.fator(p) * Idade.fator(p, i) * Ficha.fatorClasse(p, i);
        if (i != VON && i != MEN) v *= formaMult(p) * (CoreDados.dados(p).getBoolean("majin") ? 1.2 : 1);
        return v;
    }

    public static Forma forma(PlayerEntity p) { return Forma.porOrdinal(CoreDados.forma(p)); }
    public static double formaMult(PlayerEntity p) { Forma f = forma(p); return f == null ? 1.0 : (f == Forma.KAIOKEN ? 1.32 + 0.03 * Habilidade.KAIOKEN.nivel(p) : f.mult) * (CoreDados.maestria(p, f) >= 100 ? 1.1 : 1.0); }

    /** Gasto de ki por segundo, em % do maximo, ja com a maestria. */
    public static double consumo(PlayerEntity p, Forma f) { return f.consumo * (f == Forma.KAIOKEN ? 1.04 - 0.04 * Habilidade.KAIOKEN.nivel(p) : 1) * (1 - 0.7 * CoreDados.maestria(p, f) / 100.0); }

    public static void subirForma(ServerPlayerEntity p) {
        java.util.List<Forma> lista = Forma.da(Raca.porIndice(CoreDados.raca(p)));
        if (CoreDados.raca(p) < 0) { aviso(p, "dragonblockc.forma.sem_raca"); return; }
        Forma atual = forma(p);
        int idx = atual == null ? -1 : lista.indexOf(atual);
        Forma prox = null, trancada = null;
        for (int i = idx + 1; i < lista.size() && prox == null; i++) {
            Forma f = lista.get(i);
            if (f.escada(p)) prox = f; // o SSJ4 exige ter dominado o Oozaru dourado
            else if (trancada == null && f != Forma.KAIOKEN && f != Forma.MISTICO && f.falta(h -> h.nivel(p)) != null) trancada = f;
        }
        if (atual != null && atual.oozaru()) { // do Oozaru so se sobe do dourado, sob controle, direto para o SSJ4
            if (atual != Forma.OOZARU_DOURADO || !Oozaru.controla(p)) { aviso(p, "dragonblockc.oozaru.descontrole"); return; }
            prox = Forma.SSJ4.liberada(p) ? Forma.SSJ4 : null;
            trancada = Forma.SSJ4;
        }
        if (prox != null) entrar(p, prox); else if (trancada != null) trancada(p, trancada); else aviso(p, "dragonblockc.forma.maxima");
    }

    /** Diz qual habilidade falta evoluir. */
    private static void trancada(ServerPlayerEntity p, Forma f) {
        Habilidade h = f.falta(x -> x.nivel(p));
        if (h == null) { aviso(p, "dragonblockc.forma.oozaru_antes"); return; }
        aviso(p, "dragonblockc.forma.trancada", new net.minecraft.util.text.TranslationTextComponent("dragonblockc.forma." + f.id),
                new net.minecraft.util.text.TranslationTextComponent(h.chave(CoreDados.raca(p))), f.nivelDe(h));
    }

    /** Escolha direta no menu de acoes. A propria forma, ou -1, volta a base. */
    public static void escolherForma(ServerPlayerEntity p, int o) {
        Forma f = Forma.porOrdinal(o), atual = forma(p);
        if (atual != null && atual.oozaru()) { if (f == Forma.SSJ4 && atual == Forma.OOZARU_DOURADO && Oozaru.controla(p) && f.liberada(p)) entrar(p, f); else descerForma(p); return; }
        if (f == null || f == atual) {
            if (atual == null) return;
            CoreDados.setForma(p, -1);
            aplicarVida(p);
            com.jinryuu.dragonblockc.ModSons.tocar(p, com.jinryuu.dragonblockc.ModSons.FORMA_DESCER.get(), 1.0f);
            com.jinryuu.dragonblockc.rede.Rede.enviarVisual(p);
            return;
        }
        if (!Forma.da(Raca.porIndice(CoreDados.raca(p))).contains(f)) return;
        if (!f.liberada(p)) { trancada(p, f); return; }
        entrar(p, f);
    }

    private static void entrar(ServerPlayerEntity p, Forma prox) {
        if (CoreDados.ki(p) < kiMax(p) * 0.2) { aviso(p, "dragonblockc.forma.sem_ki"); return; }
        if (com.jinryuu.dragonblockc.cena.Cenas.emCena(p)) return;
        if (!CoreDados.jaUsou(p, prox) || Ficha.op(p, Ficha.CENA_SEMPRE)) { com.jinryuu.dragonblockc.cena.Cenas.iniciar(p, prox); return; }
        transformar(p, prox);
    }

    /** Muda de forma na hora, com rajada de ar, som e tremor. */
    public static void transformar(ServerPlayerEntity p, Forma f) {
        CoreDados.setForma(p, f.ordinal());
        CoreDados.marcarUsada(p, f);
        aplicarVida(p);
        com.jinryuu.dragonblockc.cena.Cenas.onda(p, f);
        com.jinryuu.dragonblockc.ki.Pressao.estouro(p);
        if (!com.jinryuu.dragonblockc.cena.Cenas.emCena(p)) p.sendStatusMessage(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.forma." + f.id), true);
        com.jinryuu.dragonblockc.rede.Rede.enviarVisual(p);
    }

    public static void descerForma(ServerPlayerEntity p) {
        Forma atual = forma(p);
        if (atual == null) return;
        if (atual.oozaru() && !Oozaru.controla(p)) { aviso(p, "dragonblockc.oozaru.descontrole"); return; }
        java.util.List<Forma> lista = Forma.da(Raca.porIndice(CoreDados.raca(p)));
        int idx = lista.indexOf(atual);
        while (idx > 0 && !lista.get(idx - 1).escada(p)) idx--;
        CoreDados.setForma(p, idx <= 0 ? -1 : lista.get(idx - 1).ordinal());
        aplicarVida(p);
        aviso(p, idx <= 0 ? "dragonblockc.forma.base" : "dragonblockc.forma.reduzida");
        com.jinryuu.dragonblockc.ModSons.tocar(p, com.jinryuu.dragonblockc.ModSons.FORMA_DESCER.get(), 1.0f);
        com.jinryuu.dragonblockc.rede.Rede.enviarVisual(p);
    }

    private static void aviso(ServerPlayerEntity p, String chave, Object... x) {
        p.sendStatusMessage(new net.minecraft.util.text.TranslationTextComponent(chave, x), true);
    }

    /** Numero do scouter: 10 pontos de atributo = cerca de 100; cresce com a forma e a liberacao. */
    public static long poder(PlayerEntity p) {
        if (!CoreDados.racaEscolhida(p)) return 5;
        double s = 0;
        for (int i = 0; i < CoreDados.ATRIBUTOS.length; i++) s += efetivo(p, i);
        return (long) (s * s / 25.0 * CoreDados.lib(p) / 100.0);
    }

    public static long kiMax(PlayerEntity p) { return (long) (100 + efetivo(p, VON) * 10 + efetivo(p, ESP) * 5); }
    public static double bonusVida(PlayerEntity p) { return (efetivo(p, CON) - 5) * 0.5; }
    public static double bonusDano(PlayerEntity p) { return (efetivo(p, FOR) - 5) * 0.2 * CoreDados.lib(p) / 100.0; }

    public static double fatorDefesa(PlayerEntity p) {
        double def = (efetivo(p, DES) - 5) * 0.5 + (efetivo(p, CON) - 5) * 0.25;
        return 100.0 / (100.0 + Math.max(0, def)) * (1 - 0.015 * Habilidade.RESISTENCIA.nivel(p));
    }

    /** Custo em TP para subir 'qtd' pontos a partir do valor atual. Long.MAX_VALUE se estourar. */
    public static long custoMelhoria(long atual, long qtd) {
        try {
            long a = Math.multiplyExact(qtd, 5L);
            long b = Math.multiplyExact(qtd, atual);
            long c = Math.multiplyExact(qtd, qtd - 1) / 2;
            return Math.addExact(Math.addExact(a, b), c);
        } catch (ArithmeticException e) {
            return Long.MAX_VALUE;
        }
    }

    /** Quantos pontos o TP compra de uma vez. */
    public static long maximoPagavel(long atual, long tp) {
        double b = atual + 4.5;
        long q = (long) Math.max(0, Math.sqrt(b * b + 2.0 * tp) - b) + 2; // raiz da conta de custoMelhoria, com folga para o arredondamento
        while (q > 0 && custoMelhoria(atual, q) > tp) q -= Math.max(1, q / 1_000_000);
        return q;
    }

    public static void aplicarVida(PlayerEntity p) {
        IAttributeInstance vida = p.getAttribute(SharedMonsterAttributes.MAX_HEALTH);
        if (vida == null) return;
        vida.removeModifier(VIDA_UUID);
        double extra = Math.min(bonusVida(p), Float.MAX_VALUE / 8.0);
        if (extra != 0) {
            vida.applyModifier(new AttributeModifier(VIDA_UUID, "dragonblockc_core_vida", extra, AttributeModifier.Operation.ADDITION));
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    public static void ajustarLiberacao(ServerPlayerEntity p, int delta) {
        CoreDados.setLib(p, CoreDados.lib(p) + delta);
        aviso(p, "dragonblockc.liberacao", CoreDados.lib(p));
        aplicarVida(p);
    }
}
