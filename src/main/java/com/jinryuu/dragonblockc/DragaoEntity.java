package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.mundo.ModNamek;
import com.jinryuu.dragonblockc.rede.PacoteAbrirDesejos;
import com.jinryuu.dragonblockc.rede.Rede;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.Collection;
import java.util.UUID;

/** Shenron (1 desejo) e Porunga (3 desejos). So quem invocou pode pedir. */
public class DragaoEntity extends CreatureEntity {
    private static final DataParameter<Boolean> PORUNGA = EntityDataManager.createKey(DragaoEntity.class, DataSerializers.BOOLEAN);
    /** Tempo maximo de espera pelos pedidos: 5 minutos. */
    private static final int ESPERA_MAXIMA = 20 * 60 * 5;
    private UUID dono;
    private int restantes = 1;
    private int espera;

    public DragaoEntity(EntityType<? extends DragaoEntity> tipo, World mundo) {
        super(tipo, mundo);
        noClip = true;
        ignoreFrustumCheck = true;
        setNoGravity(true);
        enablePersistence();
    }

    /** Consome as esferas e faz o dragao aparecer atras delas, de frente para o jogador. */
    public static void invocar(ServerWorld mundo, ServerPlayerEntity jogador, Collection<BlockPos> esferas, boolean porunga) {
        DragaoEntity d = ModEntidades.DRAGAO.get().create(mundo);
        if (d == null) return;
        double x = 0, y = 0, z = 0;
        for (BlockPos p : esferas) { x += p.getX() + 0.5; y += p.getY(); z += p.getZ() + 0.5; }
        x /= esferas.size(); y /= esferas.size(); z /= esferas.size();
        for (BlockPos p : esferas) mundo.removeBlock(p, false);

        double dx = x - jogador.getPosX(), dz = z - jogador.getPosZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (dist < 0.01) { Vec3d olhar = jogador.getLookVec(); dx = olhar.x; dz = olhar.z; dist = Math.max(0.01, Math.sqrt(dx * dx + dz * dz)); }
        x += dx / dist * 6; z += dz / dist * 6;
        float yaw = (float) Math.toDegrees(Math.atan2(jogador.getPosZ() - z, jogador.getPosX() - x)) - 90.0f;
        d.setLocationAndAngles(x, y, z, yaw, 0.0f);
        d.setRenderYawOffset(yaw);
        d.setRotationYawHead(yaw);
        d.dataManager.set(PORUNGA, porunga);
        d.dono = jogador.getUniqueID();
        d.restantes = porunga ? 3 : 1;
        mundo.addEntity(d);

        WorldInfo info = mundo.getWorldInfo();
        info.setClearWeatherTime(0);
        info.setRainTime(ESPERA_MAXIMA);
        info.setThunderTime(ESPERA_MAXIMA);
        info.setRaining(true);
        info.setThundering(true);
        mundo.addLightningBolt(new LightningBoltEntity(mundo, x, y, z, true)); // so efeito, sem fogo nem dano
        d.som(ModSons.DRAGAO_INVOCAR.get());
        com.jinryuu.dragonblockc.rede.PacoteEfeito.tremor(d, x, y, z, 96, 2.5f, 70);
        com.jinryuu.dragonblockc.rede.PacoteTexto.titulo(jogador, porunga ? "dragonblockc.npc.porunga" : "dragonblockc.npc.shenron", "dragonblockc.dragao.surge");
        jogador.sendMessage(new StringTextComponent(d.nome() + ": Diga o seu desejo. " + (porunga ? "Concederei três." : "Concederei apenas um.")
                + " (clique em mim com o botão direito)"));
    }

    public boolean ehPorunga() { return dataManager.get(PORUNGA); }
    private String nome() { return ehPorunga() ? "Porunga" : "Shenron"; }
    private void som(SoundEvent s) { world.playSound(null, getPosX(), getPosY(), getPosZ(), s, SoundCategory.NEUTRAL, 4.0f, 1.0f); }

    @Override
    protected void registerData() {
        super.registerData();
        dataManager.register(PORUNGA, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!world.isRemote && isAlive() && ++espera > ESPERA_MAXIMA) partir();
    }

    @Override
    public boolean processInteract(PlayerEntity jogador, Hand mao) {
        if (mao != Hand.MAIN_HAND) return false;
        if (jogador instanceof ServerPlayerEntity) {
            if (podePedir((ServerPlayerEntity) jogador)) abrirPedidos((ServerPlayerEntity) jogador);
            else jogador.sendStatusMessage(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.dragao.so_quem"), true);
        }
        return true;
    }

    private boolean podePedir(ServerPlayerEntity j) { return isAlive() && restantes > 0 && j.getUniqueID().equals(dono); }

    private void abrirPedidos(ServerPlayerEntity j) {
        Rede.CANAL.send(PacketDistributor.PLAYER.with(() -> j), new PacoteAbrirDesejos(getEntityId(), ehPorunga(), restantes, mortos(j)));
    }

    private static java.util.List<String> mortos(ServerPlayerEntity j) {
        java.util.List<String> l = new java.util.ArrayList<>();
        for (ServerPlayerEntity p : j.getServer().getPlayerList().getPlayers()) {
            if (CoreDados.morto(p) && l.size() < 200) { l.add(p.getUniqueID().toString()); l.add(p.getGameProfile().getName()); }
        }
        return l;
    }

    /** Chamado pelo pacote do cliente; tudo e conferido de novo aqui. */
    public void conceder(ServerPlayerEntity j, Desejo desejo, int cor, String quem) {
        if (desejo == null || !podePedir(j) || !desejo.disponivel(ehPorunga()) || getDistanceSq(j) > 64 * 64) return;
        if (desejo == Desejo.COR_AURA) {
            CoreDados.setCorAura(j, cor);
        } else if (desejo == Desejo.REVIVER) {
            CoreDados.setVidasExtras(j, CoreDados.vidasExtras(j) + 1);
        } else if (desejo == Desejo.REVIVER_OUTRO || desejo == Desejo.REVIVER_TODOS) {
            int n = 0;
            for (ServerPlayerEntity p : j.getServer().getPlayerList().getPlayers()) {
                if (!CoreDados.morto(p) || desejo == Desejo.REVIVER_OUTRO && !p.getUniqueID().toString().equals(quem)) continue;
                com.jinryuu.dragonblockc.mundo.Morte.reviver(p);
                n++;
            }
            if (n == 0) { // ninguem a reviver: o desejo nao se gasta
                j.sendStatusMessage(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.desejo.ninguem"), true);
                return;
            }
        } else if (desejo == Desejo.CRIANCA || desejo == Desejo.JOVEM || desejo == Desejo.ADULTO || desejo == Desejo.VELHO) {
            CoreDados.dados(j).putInt("idade", desejo == Desejo.CRIANCA ? 1 : desejo == Desejo.JOVEM ? 2 : desejo == Desejo.VELHO ? 3 : 0);
            com.jinryuu.dragonblockc.core.CoreRegras.aplicarVida(j);
            Rede.enviarVisual(j);
        } else if (desejo == Desejo.PLANETA) {
            com.jinryuu.dragonblockc.mundo.ModMundos.agendarPlaneta(j, Math.max(0, Math.min(com.jinryuu.dragonblockc.mundo.ModMundos.PLANETAS - 1, cor)));
        } else if (desejo == Desejo.CORES) {
            for (String c : new String[]{"corPele", "corCabelo", "corOlhos", "corAura"}) CoreDados.dados(j).remove(c);
            Rede.enviarVisual(j);
        } else if (desejo == Desejo.PODER) {
            CoreDados.setTp(j, CoreDados.tp(j) + Math.max(500, CoreDados.totalPontos(j) * CoreDados.totalPontos(j) / 48));
            Rede.sincronizar(j);
        } else {
            ItemStack premio = desejo.criarItem();
            ItemHandlerHelper.giveItemToPlayer(j, premio);
        }
        restantes--;
        som(ModSons.DRAGAO_CONCEDER.get());
        j.sendMessage(new StringTextComponent(nome() + ": Seu desejo foi concedido."
                + (restantes > 0 ? " Restam " + restantes + "." : " Adeus!")));
        if (restantes > 0) abrirPedidos(j);
        else partir();
    }

    /** Vai embora: limpa o ceu e espalha as esferas transformadas em pedra. */
    private void partir() {
        if (!isAlive() || !(world instanceof ServerWorld)) return;
        ServerWorld mundo = (ServerWorld) world;
        remove();
        som(ModSons.DRAGAO_PARTIR.get());
        WorldInfo info = mundo.getWorldInfo();
        info.setRaining(false);
        info.setThundering(false);
        // As esferas voltam sempre para o planeta delas, mesmo que o dragao tenha sido chamado em outro.
        ServerWorld planeta = ModNamek.mundo(mundo.getServer(), ehPorunga());
        BlockPos centro = planeta == mundo || ehPorunga() ? new BlockPos(getPosX(), getPosY(), getPosZ()) : planeta.getSpawnPoint();
        BolasDragaoDados.obter(planeta).marcarGeradas();
        EsferasMundo.espalhar(planeta, centro, EsferasMundo.RAIO_PADRAO,
                ehPorunga() ? "namek_dragon_ball_stone" : "dragon_ball_stone");
    }

    @Override
    public boolean attackEntityFrom(DamageSource fonte, float dano) {
        if (fonte == DamageSource.OUT_OF_WORLD) partir(); // /kill: as esferas nao se perdem
        return false;
    }

    @Override public boolean canDespawn(double distancia) { return false; }
    @Override public boolean canBePushed() { return false; }
    @Override public boolean isNonBoss() { return false; }
    @Override public void applyEntityCollision(Entity outro) { }
    @Override protected void collideWithNearbyEntities() { }

    @Override
    public void writeAdditional(CompoundNBT nbt) {
        super.writeAdditional(nbt);
        nbt.putBoolean("porunga", ehPorunga());
        nbt.putInt("restantes", restantes);
        nbt.putInt("espera", espera);
        if (dono != null) nbt.putString("dono", dono.toString());
    }

    @Override
    public void readAdditional(CompoundNBT nbt) {
        super.readAdditional(nbt);
        dataManager.set(PORUNGA, nbt.getBoolean("porunga"));
        restantes = nbt.getInt("restantes");
        espera = nbt.getInt("espera");
        if (nbt.contains("dono")) dono = UUID.fromString(nbt.getString("dono"));
    }

    @Override
    public IPacket<?> createSpawnPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
