package com.jinryuu.dragonblockc.core;

import com.jinryuu.dragonblockc.DragonBlockC;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/** Tira os tetos que o jogo poe nos atributos e o que dependia deles. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class SemLimite {
    /** Continua crescendo depois do ponto em que antes parava, so que mais devagar. Nunca chega a um teto. */
    public static double teto(double x, double antigo) { return x <= antigo ? x : antigo * (1 + Math.log(x / antigo)); }

    /** O jogo corta a vida maxima em 1024 e o dano em 2048. Chamado nos dois lados, no carregamento. */
    public static void soltar() {
        soltar(SharedMonsterAttributes.MAX_HEALTH, 1024);
        soltar(SharedMonsterAttributes.ATTACK_DAMAGE, 2048);
    }

    /** O campo do maximo muda de nome fora do ambiente de desenvolvimento: e achado pelo valor. */
    private static void soltar(IAttribute a, double atual) {
        try {
            for (Class<?> c = a.getClass(); c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (f.getType() != double.class || Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    if (f.getDouble(a) != atual) continue;
                    f.setDouble(a, Float.MAX_VALUE / 4.0); // a vida e guardada em float
                    return;
                }
            }
            LogManager.getLogger().warn("Dragon Block C: limite de atributo nao encontrado (outro mod ja mudou?)");
        } catch (Exception x) { LogManager.getLogger().error("Dragon Block C: nao foi possivel tirar o limite dos atributos", x); }
    }

    /** Com milhares de pontos de vida, 1 por vez levaria horas: alimentado e fora de luta, recupera 1% por segundo. */
    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 20 != 0) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        if (!p.isAlive() || p.getMaxHealth() < 60 || p.getHealth() >= p.getMaxHealth() || p.getFoodStats().getFoodLevel() < 14 || CoreDados.emRecarga(p, "ferido")) return;
        p.heal(p.getMaxHealth() * 0.01f);
    }
}
