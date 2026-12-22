package com.jinryuu.dragonblockc.core;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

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
        double v = (5 + CoreDados.attr(p, i)) * r.mult[i];
        if (i != VON && i != MEN) v *= formaMult(p);
        return v;
    }

    public static Forma forma(PlayerEntity p) { return Forma.porOrdinal(CoreDados.forma(p)); }
    public static double formaMult(PlayerEntity p) { Forma f = forma(p); return f == null ? 1.0 : f.mult; }

    public static void subirForma(ServerPlayerEntity p) {
        java.util.List<Forma> lista = Forma.da(Raca.porIndice(CoreDados.raca(p)));
        if (CoreDados.raca(p) < 0) { aviso(p, "Escolha uma raça primeiro (/jrmc raca)."); return; }
        Forma atual = forma(p);
        int idx = atual == null ? -1 : lista.indexOf(atual);
        if (idx + 1 >= lista.size()) { aviso(p, "Você já está na forma máxima."); return; }
        Forma prox = lista.get(idx + 1);
        long total = CoreDados.totalPontos(p);
        if (total < prox.limiar) {
            aviso(p, "Poder insuficiente: precisa de " + prox.limiar + " pontos em atributos (você tem " + total + ").");
            return;
        }
        if (CoreDados.ki(p) < kiMax(p) * 0.2) { aviso(p, "Ki insuficiente para se transformar (mínimo 20%)."); return; }
        CoreDados.setForma(p, prox.ordinal());
        aplicarVida(p);
        p.sendStatusMessage(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.forma." + prox.id), true);
    }

    public static void descerForma(ServerPlayerEntity p) {
        Forma atual = forma(p);
        if (atual == null) return;
        java.util.List<Forma> lista = Forma.da(Raca.porIndice(CoreDados.raca(p)));
        int idx = lista.indexOf(atual);
        CoreDados.setForma(p, idx <= 0 ? -1 : lista.get(idx - 1).ordinal());
        aplicarVida(p);
        aviso(p, idx <= 0 ? "Forma base." : "Forma reduzida.");
    }

    private static void aviso(ServerPlayerEntity p, String texto) {
        p.sendStatusMessage(new StringTextComponent(texto), true);
    }

    public static long kiMax(PlayerEntity p) { return (long) (100 + efetivo(p, VON) * 10 + efetivo(p, ESP) * 5); }
    public static double bonusVida(PlayerEntity p) { return (efetivo(p, CON) - 5) * 0.5; }
    public static double bonusDano(PlayerEntity p) { return (efetivo(p, FOR) - 5) * 0.2 * CoreDados.lib(p) / 100.0; }

    public static double fatorDefesa(PlayerEntity p) {
        double def = (efetivo(p, DES) - 5) * 0.5 + (efetivo(p, CON) - 5) * 0.25;
        return 100.0 / (100.0 + Math.max(0, def));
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

    public static void aplicarVida(PlayerEntity p) {
        IAttributeInstance vida = p.getAttribute(SharedMonsterAttributes.MAX_HEALTH);
        if (vida == null) return;
        vida.removeModifier(VIDA_UUID);
        double extra = bonusVida(p);
        if (extra != 0) {
            vida.applyModifier(new AttributeModifier(VIDA_UUID, "dragonblockc_core_vida", extra, AttributeModifier.Operation.ADDITION));
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    public static void ajustarLiberacao(ServerPlayerEntity p, int delta) {
        CoreDados.setLib(p, CoreDados.lib(p) + delta);
        p.sendStatusMessage(new StringTextComponent("Liberação de poder: " + CoreDados.lib(p) + "%"), true);
        aplicarVida(p);
    }

    /** Rajada de ki: gasta ki e causa dano no primeiro alvo a frente (ate 20 blocos). */
    public static void dispararKi(ServerPlayerEntity p) {
        int lib = CoreDados.lib(p);
        double custo = (20 + kiMax(p) * 0.05) * lib / 100.0;
        custo *= 100.0 / (100.0 + Math.max(0, efetivo(p, MEN) - 5));
        long gasto = Math.max(1, (long) custo);
        long ki = CoreDados.ki(p);
        if (ki < gasto) {
            p.sendStatusMessage(new StringTextComponent("Ki insuficiente!"), true);
            return;
        }
        CoreDados.setKi(p, ki - gasto);
        double dano = 4 + efetivo(p, ESP) * 0.4 * lib / 100.0;
        Vec3d olhar = p.getLookVec();
        Vec3d inicio = p.getEyePosition(1.0f);
        ServerWorld mundo = (ServerWorld) p.world;
        for (int i = 1; i <= 20; i++) {
            Vec3d ponto = inicio.add(olhar.scale(i));
            mundo.spawnParticle(ParticleTypes.END_ROD, ponto.x, ponto.y, ponto.z, 3, 0.1, 0.1, 0.1, 0.0);
            AxisAlignedBB caixa = new AxisAlignedBB(ponto.x - 1.2, ponto.y - 1.2, ponto.z - 1.2, ponto.x + 1.2, ponto.y + 1.2, ponto.z + 1.2);
            for (LivingEntity alvo : mundo.getEntitiesWithinAABB(LivingEntity.class, caixa)) {
                if (alvo != p) {
                    alvo.attackEntityFrom(DamageSource.causePlayerDamage(p), (float) dano);
                    return;
                }
            }
        }
    }
}
