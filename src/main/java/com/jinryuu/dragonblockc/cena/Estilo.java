package com.jinryuu.dragonblockc.cena;

import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.Forma;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.server.ServerWorld;

/** Cada familia de transformacao tem a sua cena: camera (ver client.Cinema), som e o que acontece em volta do corpo. */
public enum Estilo {
    /** Kaioken e reforcos simples: a aura estoura em ondas curtas. */
    CHAMA,
    /** Super Saiyajin: raios caem em volta e as pedras sobem. */
    RAIOS,
    /** SSJ3 e formas pesadas: a terra inteira treme, a camera fica longe. */
    TERREMOTO,
    /** Formas divinas: silencio, espirais de luz e uma camera que sobe devagar. */
    DIVINO,
    /** Oozaru: primeiro a lua, depois o coracao e o rugido. */
    LUA,
    /** Fera, arcosianos e majins finais: escuridao, close nos olhos. */
    SOMBRIO,
    /** Androides: aneis de varredura e pulsos do reator. */
    MAQUINA,
    /** Namekuseijins: a vida do planeta sobe do chao. */
    NATUREZA;

    public static Estilo de(Forma f) {
        switch (f) {
            case SSJ: case SSJ_G2: case SSJ_G3: case SSJ_TOTAL: case SSJ2: case POTENCIAL: return RAIOS;
            case SSJ3: case SSJ4: case KI_TOTAL: case ARCO_100: case MAJIN_ABSOLUTO: case ANDROIDE_FUSAO: return TERREMOTO;
            case SSJ_GOD: case SSJ_BLUE: case MISTICO: case DIVINO_HUMANO: case ARCO_DOURADA: case MAJIN_DIVINO: case KAIO_RITUAL: case KAIO_LUZ: case KAIO_ROSE: return DIVINO;
            case OOZARU: case OOZARU_DOURADO: return LUA;
            case FERA: case ARCO_NEGRA: case ARCO_FINAL: case MAJIN_PURO: return SOMBRIO;
            case ANDROIDE_SOBRECARGA: case ANDROIDE_SUPER: case ANDROIDE_INFINITO: return MAQUINA;
            case NAMEK_FORCA: case NAMEK_SUPER: case NAMEK_ANCESTRAL: case NAMEK_LARANJA: return NATUREZA;
            default: return CHAMA;
        }
    }

    private static RedstoneParticleData po(int cor, float s) { return new RedstoneParticleData((cor >> 16 & 255) / 255f, (cor >> 8 & 255) / 255f, (cor & 255) / 255f, s); }
    private static void ponto(ServerWorld m, IParticleData t, double x, double y, double z, double vx, double vy, double vz, double v) { m.spawnParticle(t, x, y, z, 0, vx, vy, vz, v); }
    private static void som(ServerPlayerEntity p, SoundEvent s, float vol, float tom) { p.world.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), s, SoundCategory.PLAYERS, vol, tom); }

    /** Um tick antes da explosao. f vai de 0 a 1. */
    void antes(ServerWorld m, ServerPlayerEntity p, Forma forma, int t, float f) {
        double x = p.getPosX(), y = p.getPosY(), z = p.getPosZ();
        switch (this) {
            case CHAMA:
                if (t % 20 == 0) for (int i = 0; i < 24; i++) { double a = i * Math.PI / 12; ponto(m, ParticleTypes.CLOUD, x + Math.cos(a), y + 0.2, z + Math.sin(a), Math.cos(a), 0.05, Math.sin(a), 0.25 + f * 0.3); }
                m.spawnParticle(po(forma.cor, 1.6f), x, y + 1, z, 3 + (int) (f * 10), 0.4 + f * 0.5, 0.9, 0.4 + f * 0.5, 0);
                if (t % 20 == 0) som(p, ModSons.FORMA_AURA.get(), 0.7f + f, 0.9f + f * 0.4f);
                break;
            case RAIOS:
                if (t == 45 || t == 68 || t == 84 || t == 98) {
                    double a = m.rand.nextDouble() * 6.28, d = 7 + m.rand.nextInt(6);
                    m.addLightningBolt(new LightningBoltEntity(m, x + Math.cos(a) * d, y, z + Math.sin(a) * d, true)); // so o clarao e o som
                }
                if (t % 3 == 0) m.spawnParticle(ParticleTypes.CRIT, x, y + 1, z, 4 + (int) (f * 12), 0.6, 1, 0.6, 0.3);
                break;
            case TERREMOTO:
                if (t % 9 == 0) som(p, SoundEvents.ENTITY_GENERIC_EXPLODE, 0.35f + f * 0.6f, 0.5f);
                for (int i = 0; i < 3; i++) { double a = m.rand.nextDouble() * 6.28, d = 4 + m.rand.nextDouble() * 9; m.spawnParticle(ParticleTypes.LARGE_SMOKE, x + Math.cos(a) * d, y + 0.2, z + Math.sin(a) * d, 1, 0.2, 0.1, 0.2, 0.02); }
                break;
            case DIVINO:
                for (int i = 0; i < 3; i++) { // tres fios de luz subindo em espiral
                    double a = t * 0.16 + i * 2.094, h = (t * 0.05 + i * 0.9) % 3, r = 1.8 - 0.4 * h;
                    ponto(m, ParticleTypes.END_ROD, x + Math.cos(a) * r, y + h, z + Math.sin(a) * r, 0, 0.3, 0, 0.1);
                    m.spawnParticle(po(forma.cor, 1.2f), x + Math.cos(a) * r, y + h, z + Math.sin(a) * r, 1, 0, 0, 0, 0);
                }
                if (t % 26 == 0) som(p, SoundEvents.BLOCK_BEACON_POWER_SELECT, 0.7f, 0.6f + f * 0.8f);
                break;
            case LUA:
                if (t % (f < 0.5 ? 18 : 9) == 0) som(p, SoundEvents.BLOCK_NOTE_BLOCK_BASEDRUM, 2, 0.5f);
                if (t % (f < 0.5 ? 18 : 9) == 4) som(p, SoundEvents.BLOCK_NOTE_BLOCK_BASEDRUM, 1.4f, 0.55f);
                if (t == 70) som(p, ModSons.OOZARU_RUGIDO.get(), 0.8f, 1.4f);
                if (t > 60) m.spawnParticle(po(forma.cor, 2.4f), x, y + 1 + f, z, 8, 0.5 + f, 1 + f, 0.5 + f, 0);
                break;
            case SOMBRIO:
                m.spawnParticle(ParticleTypes.SMOKE, x, y + 0.3, z, 4 + (int) (f * 14), 1.6 - f, 0.3, 1.6 - f, 0.01);
                for (int i = 0; i < 4; i++) { double a = m.rand.nextDouble() * 6.28, r = 2 + m.rand.nextDouble() * 3; ponto(m, ParticleTypes.PORTAL, x + Math.cos(a) * r, y + m.rand.nextDouble() * 2, z + Math.sin(a) * r, -Math.cos(a), 0, -Math.sin(a), r * 0.5); }
                if (t % 30 == 0) som(p, SoundEvents.ENTITY_WITHER_AMBIENT, 0.5f, 0.5f + f * 0.3f);
                break;
            case MAQUINA: {
                double h = Math.abs(t % 40 / 20.0 - 1) * 2; // anel de varredura sobe e desce
                if (t % 2 == 0) for (int i = 0; i < 14; i++) { double a = i * Math.PI / 7; m.spawnParticle(po(forma.cor, 0.9f), x + Math.cos(a) * 1.1, y + h, z + Math.sin(a) * 1.1, 1, 0, 0, 0, 0); }
                if (t % (f < 0.5 ? 14 : 6) == 0) som(p, ModSons.SCOUTER_LIGAR.get(), 0.7f, 0.8f + f);
                break;
            }
            case NATUREZA:
                for (int i = 0; i < 3; i++) { double a = m.rand.nextDouble() * 6.28, r = 1 + m.rand.nextDouble() * 4; ponto(m, ParticleTypes.HAPPY_VILLAGER, x + Math.cos(a) * r, y + 0.2, z + Math.sin(a) * r, -Math.cos(a), 1.5, -Math.sin(a), 0.3); }
                if (t % 4 == 0) m.spawnParticle(po(forma.cor, 1.8f), x, y + f * 2, z, 6, 0.8, 0.2, 0.8, 0);
                if (t % 24 == 0) som(p, ModSons.RACA_REGENERAR.get(), 0.7f, 0.6f + f * 0.5f);
                break;
            default: break;
        }
    }

    /** No instante da explosao. */
    void explodir(ServerWorld m, ServerPlayerEntity p, Forma forma) {
        double x = p.getPosX(), y = p.getPosY(), z = p.getPosZ();
        switch (this) {
            case RAIOS: m.addLightningBolt(new LightningBoltEntity(m, x, y + 2, z, true)); break;
            case LUA: som(p, ModSons.OOZARU_RUGIDO.get(), 2.5f, 0.85f); break;
            case DIVINO:
                som(p, SoundEvents.BLOCK_BEACON_ACTIVATE, 1.5f, 1.2f);
                for (int i = 0; i < 60; i++) ponto(m, ParticleTypes.END_ROD, x, y + i * 0.25, z, (m.rand.nextDouble() - 0.5), 0.6, (m.rand.nextDouble() - 0.5), 0.25);
                break;
            case SOMBRIO: som(p, SoundEvents.ENTITY_WITHER_SPAWN, 0.7f, 0.8f); m.spawnParticle(ParticleTypes.LARGE_SMOKE, x, y + 1, z, 80, 1.5, 1, 1.5, 0.12); break;
            case MAQUINA: som(p, SoundEvents.BLOCK_CONDUIT_ACTIVATE, 1.6f, 1.3f); break;
            case NATUREZA: m.spawnParticle(ParticleTypes.HAPPY_VILLAGER, x, y + 1, z, 120, 5, 1, 5, 0.1); break;
            case TERREMOTO: som(p, SoundEvents.ENTITY_GENERIC_EXPLODE, 2, 0.6f); m.spawnParticle(ParticleTypes.EXPLOSION, x, y + 0.5, z, 30, 6, 0.6, 6, 0); break;
            default: break;
        }
    }

    /** Quanto o chao treme antes da explosao. */
    float tremor() { return this == TERREMOTO ? 3.2f : this == DIVINO || this == MAQUINA ? 0.3f : this == NATUREZA ? 0.8f : 1.5f; }
    /** Pedacos de chao subindo. */
    double poeira() { return this == TERREMOTO ? 2.2 : this == DIVINO || this == MAQUINA ? 0.15 : this == SOMBRIO ? 0.5 : 1; }
}
