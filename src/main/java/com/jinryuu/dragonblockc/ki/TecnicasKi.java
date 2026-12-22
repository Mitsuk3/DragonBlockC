package com.jinryuu.dragonblockc.ki;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModEntidades;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Oozaru;
import com.jinryuu.dragonblockc.core.Racas;
import com.jinryuu.dragonblockc.movimento.Movimento;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Escolha, preparo e disparo das tecnicas (sempre no servidor). */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class TecnicasKi {
    private static final int AURA_PADRAO = 0x80C8FF;
    /** A partir deste numero, a tecnica escolhida e uma das criadas pelo jogador. */
    public static final int PROPRIA = 1000;
    private static final Map<UUID, Preparo> PREPAROS = new HashMap<>();

    private static class Preparo {
        final Golpe golpe;
        final double dano;
        KiEntity carga;
        int ticks, tiro;
        Preparo(Golpe g, double dano) { golpe = g; this.dano = dano; ticks = g.preparo; }
    }

    /** Pose da tecnica em preparo (ver Golpe.Lancamento), ou -1. */
    public static int preparando(PlayerEntity p) {
        Preparo pr = PREPAROS.get(p.getUniqueID());
        return pr == null ? -1 : pr.golpe.lancamento.ordinal();
    }

    /** Cor de ki do jogador: a escolhida no desejo/criacao, ou azul-claro. */
    public static int corKi(PlayerEntity p) {
        int c = CoreDados.corAura(p);
        return c >= 0 ? c : AURA_PADRAO;
    }

    private static boolean serve(PlayerEntity p, Tecnica t) { return t.pontos <= CoreDados.totalPontos(p) && t.serve(CoreDados.raca(p)); }

    /** Primeiro as do jogo, depois as criadas. */
    public static void proxima(ServerPlayerEntity p) {
        Tecnica[] todas = Tecnica.values();
        List<Golpe> minhas = TecnicasProprias.lista(p);
        int i = CoreDados.tecnica(p);
        if (i >= PROPRIA) i = i - PROPRIA + 1 < minhas.size() ? i + 1 : -1;
        if (i < PROPRIA) {
            do i++; while (i < todas.length && !serve(p, todas[i])); // RAJADA exige 0: sempre ha uma
            if (i >= todas.length) i = minhas.isEmpty() ? 0 : PROPRIA;
        }
        escolher(p, i);
        if (i != 0) return;
        for (Tecnica t : todas) {
            if (t.pontos <= CoreDados.totalPontos(p) || !t.serve(CoreDados.raca(p))) continue; // mostra a proxima a liberar quando a lista da a volta
            p.sendStatusMessage(nome(p, 0).appendSibling(new TranslationTextComponent("dragonblockc.tecnica.proxima", t.pontos)), true);
            break;
        }
    }

    public static void escolher(ServerPlayerEntity p, int i) {
        CoreDados.setTecnica(p, i);
        p.sendStatusMessage(nome(p, i), true);
    }

    public static ITextComponent nome(PlayerEntity p, int i) {
        if (i < PROPRIA) return new TranslationTextComponent("dragonblockc.tecnica." + Tecnica.porOrdinal(i).id);
        List<Golpe> l = TecnicasProprias.lista(p);
        return new StringTextComponent(i - PROPRIA < l.size() ? l.get(i - PROPRIA).nome : "?");
    }

    public static void disparar(ServerPlayerEntity p) {
        if (PREPAROS.containsKey(p.getUniqueID()) || !p.isAlive() || p.isSpectator()) return;
        int i = CoreDados.tecnica(p);
        Golpe g;
        if (i >= PROPRIA) {
            List<Golpe> l = TecnicasProprias.lista(p);
            if (i - PROPRIA >= l.size()) { CoreDados.setTecnica(p, 0); return; }
            g = l.get(i - PROPRIA);
            if (g.pontos() > CoreDados.totalPontos(p)) { aviso(p, "dragonblockc.tecnica.fraco", g.pontos()); return; }
            if (CoreDados.emRecarga(p, "tec" + (i - PROPRIA))) { aviso(p, "dragonblockc.tecnica.recarga", CoreDados.restaRecarga(p, "tec" + (i - PROPRIA)) / 20 + 1); return; }
        } else {
            Tecnica t = Tecnica.porOrdinal(i);
            if (!serve(p, t)) { t = Tecnica.RAJADA; CoreDados.setTecnica(p, 0); }
            g = Golpe.de(t, t.cor >= 0 ? t.cor : corKi(p));
        }
        int lib = CoreDados.lib(p);
        double custo = (10 + CoreRegras.kiMax(p) * g.custo) * lib / 100.0;
        custo *= 100.0 / (100.0 + Math.max(0, CoreRegras.efetivo(p, CoreRegras.MEN) - 5)); // mente alta gasta menos
        custo *= Racas.fatorCustoKi(p);
        long gasto = Math.max(1, (long) custo), ki = CoreDados.ki(p);
        if (ki < gasto) { aviso(p, "dragonblockc.sem_ki"); return; }
        CoreDados.setKi(p, ki - gasto);
        double dano = (4 + CoreRegras.efetivo(p, CoreRegras.ESP) * 0.4 * lib / 100.0) * g.dano;
        Preparo pr = new Preparo(g, dano);
        PREPAROS.put(p.getUniqueID(), pr);
        if (i >= PROPRIA) CoreDados.iniciarRecarga(p, "tec" + (i - PROPRIA), g.preparo + g.recarga);
        if (g.preparo > 0) pr.carga = nova(p, g, dano);
        if (g.somDaCarga() != null && g.preparo > 0) som(p, g.somDaCarga());
        if (!g.grito.isEmpty()) gritar(p, g.grito);
        Rede.enviarVisual(p);
    }

    private static KiEntity nova(ServerPlayerEntity p, Golpe g, double dano) {
        KiEntity k = ModEntidades.KI.get().create(p.world);
        if (k == null) return null;
        k.carregar(p, g, dano);
        p.world.addEntity(k);
        return k;
    }

    /** So quem esta perto ouve. */
    private static void gritar(ServerPlayerEntity p, String texto) {
        ITextComponent t = new StringTextComponent("<").appendSibling(p.getDisplayName()).appendText("> " + texto);
        for (PlayerEntity o : p.world.getPlayers()) if (o.getDistance(p) < 48) o.sendMessage(t);
    }

    private static void aviso(ServerPlayerEntity p, String chave, Object... x) { p.sendStatusMessage(new TranslationTextComponent(chave, x), true); }

    private static void som(ServerPlayerEntity p, SoundEvent s) {
        if (s != null) p.world.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), s, SoundCategory.PLAYERS, 1.5f, 1.0f);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        Preparo pr = PREPAROS.get(p.getUniqueID());
        if (pr == null) return;
        Golpe g = pr.golpe;
        if (!p.isAlive() || p.isSpectator()) { largar(p); return; }
        if (pr.ticks-- > 0) {
            if (pr.tiro == 0 && !g.andar) p.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 4, 9, false, false));
            return;
        }
        if (pr.tiro == 0) {
            if (g.aparecer) {
                LivingEntity alvo = Racas.naMira(p, 40);
                if (alvo != null) Movimento.aparecerAtras(p, alvo, 2.2 + g.raio);
            }
            som(p, g.somDoDisparo());
        }
        KiEntity k = pr.tiro == 0 && pr.carga != null && pr.carga.isAlive() && pr.carga.world == p.world ? pr.carga : nova(p, g, pr.dano);
        if (k != null) soltar(p, g, k, pr.tiro);
        pr.carga = null;
        if (++pr.tiro >= g.tiros) { PREPAROS.remove(p.getUniqueID()); Rede.enviarVisual(p); }
        else pr.ticks = g.lancamento == Golpe.Lancamento.GIRO ? 0 : 1;
    }

    private static void soltar(ServerPlayerEntity p, Golpe g, KiEntity k, int tiro) {
        Vec3d de = KiEntity.saida(p, g, KiEntity.escala(p), true, 1, tiro), olhar = p.getLookVec();
        if (g.origem == Tecnica.LUA_FALSA.ordinal()) { Oozaru.luaFalsa(p); k.soltar(de, new Vec3d(0, 1, 0)); return; }
        if (g.trajetoria == Golpe.Trajetoria.METEORO) { // cai do ceu em cima do ponto da mira
            Vec3d olho = p.getEyePosition(1), longe = olho.add(olhar.scale(20 + g.nAlcance * 6));
            BlockRayTraceResult r = p.world.rayTraceBlocks(new RayTraceContext(olho, longe, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, p));
            double abre = g.tiros > 1 || g.nEspalha > 0 ? 1.5 + g.nEspalha : 0;
            Vec3d alvo = r.getHitVec().add(p.getRNG().nextGaussian() * abre * 0.6, 0, p.getRNG().nextGaussian() * abre * 0.6);
            Vec3d ceu = alvo.add(p.getRNG().nextGaussian() * 2, 16 + g.velocidade * 4, p.getRNG().nextGaussian() * 2);
            k.soltar(ceu, alvo.subtract(ceu));
            return;
        }
        // Mira o ponto para onde o jogador olha, e nao paralelo ao olhar: a mao fica fora do centro da tela.
        Vec3d dir;
        if (g.lancamento == Golpe.Lancamento.GIRO && g.tiros > 1) {
            double a = Math.toRadians(p.rotationYaw) + tiro * Math.PI * 2 / g.tiros;
            dir = new Vec3d(-Math.sin(a), olhar.y * 0.5, Math.cos(a));
        } else dir = p.getEyePosition(1).add(olhar.scale(24)).subtract(de).normalize();
        double solto = g.nEspalha * 0.02;
        if (solto > 0) dir = dir.add(p.getRNG().nextGaussian() * solto, p.getRNG().nextGaussian() * solto, p.getRNG().nextGaussian() * solto);
        k.soltar(de, dir);
    }

    private static void largar(PlayerEntity p) {
        Preparo pr = PREPAROS.remove(p.getUniqueID());
        if (pr != null && pr.carga != null) pr.carga.remove();
    }

    /** O escudo de ki entra depois da forca e da defesa. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void escudo(LivingHurtEvent e) {
        if (e.getEntityLiving().world.isRemote || KiEntity.ESCUDOS.isEmpty() || e.getSource() == DamageSource.OUT_OF_WORLD) return;
        float passa = KiEntity.absorver(e.getEntityLiving(), e.getAmount());
        if (passa <= 0) e.setCanceled(true); else e.setAmount(passa);
    }

    @SubscribeEvent
    public static void saiu(PlayerEvent.PlayerLoggedOutEvent e) { largar(e.getPlayer()); }
}
