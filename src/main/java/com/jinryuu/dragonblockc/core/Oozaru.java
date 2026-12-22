package com.jinryuu.dragonblockc.core;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.cena.Cenas;
import com.jinryuu.dragonblockc.ki.Destruicao;
import com.jinryuu.dragonblockc.rede.PacoteEfeito;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Macaco gigante: saiyajins de cauda solta que olham para a lua cheia (ou para a lua falsa). */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Oozaru {
    /** Pontos de atributo para manter a razao, e para a versao dourada. */
    private static final long PONTOS_CONTROLE = 600;
    private static final String LUA_FALSA = "luaFalsa", OLHANDO = "olhandoLua";

    public static boolean controla(PlayerEntity p) {
        return CoreDados.totalPontos(p) >= PONTOS_CONTROLE || CoreDados.maestria(p, Forma.OOZARU) >= 15 || p.isCreative();
    }

    private static boolean temCauda(PlayerEntity p) {
        int r = CoreDados.raca(p);
        return (r == Raca.SAIYAJIN.ordinal() || r == Raca.MEIO_SAIYAJIN.ordinal()) && !CoreDados.dados(p).getBoolean("caudaEnrolada") && !CoreDados.dados(p).getBoolean("semCauda");
    }

    public static boolean luaCheia(World w) {
        long hora = w.getDayTime() % 24000;
        return w.getDayTime() / 24000 % 8 == 0 && hora > 13200 && hora < 22800;
    }

    private static boolean ceuAberto(PlayerEntity p) {
        return p.world.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(p.getPosX()), (int) Math.floor(p.getPosZ())) <= p.getPosY() + 2;
    }

    /** Olhar para a lua: ela nasce no leste (+x) e se poe no oeste. */
    private static boolean olhaALua(PlayerEntity p) {
        double ang = (p.world.getDayTime() % 24000 - 12000) / 12000.0 * Math.PI;
        Vec3d lua = new Vec3d(Math.cos(ang), Math.sin(ang), 0);
        return p.getLookVec().dotProduct(lua) > 0.85;
    }

    /** Tecnica Lua Falsa: vale por tres minutos para os saiyajins em volta. */
    public static void luaFalsa(ServerPlayerEntity autor) {
        for (PlayerEntity j : autor.world.getPlayers()) {
            if (j.getDistance(autor) < 32 && temCauda(j)) CoreDados.iniciarRecarga(j, LUA_FALSA, 20 * 180);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || !e.player.isAlive()) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        Forma f = CoreRegras.forma(p);
        if (f != null && f.oozaru()) { gigante(p, f); return; }
        if (p.ticksExisted % 20 != 0 || !temCauda(p) || f != null && f != Forma.SSJ || Cenas.emCena(p) || p.isSpectator() || CoreDados.morto(p) || Fusao.ativa(p)) return;
        boolean falsa = CoreDados.emRecarga(p, LUA_FALSA);
        boolean verdadeira = p.world.getDimension().isSurfaceWorld() && luaCheia(p.world) && ceuAberto(p) && olhaALua(p);
        int n = falsa || verdadeira ? CoreDados.dados(p).getInt(OLHANDO) + 1 : 0;
        CoreDados.dados(p).putInt(OLHANDO, n);
        if (n == 1) p.sendStatusMessage(new TranslationTextComponent("dragonblockc.oozaru.pulsa"), true);
        if (n < 4) return;
        CoreDados.dados(p).putInt(OLHANDO, 0);
        boolean dourado = CoreDados.totalPontos(p) >= Forma.OOZARU_DOURADO.limiar && CoreDados.jaUsou(p, Forma.SSJ);
        Forma nova = dourado ? Forma.OOZARU_DOURADO : Forma.OOZARU;
        if (CoreDados.jaUsou(p, nova)) CoreRegras.transformar(p, nova); else Cenas.iniciar(p, nova);
        ModSons.tocar(p, ModSons.FORMA_EXPLOSAO.get(), 2.0f);
    }

    private static void gigante(ServerPlayerEntity p, Forma f) {
        ServerWorld m = (ServerWorld) p.world;
        if (p.ticksExisted % 40 == 0 && !CoreDados.emRecarga(p, LUA_FALSA) && !(p.world.getDimension().isSurfaceWorld() && luaCheia(p.world))) {
            CoreDados.setForma(p, -1);
            CoreRegras.aplicarVida(p);
            p.sendStatusMessage(new TranslationTextComponent("dragonblockc.oozaru.fim"), true);
            ModSons.tocar(p, ModSons.FORMA_DESCER.get(), 1.0f);
            Rede.enviarVisual(p);
            return;
        }
        // Cada soco acerta tudo o que estiver na frente.
        if (p.isSwingInProgress && p.swingProgressInt == 1) golpe(p, m, 6, 1.0);
        if (p.ticksExisted % 50 == 0 && !controla(p)) golpe(p, m, 5, 0.6); // sem controle, esmaga o que estiver perto
        if (p.onGround && p.ticksExisted % 12 == 0 && p.getPositionVec().squareDistanceTo(p.prevPosX, p.prevPosY, p.prevPosZ) > 0.004) {
            PacoteEfeito.tremor(p, p.getPosX(), p.getPosY(), p.getPosZ(), 40, 1.6f, 6);
        }
    }

    private static void golpe(ServerPlayerEntity p, ServerWorld m, double raio, double fator) {
        Vec3d olhar = p.getLookVec();
        Vec3d c = p.getPositionVec().add(olhar.x * 4, 1.5, olhar.z * 4);
        // A forca do jogador e somada por CoreEventos.dano.
        float dano = (float) (6 * fator);
        for (LivingEntity a : m.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(raio + 4))) {
            if (a == p || !a.isAlive() || a.getPositionVec().distanceTo(c) > raio) continue;
            a.attackEntityFrom(DamageSource.causePlayerDamage(p), dano);
            a.setMotion(olhar.x * 1.5, 0.6, olhar.z * 1.5);
            a.velocityChanged = true;
        }
        Destruicao.cratera(m, c.add(0, olhar.y * 4, 0), 2.6, p);
        ModSons.tocar(p, ModSons.LUTA_FINALIZADOR.get(), 1.6f);
        PacoteEfeito.tremor(p, c.x, c.y, c.z, 32, 2f, 8);
    }
}
