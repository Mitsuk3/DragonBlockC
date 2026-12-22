package com.jinryuu.dragonblockc.core;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.ModItems;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.cena.Cenas;
import com.jinryuu.dragonblockc.movimento.Movimento;
import com.jinryuu.dragonblockc.rede.PacoteEfeito;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.GameType;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Fusao de dois jogadores (tecla N nos dois, perto um do outro). Quem pediu controla o corpo; o outro assiste pelos olhos dele.
 * Danca: 8 minutos, pode falhar se os poderes forem muito diferentes. Potara (brincos na mao de quem pede): 25 minutos, nunca falha.
 * Namekuseijins tambem se fundem com moradores de Namekusei, para sempre.
 */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Fusao {
    private static final String TAG = "fusao", HOSPEDE = "hospede";
    private static final int DANCA = 110;
    private static final Map<UUID, Pedido> PEDIDOS = new HashMap<>();
    private static final Map<UUID, Danca> DANCAS = new HashMap<>();

    private static class Pedido { UUID para; long ate; }
    private static class Danca { UUID a, b; int ticks; boolean potara; }

    // ------------------------------------------------------------------ efeitos nos atributos

    public static boolean ativa(PlayerEntity p) { return CoreDados.dados(p).contains(TAG); }
    private static CompoundNBT dados(PlayerEntity p) { return CoreDados.dados(p).getCompound(TAG); }

    /** Pontos emprestados pelo parceiro. */
    public static long extra(PlayerEntity p, int i) { return ativa(p) ? dados(p).getLong("a" + i) : 0; }

    public static double fator(PlayerEntity p) {
        if (!ativa(p)) return 1;
        return dados(p).getInt("tipo") == 3 ? 0.35 : dados(p).getInt("tipo") == 2 ? 1.5 : 1.3;
    }

    /** Aparencia misturada: penteado de quem controla, cores no meio do caminho. */
    static void vestir(PlayerEntity p, Visual v) {
        if (!ativa(p)) return;
        CompoundNBT d = dados(p);
        v.fusao = d.getInt("tipo");
        v.corCabelo = meio(v.corCabelo, d.getInt("corCabelo"));
        v.corPele = meio(v.corPele, d.getInt("corPele"));
        v.corAura = meio(v.corAura < 0 ? 0x80C8FF : v.corAura, d.getInt("corAura"));
    }
    private static int meio(int a, int b) { return ((a >> 1) & 0x7F7F7F) + ((b >> 1) & 0x7F7F7F); }

    // ------------------------------------------------------------------ pedido

    public static void pedir(ServerPlayerEntity p) {
        if (!CoreDados.racaEscolhida(p) || ocupado(p)) return;
        LivingEntity alvo = Racas.naMira(p, 5);
        if (alvo instanceof LutadorEntity && CoreDados.raca(p) == Raca.NAMEKUSEIJIN.ordinal()) { comMorador(p, (LutadorEntity) alvo); return; }
        if (Habilidade.FUSAO.nivel(p) == 0 && p.getHeldItemMainhand().getItem() != ModItems.POTARA.get()) { aviso(p, "dragonblockc.hab.falta"); return; }
        if (!(alvo instanceof ServerPlayerEntity)) { aviso(p, "dragonblockc.fusao.ninguem"); return; }
        ServerPlayerEntity b = (ServerPlayerEntity) alvo;
        if (!CoreDados.racaEscolhida(b) || ocupado(b)) { aviso(p, "dragonblockc.fusao.ocupado"); return; }
        if (CoreDados.emRecarga(p, TAG) || CoreDados.emRecarga(b, TAG)) { aviso(p, "dragonblockc.fusao.cansado"); return; }
        long agora = p.world.getGameTime();
        Pedido dele = PEDIDOS.get(b.getUniqueID());
        if (dele != null && dele.para.equals(p.getUniqueID()) && agora < dele.ate) {
            PEDIDOS.remove(b.getUniqueID());
            dancar(b, p); // quem pediu primeiro controla
            return;
        }
        Pedido meu = new Pedido();
        meu.para = b.getUniqueID();
        meu.ate = agora + 300;
        PEDIDOS.put(p.getUniqueID(), meu);
        aviso(p, "dragonblockc.fusao.pedido");
        b.sendMessage(new TranslationTextComponent("dragonblockc.fusao.convite", p.getDisplayName()));
    }

    private static boolean ocupado(ServerPlayerEntity p) {
        return ativa(p) || hospede(p) || DANCAS.values().stream().anyMatch(d -> d.a.equals(p.getUniqueID()) || d.b.equals(p.getUniqueID()))
                || Cenas.emCena(p) || !p.isAlive() || p.isSpectator() || CoreRegras.forma(p) != null && CoreRegras.forma(p).oozaru();
    }
    private static boolean hospede(PlayerEntity p) { return CoreDados.dados(p).contains(HOSPEDE); }
    private static void aviso(ServerPlayerEntity p, String chave) { p.sendStatusMessage(new TranslationTextComponent(chave), true); }

    private static void dancar(ServerPlayerEntity a, ServerPlayerEntity b) {
        Danca d = new Danca();
        d.a = a.getUniqueID(); d.b = b.getUniqueID();
        d.potara = a.getHeldItemMainhand().getItem() == ModItems.POTARA.get();
        if (d.potara && !a.isCreative()) a.getHeldItemMainhand().shrink(1);
        DANCAS.put(d.a, d);
        for (ServerPlayerEntity p : new ServerPlayerEntity[]{a, b}) {
            Movimento.voar(p, false);
            CoreDados.setForma(p, -1);
            CoreRegras.aplicarVida(p);
            PacoteEfeito.paraTodos(p, PacoteEfeito.DANCA, p == a ? 1 : -1, d.potara ? 40 : DANCA);
        }
        // Lado a lado, virados para o mesmo lado.
        Vec3d frente = b.getPositionVec().subtract(a.getPositionVec());
        float yaw = (float) Math.toDegrees(Math.atan2(frente.z, frente.x)); // perpendicular a linha entre os dois
        a.connection.setPlayerLocation(a.getPosX(), a.getPosY(), a.getPosZ(), yaw, 0);
        b.connection.setPlayerLocation(b.getPosX(), a.getPosY(), b.getPosZ(), yaw, 0);
        ModSons.tocar(a, ModSons.FUSAO_COMECO.get(), 1.2f);
    }

    @SubscribeEvent
    public static void tickServidor(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || DANCAS.isEmpty()) return;
        for (Iterator<Danca> i = DANCAS.values().iterator(); i.hasNext(); ) {
            Danca d = i.next();
            ServerPlayerEntity a = jogador(d.a), b = jogador(d.b);
            if (a == null || b == null || !a.isAlive() || !b.isAlive() || a.world != b.world || a.getDistance(b) > 8) { i.remove(); continue; }
            a.setMotion(0, a.getMotion().y, 0);
            if (++d.ticks >= (d.potara ? 40 : DANCA)) { i.remove(); fundir(a, b, d.potara); }
        }
    }

    private static ServerPlayerEntity jogador(UUID id) {
        return net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayerByUUID(id);
    }

    // ------------------------------------------------------------------ fusao

    private static void fundir(ServerPlayerEntity a, ServerPlayerEntity b, boolean potara) {
        double ta = CoreDados.totalPontos(a) + 30, tb = CoreDados.totalPontos(b) + 30;
        double igualdade = Math.min(ta, tb) / Math.max(ta, tb);
        int tipo = potara ? 2 : a.world.rand.nextDouble() < 0.45 + 0.55 * igualdade ? 1 : 3;
        CompoundNBT d = new CompoundNBT();
        for (int i = 0; i < CoreDados.ATRIBUTOS.length; i++) d.putLong("a" + i, CoreDados.attr(b, i));
        Visual vb = CoreDados.lerVisual(b);
        d.putInt("corCabelo", vb.corCabelo); d.putInt("corPele", vb.corPele); d.putInt("corAura", vb.corAura < 0 ? 0x80C8FF : vb.corAura);
        d.putInt("tipo", tipo);
        d.putString("parceiro", b.getUniqueID().toString());
        d.putLong("ate", a.world.getGameTime() + 20 * 60 * (tipo == 1 ? 8 : tipo == 2 ? 25 : 2) * (9 + Habilidade.FUSAO.nivel(a)) / 10);
        CoreDados.dados(a).put(TAG, d);
        CompoundNBT h = new CompoundNBT();
        h.putString("dono", a.getUniqueID().toString());
        h.putInt("modo", b.interactionManager.getGameType().getID());
        CoreDados.dados(b).put(HOSPEDE, h);
        b.setGameType(GameType.SPECTATOR);
        b.setSpectatingEntity(a);

        CoreRegras.aplicarVida(a);
        a.setHealth(a.getMaxHealth());
        CoreDados.setKi(a, CoreRegras.kiMax(a));
        ServerWorld m = a.getServerWorld();
        m.spawnParticle(ParticleTypes.END_ROD, a.getPosX(), a.getPosY() + 1, a.getPosZ(), 150, 1.2, 1.5, 1.2, 0.2);
        ModSons.tocar(a, tipo == 3 ? ModSons.FORMA_DESCER.get() : ModSons.FUSAO_FIM.get(), 1.5f);
        PacoteEfeito.tremor(a, a.getPosX(), a.getPosY(), a.getPosZ(), 40, 2.5f, 16);
        for (ServerPlayerEntity p : new ServerPlayerEntity[]{a, b}) {
            aviso(p, tipo == 3 ? "dragonblockc.fusao.falhou" : "dragonblockc.fusao.feita");
            Rede.sincronizar(p);
        }
        Rede.enviarVisual(a);
    }

    private static void separar(ServerPlayerEntity a) {
        if (!ativa(a)) return;
        UUID id = UUID.fromString(dados(a).getString("parceiro"));
        CoreDados.dados(a).remove(TAG);
        CoreDados.setForma(a, -1);
        CoreRegras.aplicarVida(a);
        CoreDados.iniciarRecarga(a, TAG, 20 * 60 * 10);
        aviso(a, "dragonblockc.fusao.fim");
        ServerPlayerEntity b = jogador(id);
        if (b != null) { soltar(b, a); CoreDados.iniciarRecarga(b, TAG, 20 * 60 * 10); aviso(b, "dragonblockc.fusao.fim"); }
        Rede.sincronizar(a);
        Rede.enviarVisual(a);
    }

    /** Devolve o corpo e o modo de jogo de quem assistia. */
    private static void soltar(ServerPlayerEntity b, ServerPlayerEntity perto) {
        if (!hospede(b)) return;
        int modo = CoreDados.dados(b).getCompound(HOSPEDE).getInt("modo");
        CoreDados.dados(b).remove(HOSPEDE);
        b.setSpectatingEntity(b);
        if (perto != null) b.teleport(perto.getServerWorld(), perto.getPosX(), perto.getPosY(), perto.getPosZ(), perto.rotationYaw, 0);
        b.setGameType(GameType.getByID(modo));
        Rede.enviarVisual(b);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 10 != 0) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        if (ativa(p)) {
            ServerPlayerEntity b = jogador(UUID.fromString(dados(p).getString("parceiro")));
            if (b == null || p.world.getGameTime() >= dados(p).getLong("ate")) separar(p);
        }
        if (hospede(p)) {
            ServerPlayerEntity a = jogador(UUID.fromString(CoreDados.dados(p).getCompound(HOSPEDE).getString("dono")));
            if (a == null || !ativa(a)) { soltar(p, a); return; }
            if (a.world != p.world) p.teleport(a.getServerWorld(), a.getPosX(), a.getPosY(), a.getPosZ(), a.rotationYaw, 0);
            if (p.getSpectatingEntity() != a) p.setSpectatingEntity(a); // Shift nao solta a camera
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void morreu(LivingDeathEvent e) { if (e.getEntityLiving() instanceof ServerPlayerEntity) separar((ServerPlayerEntity) e.getEntityLiving()); }

    @SubscribeEvent
    public static void saiu(PlayerEvent.PlayerLoggedOutEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.getPlayer();
        PEDIDOS.remove(p.getUniqueID());
        separar(p);
        if (hospede(p)) {
            ServerPlayerEntity a = jogador(UUID.fromString(CoreDados.dados(p).getCompound(HOSPEDE).getString("dono")));
            soltar(p, a);
            if (a != null) { CoreDados.dados(a).remove(TAG); CoreRegras.aplicarVida(a); aviso(a, "dragonblockc.fusao.fim"); Rede.enviarVisual(a); }
        }
    }

    // ------------------------------------------------------------------ namekuseijins

    private static void comMorador(ServerPlayerEntity p, LutadorEntity n) {
        int feitas = CoreDados.dados(p).getInt("fusoesNamek");
        if (n.inimigo() || !n.getSkin().startsWith("namek0")) { aviso(p, "dragonblockc.fusao.ninguem"); return; }
        if (feitas >= 3) { aviso(p, "dragonblockc.fusao.namek_max"); return; }
        CoreDados.dados(p).putInt("fusoesNamek", feitas + 1);
        for (int i = 0; i < CoreDados.ATRIBUTOS.length; i++) CoreDados.setAttr(p, i, CoreDados.attr(p, i) + Math.max(4, CoreDados.attr(p, i) / 12));
        ((ServerWorld) p.world).spawnParticle(ParticleTypes.END_ROD, n.getPosX(), n.getPosY() + 1, n.getPosZ(), 80, 0.4, 0.9, 0.4, 0.1);
        n.remove();
        CoreRegras.aplicarVida(p);
        ModSons.tocar(p, ModSons.FUSAO_FIM.get(), 1.2f);
        aviso(p, "dragonblockc.fusao.namek");
        Rede.sincronizar(p);
    }
}
