package com.jinryuu.dragonblockc.treino;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Ficha;
import com.jinryuu.dragonblockc.core.Racas;
import com.jinryuu.dragonblockc.ki.KiEntity;
import com.jinryuu.dragonblockc.rede.PacoteEfeito;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Treino com progresso visivel: os dois minijogos do original (Concentracao e Boxe Aereo), um nivel de treino que sobe com o tempo e com os pontos,
 * limite de TP por dia do jogo e o modo de teste, em que as tecnicas nao gastam ki nem ferem.
 * NBT treino: nivel, exp, dia, hoje, tempo (segundos hoje), rec0/rec1 (recordes), jogo, inicio, pend0/pend1 (TP a receber).
 */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class Treino {
    public static final int CONCENTRACAO = 0, BOXE = 1;

    private static CompoundNBT t(PlayerEntity p) {
        CompoundNBT d = CoreDados.dados(p);
        if (!d.contains("treino")) d.put("treino", new CompoundNBT());
        CompoundNBT n = d.getCompound("treino");
        int dia = (int) (p.world.getDayTime() / 24000);
        if (n.getInt("dia") != dia) { n.putInt("dia", dia); n.putLong("hoje", 0); n.putInt("tempo", 0); }
        return n;
    }

    public static int nivel(PlayerEntity p) { return t(p).getInt("nivel"); }
    public static int expPara(int nivel) { return 60 + nivel * 40; }
    /** TP que os minijogos ainda podem dar hoje. */
    private static long limite(PlayerEntity p) { return 300 + nivel(p) * 60L + CoreDados.totalPontos(p) * 2; }

    private static void exp(ServerPlayerEntity p, int v) {
        CompoundNBT n = t(p);
        int e = n.getInt("exp") + v;
        while (e >= expPara(n.getInt("nivel"))) {
            e -= expPara(n.getInt("nivel"));
            n.putInt("nivel", n.getInt("nivel") + 1);
            p.sendMessage(new TranslationTextComponent("dragonblockc.treino.subiu", n.getInt("nivel")));
            com.jinryuu.dragonblockc.ModSons.tocar(p, com.jinryuu.dragonblockc.ModSons.FORMA_PODER.get(), 0.6f);
        }
        n.putInt("exp", e);
    }

    /** +1% de TP por nivel de treino, ate +50%. */
    public static double bonus(PlayerEntity p) { return 1 + Math.min(50, nivel(p)) / 100.0; }

    // ------------------------------------------------------------------ minijogos

    public static void comecar(ServerPlayerEntity p, int jogo) {
        if (jogo < 0 || jogo > 1) return;
        t(p).putInt("jogo", jogo);
        t(p).putLong("inicio", p.world.getGameTime());
    }

    /** O cliente conta os pontos; aqui so passa o que o tempo de jogo permite. */
    public static void terminar(ServerPlayerEntity p, int jogo, int pontos) {
        CompoundNBT n = t(p);
        long inicio = n.getLong("inicio");
        if (inicio == 0 || n.getInt("jogo") != jogo || jogo < 0 || jogo > 1) return;
        n.putLong("inicio", 0);
        long segundos = Math.max(0, p.world.getGameTime() - inicio) / 20;
        pontos = (int) Math.max(0, Math.min(pontos, segundos * 4 + 4));
        if (pontos > n.getInt("rec" + jogo)) n.putInt("rec" + jogo, pontos);
        exp(p, pontos);
        long tp = (long) (pontos * (2 + CoreDados.totalPontos(p) / 120.0) * (1 + nivel(p) * 0.05));
        tp = Math.min(tp, Math.max(0, limite(p) - n.getLong("hoje")));
        n.putLong("hoje", n.getLong("hoje") + tp);
        n.putLong("pend" + jogo, n.getLong("pend" + jogo) + tp);
    }

    public static void receber(ServerPlayerEntity p, int jogo) {
        if (jogo < 0 || jogo > 1) return;
        long tp = t(p).getLong("pend" + jogo);
        if (tp <= 0) return;
        t(p).putLong("pend" + jogo, 0);
        tp = Racas.bonusTp(p, tp);
        CoreDados.setTp(p, CoreDados.tp(p) + tp);
        p.sendStatusMessage(new TranslationTextComponent("dragonblockc.saga.premio", tp), true);
    }

    public static CompoundNBT paraCliente(PlayerEntity p) {
        CompoundNBT n = new CompoundNBT(), o = t(p);
        for (String k : new String[]{"nivel", "exp", "rec0", "rec1"}) n.putInt(k, o.getInt(k));
        n.putInt("tempo", o.getInt("tempo") / 60);
        n.putInt("prox", expPara(o.getInt("nivel")));
        n.putLong("hoje", o.getLong("hoje")); n.putLong("limite", limite(p)); n.putLong("pend0", o.getLong("pend0")); n.putLong("pend1", o.getLong("pend1"));
        return n;
    }

    /** Treinar no mundo tambem conta: carregar o ki, usar pesos ou aguentar gravidade alta rende experiencia por tempo. */
    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 100 != 0 || !CoreDados.racaEscolhida(e.player)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        boolean peso = !com.jinryuu.dragonblockc.core.Espacos.ler(p, com.jinryuu.dragonblockc.core.Espacos.PESO).isEmpty();
        for (net.minecraft.item.ItemStack i : p.getArmorInventoryList()) if (i.getItem() instanceof com.jinryuu.dragonblockc.PesoItem) peso = true;
        int v = (CoreRegras.CARREGANDO.contains(p.getUniqueID()) ? 1 : 0) + (peso && p.isSprinting() ? 1 : 0) + (CoreDados.dados(p).getInt("gravidade") >= 2 ? 2 : 0);
        if (v == 0) return;
        t(p).putInt("tempo", t(p).getInt("tempo") + 5);
        exp(p, v);
    }

    // ------------------------------------------------------------------ modo de teste

    public static boolean testando(PlayerEntity p) { return Ficha.op(p, Ficha.TESTE); }

    /** Liga ou desliga; ao ligar, um boneco aparece na frente do jogador. */
    public static void teste(ServerPlayerEntity p, boolean liga) {
        for (BonecoEntity b : p.world.getEntitiesWithinAABB(BonecoEntity.class, p.getBoundingBox().grow(64), x -> x.de(p))) b.remove();
        Ficha.op(p, Ficha.TESTE, liga);
        p.sendStatusMessage(new TranslationTextComponent(liga ? "dragonblockc.teste.ligou" : "dragonblockc.teste.desligou"), true);
        if (liga) BonecoEntity.colocar(p);
    }

    /** Em teste nada fere; o numero mostra quanto teria tirado. No boneco, qualquer golpe so mostra o numero. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dano(LivingHurtEvent e) {
        if (e.getEntityLiving().world.isRemote) return;
        boolean teste = e.getSource().getTrueSource() instanceof PlayerEntity && testando((PlayerEntity) e.getSource().getTrueSource());
        if (!teste && !(e.getEntityLiving() instanceof BonecoEntity)) return;
        if (teste && e.getSource().getTrueSource() == e.getEntityLiving()) { e.setCanceled(true); return; }
        PacoteEfeito.paraTodos(e.getEntityLiving(), PacoteEfeito.DANO, e.getAmount(), KiEntity.TIPO_DANO.equals(e.getSource().getDamageType()) ? 1 : 0);
        e.setCanceled(true);
    }
}
