package com.jinryuu.dragonblockc.saga;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.ModEntidades;
import com.jinryuu.dragonblockc.ModItems;
import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Raca;
import com.jinryuu.dragonblockc.mundo.ModNamek;
import com.jinryuu.dragonblockc.rede.PacoteSaga;
import com.jinryuu.dragonblockc.rede.PacoteTexto;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.List;

/**
 * Progresso da saga, por jogador. O diario (tecla J) comeca o capitulo; o resto acontece no mundo.
 * NBT: principal, raca (indices dos capitulos), trilha (0/1), ativo, progresso, onda, tpInicial.
 */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class SagaServidor {
    public static final int PRINCIPAL = 0, DA_RACA = 1;

    private static List<Capitulo> lista(PlayerEntity p, int trilha) { return trilha == DA_RACA ? Capitulo.daRaca(CoreDados.raca(p)) : Capitulo.PRINCIPAL; }
    private static String chave(int trilha) { return trilha == DA_RACA ? "raca" : "principal"; }

    /** Capitulo em andamento, ou null. */
    private static Capitulo atual(PlayerEntity p) {
        CompoundNBT s = CoreDados.saga(p);
        if (!s.getBoolean("ativo")) return null;
        int t = s.getInt("trilha"), i = s.getInt(chave(t));
        List<Capitulo> l = lista(p, t);
        return i < l.size() ? l.get(i) : null;
    }

    /** Quem termina o Caminho da Raca recarrega a habilidade racial na metade do tempo. */
    public static boolean domDaRaca(PlayerEntity p) { return CoreDados.racaEscolhida(p) && CoreDados.saga(p).getInt("raca") >= lista(p, DA_RACA).size(); }

    public static void sincronizar(ServerPlayerEntity p) {
        CompoundNBT s = CoreDados.saga(p);
        Capitulo c = atual(p);
        int progresso = s.getInt("progresso");
        if (c != null && c.tipo == Capitulo.Tipo.TREINO) progresso = (int) Math.min(c.meta, s.getLong("tpGanho"));
        PacoteSaga pacote = new PacoteSaga(s.getInt("trilha"), s.getInt("principal"), s.getInt("raca"), progresso, c == null ? 0 : c.meta, c != null);
        Rede.CANAL.send(PacketDistributor.PLAYER.with(() -> p), pacote);
    }

    // ------------------------------------------------------------------ comeco e fim

    /** Pedido do diario. trilha -1 = recomecar a saga principal depois de terminada. */
    public static void comecar(ServerPlayerEntity p, int trilha) {
        if (!CoreDados.racaEscolhida(p) || trilha < -1 || trilha > 1) return;
        CompoundNBT s = CoreDados.saga(p);
        if (trilha == -1) {
            if (s.getInt("principal") < Capitulo.PRINCIPAL.size()) return;
            s.putInt("principal", 0);
            s.putInt("voltas", s.getInt("voltas") + 1);
            trilha = PRINCIPAL;
        }
        if (s.getInt(chave(trilha)) >= lista(p, trilha).size()) return;
        limparInimigos(p);
        s.putInt("trilha", trilha);
        s.putBoolean("ativo", true);
        s.putInt("progresso", 0);
        s.putInt("onda", 0);
        s.putLong("tpGanho", 0);
        s.putLong("tpVisto", CoreDados.tp(p));
        s.putLong("proxima", p.world.getGameTime() + 100); // 5 segundos para se preparar
        Capitulo c = atual(p);
        PacoteTexto.titulo(p, "dragonblockc.saga." + c.id + ".titulo", "dragonblockc.saga." + c.id + ".objetivo");
        ModSons.tocar(p, ModSons.FORMA_PODER.get(), 0.6f);
        if (c.tipo == Capitulo.Tipo.FORMA) transformou(p, CoreRegras.forma(p));
        sincronizar(p);
    }

    private static void concluir(ServerPlayerEntity p, Capitulo c) {
        CompoundNBT s = CoreDados.saga(p);
        int t = s.getInt("trilha");
        s.putBoolean("ativo", false);
        s.putInt(chave(t), s.getInt(chave(t)) + 1);
        long premio = com.jinryuu.dragonblockc.core.Racas.bonusTp(p, c.premio);
        CoreDados.setTp(p, CoreDados.tp(p) + premio);
        if (c.premio >= 300) ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(ModItems.SENZU.get(), c.premio >= 2000 ? 3 : 1));
        PacoteTexto.titulo(p, "dragonblockc.saga.completo", "dragonblockc.saga." + c.id + ".titulo");
        p.sendMessage(new TranslationTextComponent("dragonblockc.saga.premio", premio));
        if (s.getInt(chave(t)) >= lista(p, t).size()) p.sendMessage(new TranslationTextComponent(t == DA_RACA ? "dragonblockc.saga.fim_raca" : "dragonblockc.saga.fim"));
        ModSons.tocar(p, ModSons.DRAGAO_CONCEDER.get(), 0.7f);
        Rede.sincronizar(p);
        sincronizar(p);
    }

    // ------------------------------------------------------------------ acompanhamento

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 20 != 0) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.player;
        if (!p.isAlive() || p.isSpectator() || com.jinryuu.dragonblockc.cena.Cenas.emCena(p)) return;
        Capitulo c = atual(p);
        if (c == null) return;
        CompoundNBT s = CoreDados.saga(p);
        boolean lugar = noLugar(p, c.lugar);
        switch (c.tipo) {
            case VIAGEM:
                if (lugar) concluir(p, c);
                break;
            case BIOMA:
                if (lugar && p.world.getBiome(p.getPosition()).getCategory().name().equals(c.bioma)) concluir(p, c);
                break;
            case TREINO: {
                long tp = CoreDados.tp(p), visto = s.getLong("tpVisto"); // gastar TP nao desfaz o treino
                s.putLong("tpVisto", tp);
                if (tp != visto) {
                    if (tp > visto) s.putLong("tpGanho", s.getLong("tpGanho") + tp - visto);
                    if (s.getLong("tpGanho") >= c.meta) concluir(p, c); else sincronizar(p);
                }
                break;
            }
            case LUTA: case CONVERSA:
                if (lugar && p.world.getGameTime() >= s.getLong("proxima") && (!p.isCreative() || c.tipo == Capitulo.Tipo.CONVERSA)) chamar(p, c, s);
                break;
            default: break;
        }
    }

    private static boolean noLugar(PlayerEntity p, Capitulo.Lugar l) {
        boolean namek = ModNamek.ehNamek(p.world);
        return l == Capitulo.Lugar.QUALQUER || (l == Capitulo.Lugar.NAMEK ? namek : !namek && p.world.getDimension().isSurfaceWorld());
    }

    /** Traz os inimigos da onda que ainda nao estao no mundo (tambem depois de morrer, fugir ou sair do jogo). */
    private static void chamar(ServerPlayerEntity p, Capitulo c, CompoundNBT s) {
        s.putLong("proxima", p.world.getGameTime() + 100);
        ServerWorld m = p.getServerWorld();
        int onda = Math.min(s.getInt("onda"), c.ondas.size() - 1), antes = 0;
        for (int i = 0; i < onda; i++) antes += c.ondas.get(i).length;
        String[] nomes = c.ondas.get(onda);

        if (c.tipo == Capitulo.Tipo.CONVERSA) {
            if (!m.getEntitiesWithinAABB(LutadorEntity.class, p.getBoundingBox().grow(48), x -> x.getSkin().equals(nomes[0])).isEmpty()) return;
            LutadorEntity n = ModEntidades.LUTADOR.get().create(m);
            if (n == null) return;
            n.vestir(nomes[0]);
            n.comoMorador();
            colocar(m, p, n, 6);
            PacoteTexto.fala(p, "dragonblockc.saga.voce", "dragonblockc.saga.alguem");
            return;
        }

        int vivos = 0;
        for (Entity x : m.getEntitiesWithinAABB(ChefeEntity.class, p.getBoundingBox().grow(128))) {
            if (p.getUniqueID().equals(((ChefeEntity) x).dono()) && x.isAlive()) vivos++;
        }
        int faltam = nomes.length - (s.getInt("progresso") - antes) - vivos;
        if (faltam <= 0) return;
        double extra = 1 + 0.5 * s.getInt("voltas");
        // Pelo menos uns 12 golpes do jogador em cada chefe, e 14 pancadas para derrubar o jogador.
        double golpe = (1 + CoreRegras.bonusDano(p));
        boolean lacaios = nomes.length > 2;
        double vida = Math.max(c.vida * extra, golpe * (lacaios ? 4 : 14));
        double dano = Math.max(c.dano * extra, p.getMaxHealth() / (lacaios ? 30.0 : 14.0) / CoreRegras.fatorDefesa(p));
        for (int i = nomes.length - faltam; i < nomes.length; i++) {
            ChefeEntity ch = ChefeEntity.criar(m, p, nomes[i], vida, dano, lacaios);
            if (ch == null) continue;
            colocar(m, p, ch, 10 + m.rand.nextInt(6));
            ch.setAttackTarget(p);
        }
        if (!lacaios) PacoteTexto.fala(p, "dragonblockc.npc." + nomes[0], "dragonblockc.fala." + nomes[0] + ".inicio");
    }

    private static void colocar(ServerWorld m, ServerPlayerEntity p, LutadorEntity n, double distancia) {
        double x = p.getPosX(), z = p.getPosZ(), y = p.getPosY();
        for (int i = 0; i < 12; i++) {
            double a = m.rand.nextDouble() * Math.PI * 2;
            int bx = (int) Math.floor(p.getPosX() + Math.cos(a) * distancia), bz = (int) Math.floor(p.getPosZ() + Math.sin(a) * distancia);
            int by = m.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            boolean caverna = p.getPosY() < by - 12;
            if (caverna) break; // jogador debaixo da terra: aparece ao lado dele
            if (m.getBlockState(new BlockPos(bx, by - 1, bz)).getMaterial().isLiquid() && i < 11) continue;
            x = bx + 0.5; z = bz + 0.5; y = by;
            break;
        }
        n.setLocationAndAngles(x, y, z, (float) Math.toDegrees(Math.atan2(p.getPosZ() - z, p.getPosX() - x)) - 90, 0);
        m.addEntity(n);
        m.spawnParticle(ParticleTypes.EXPLOSION, x, y + 1, z, 3, 0.4, 0.4, 0.4, 0);
        ModSons.tocar(n, ModSons.MOV_TELEPORTE.get(), 1.2f);
    }

    /** Chamado por ChefeEntity ao morrer; conta mesmo que outro jogador de o ultimo golpe. */
    static void derrotou(ChefeEntity ch) {
        PlayerEntity j = ch.world.getPlayerByUuid(ch.dono());
        if (!(j instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) j;
        Capitulo c = atual(p);
        if (c == null || c.tipo != Capitulo.Tipo.LUTA) return;
        CompoundNBT s = CoreDados.saga(p);
        int feito = s.getInt("progresso") + 1, ate = 0, onda = 0;
        s.putInt("progresso", feito);
        while (onda < c.ondas.size() && (ate += c.ondas.get(onda).length) <= feito) onda++;
        if (!ch.lacaio()) PacoteTexto.fala(p, "dragonblockc.npc." + ch.getSkin(), "dragonblockc.fala." + ch.getSkin() + ".fim");
        if (feito >= c.meta) { concluir(p, c); return; }
        if (onda > s.getInt("onda")) {
            s.putInt("onda", onda);
            s.putLong("proxima", p.world.getGameTime() + 80);
        }
        sincronizar(p);
    }

    /** Capitulos de transformacao contam niveis, nao Super Saiyajin: servem para todas as racas. */
    public static void transformou(ServerPlayerEntity p, Forma f) {
        Capitulo c = atual(p);
        if (c != null && c.tipo == Capitulo.Tipo.FORMA && Forma.nivel(Raca.porIndice(CoreDados.raca(p)), f) >= c.meta) concluir(p, c);
    }

    /** true se a conversa fazia parte da saga. */
    static boolean conversou(ServerPlayerEntity p, String skin) {
        Capitulo c = atual(p);
        if (c == null || c.tipo != Capitulo.Tipo.CONVERSA || !c.ondas.get(0)[0].equals(skin)) return false;
        PacoteTexto.fala(p, "dragonblockc.npc." + skin, "dragonblockc.saga." + c.id + ".conversa");
        concluir(p, c);
        return true;
    }

    private static void limparInimigos(ServerPlayerEntity p) {
        for (ChefeEntity x : p.world.getEntitiesWithinAABB(ChefeEntity.class, p.getBoundingBox().grow(128))) {
            if (p.getUniqueID().equals(x.dono())) x.remove();
        }
    }

    // ------------------------------------------------------------------ eventos

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dano(LivingHurtEvent e) {
        if (e.getEntityLiving() instanceof ChefeEntity) e.setAmount(e.getAmount() / ((ChefeEntity) e.getEntityLiving()).divisor());
    }

    @SubscribeEvent
    public static void entrou(PlayerEvent.PlayerLoggedInEvent e) { if (e.getPlayer() instanceof ServerPlayerEntity) sincronizar((ServerPlayerEntity) e.getPlayer()); }

    @SubscribeEvent
    public static void renasceu(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayerEntity)) return;
        CoreDados.saga(e.getPlayer()).putLong("proxima", e.getPlayer().world.getGameTime() + 400); // 20 s de folga
        sincronizar((ServerPlayerEntity) e.getPlayer());
    }

    @SubscribeEvent
    public static void mudouDeMundo(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) e.getPlayer();
        net.minecraft.world.dimension.DimensionType vegeta = com.jinryuu.dragonblockc.mundo.ModMundos.tipoVegeta();
        if (e.getTo() == ModNamek.tipo()) PacoteTexto.titulo(p, "dragonblockc.lugar.namek", "dragonblockc.lugar.namek.texto");
        else if (e.getTo() == vegeta) PacoteTexto.titulo(p, "dragonblockc.lugar.vegeta", "dragonblockc.lugar.vegeta.texto");
        else if (e.getFrom() == ModNamek.tipo() || e.getFrom() == vegeta) PacoteTexto.titulo(p, "dragonblockc.lugar.terra", "dragonblockc.lugar.terra.texto");
    }
}
