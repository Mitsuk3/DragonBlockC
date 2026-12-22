package com.jinryuu.dragonblockc.teste;

import com.jinryuu.dragonblockc.*;
import com.jinryuu.dragonblockc.core.*;
import com.jinryuu.dragonblockc.mundo.*;
import com.jinryuu.dragonblockc.saga.*;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;
import static com.jinryuu.dragonblockc.teste.TesteNoJogo.diz;

/** Joga todas as missoes de todas as trilhas: vai ao lugar, vence, fala, transforma-se e pega o premio. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class TesteSaga {
    static boolean ativo, fim;
    static int t, conta, antes = -1, espera, ok, falhas, raca = 1;
    static final Map<String, BlockPos> BIOMAS = new HashMap<>();

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !ativo || TesteNoJogo.sv() == null) return;
        ServerPlayerEntity p = Roteiro.eu();
        p.abilities.disableDamage = true; p.setHealth(p.getMaxHealth());
        if (espera > 0) { espera--; return; }
        try { passo(p); } catch (Throwable x) { diz("ERRO saga " + t + "/" + SagaServidor.feitas(p, t) + " " + x); x.printStackTrace(); SagaServidor.pularPara(p, t, SagaServidor.feitas(p, t) + 1); falhas++; }
    }

    static void passo(ServerPlayerEntity p) throws Throwable {
        Missao m = SagaServidor.missaoAtual(p, t);
        int n = SagaServidor.feitas(p, t);
        if (n != antes) { if (antes >= 0 && conta < 900) ok++; antes = n; conta = 0; }
        if (m == null || conta < 0) {
            diz("SAGA trilha " + SagaServidor.TRILHAS[t] + (t == 4 ? raca : "") + " acabou em " + n + "/" + SagaServidor.total(p, t) + " ok=" + ok + " falhas=" + falhas + " alin=" + Ficha.alinhamento(p) + " tp=" + CoreDados.tp(p));
            antes = -1; conta = 0;
            if (t < 4) { t++; CoreDados.setForma(p, -1); return; }
            raca++;
            if (raca == 8) raca = 0;
            if (raca == 1) { CoreDados.setRaca(p, 1); ativo = false; fim = true; return; }
            CoreDados.setRaca(p, raca); CoreDados.setForma(p, -1); SagaServidor.pularPara(p, 4, 0);
            return;
        }
        if (++conta > 900) { diz("FALHA missao " + t + "/" + n + " " + m.titulo + " falta=" + (SagaServidor.falta(p, t) == null ? "?" : SagaServidor.falta(p, t).tipo + " " + SagaServidor.falta(p, t).quem) + " pronta=" + SagaServidor.pronta(p, t)); falhas++; SagaServidor.pularPara(p, t, n + 1); return; }
        if (SagaServidor.pronta(p, t)) { if (m.escolha) SagaServidor.premio(p, t, conta % 3 == 0 ? 0 : 1); else SagaServidor.apertar(p, t, 0); return; }
        Missao.Objetivo o = SagaServidor.falta(p, t);
        if (o == null) { SagaServidor.apertar(p, t, 0); return; }
        boolean s = CoreDados.raca(p) == 1 || CoreDados.raca(p) == 2;
        for (Missao.Objetivo c : m.objetivos(s)) { if (c == o) break; if (c.continua && ir(p, c)) return; }
        switch (o.tipo) {
            case LUGAR: case BIOMA: if (ir(p, o)) return; break;
            case FORMA: for (Forma f : Forma.values()) if (f.id.equals(o.quem)) CoreDados.setForma(p, f.ordinal()); break;
            case NIVEL: CoreDados.setForma(p, Forma.da(Raca.porIndice(CoreDados.raca(p))).get(o.quantos - 1).ordinal()); break;
            case TP: CoreDados.setTp(p, CoreDados.tp(p) + o.quantos + 5); break;
            case ITEM: p.inventory.clear(); p.inventory.addItemStackToInventory(new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation("dragonblockc", o.quem)), o.quantos)); break;
            case FALA: { LutadorEntity l = ModEntidades.LUTADOR.get().create(p.world); l.vestir(o.quem); l.setPosition(p.getPosX(), p.getPosY(), p.getPosZ()); Conversas.falar(l, p); break; }
            default: break;
        }
        SagaServidor.conferir(p, t);
        for (ChefeEntity c : p.world.getEntitiesWithinAABB(ChefeEntity.class, p.getBoundingBox().grow(120))) if (c.isAlive() && conta % 3 == 0) { c.hurtResistantTime = 0; c.setHealth(1); c.attackEntityFrom(DamageSource.causePlayerDamage(p), 1e8f); }
    }

    /** true se precisou viajar. */
    static boolean ir(ServerPlayerEntity p, Missao.Objetivo o) {
        if (o.tipo == Missao.Tipo.LUGAR) {
            if (SagaServidor.noLugar(p.world, o.quem)) return false;
            DimensionType d = o.quem.equals("namek") ? ModNamek.tipo() : o.quem.equals("tempo") ? ModMundos.tipoTempo() : o.quem.equals("nulo") ? ModMundos.tipoNulo() : o.quem.equals("alem") ? ModMundos.tipoAlem() : DimensionType.OVERWORLD;
            Vec3d v = o.quem.equals("tempo") ? new Vec3d(55, 36, 60) : o.quem.equals("nulo") ? ModMundos.CHEGADA_NULO : o.quem.equals("alem") ? ModMundos.CHEGADA_ALEM : new Vec3d(300, 120, 300);
            Lugares.preparar(p.server.getWorld(d), new BlockPos(v));
            p.teleport(p.server.getWorld(d), v.x, v.y, v.z, 0, 0);
        } else {
            if (SagaServidor.servem(p.world.getBiome(p.getPosition()), o.quem)) return false;
            BlockPos b = BIOMAS.computeIfAbsent(o.quem, q -> { List<net.minecraft.world.biome.Biome> l = new ArrayList<>(); for (net.minecraft.world.biome.Biome x : net.minecraftforge.registries.ForgeRegistries.BIOMES) if (SagaServidor.servem(x, q)) l.add(x);
                return p.getServerWorld().getChunkProvider().getChunkGenerator().getBiomeProvider().func_225531_a_(0, 64, 0, 4000, l, new Random(1)); });
            if (b == null) { diz("FALHA sem bioma " + o.quem); return false; }
            p.teleport(p.getServerWorld(), b.getX(), 120, b.getZ(), 0, 0);
        }
        espera = 15;
        return true;
    }
}
