package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.mundo.ModNamek;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

import javax.annotation.Nullable;

/** NPC lutador generico: a skin (id em npcs.json) define a aparencia. Neutro: revida quando atacado. */
public class LutadorEntity extends CreatureEntity {
    private static final DataParameter<String> SKIN = EntityDataManager.createKey(LutadorEntity.class, DataSerializers.STRING);
    private static final String[] NAMEKS = {"namek01", "namek02", "namek03", "namek04"};
    private static final String[] SOLDADOS = {"soldier1", "soldier2", "soldier3", "cui", "shisami", "tagoma"};
    protected boolean hostil;

    public LutadorEntity(EntityType<? extends LutadorEntity> tipo, World mundo) {
        super(tipo, mundo);
    }

    @Override
    protected void registerData() {
        super.registerData();
        dataManager.register(SKIN, "goku");
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new SwimGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 8.0f));
        goalSelector.addGoal(7, new LookRandomlyGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, PlayerEntity.class, 10, true, false, alvo -> hostil));
    }

    /** Em Namekusei nascem sozinhos aldeoes (pacificos) e soldados (atacam). As skins de soldado do Freeza de modelo padrao. */
    @Nullable
    @Override
    public ILivingEntityData onInitialSpawn(IWorld mundo, DifficultyInstance dificuldade, SpawnReason motivo, @Nullable ILivingEntityData dados, @Nullable CompoundNBT nbt) {
        if ((motivo == SpawnReason.NATURAL || motivo == SpawnReason.CHUNK_GENERATION) && ModNamek.ehNamek(mundo)) {
            hostil = rand.nextInt(5) < 2;
            String[] opcoes = hostil ? SOLDADOS : NAMEKS;
            String id = opcoes[rand.nextInt(opcoes.length)];
            setSkin(id);
            String nome = Npcs.nomes().get(id);
            if (nome != null) setCustomName(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.npc." + id));
        }
        if ((motivo == SpawnReason.NATURAL || motivo == SpawnReason.CHUNK_GENERATION) && com.jinryuu.dragonblockc.mundo.ModMundos.ehAlem(mundo)) {
            hostil = true;
            vestir(rand.nextBoolean() ? "hell01" : "hell02");
            getAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(120);
            setHealth(120);
        }
        if ((motivo == SpawnReason.NATURAL || motivo == SpawnReason.CHUNK_GENERATION) && com.jinryuu.dragonblockc.mundo.ModMundos.ehVegeta(mundo)) {
            int x = rand.nextInt(10);
            hostil = x < 6;
            vestir(x == 0 ? "saibaiman" : x < 5 ? "saiyan01" : "saiyan02");
            getAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(90);
            getAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(9);
            setHealth(90);
        }
        return super.onInitialSpawn(mundo, dificuldade, motivo, dados, nbt);
    }

    /** Moradores conversam; o Patriarca desperta o potencial de cada jogador uma vez. */
    @Override
    public boolean processInteract(PlayerEntity jogador, net.minecraft.util.Hand mao) {
        if (mao != net.minecraft.util.Hand.MAIN_HAND || hostil || getAttackTarget() != null) return super.processInteract(jogador, mao);
        if (jogador instanceof net.minecraft.entity.player.ServerPlayerEntity) {
            net.minecraft.entity.player.ServerPlayerEntity p = (net.minecraft.entity.player.ServerPlayerEntity) jogador;
            getLookController().setLookPositionWithEntity(p, 30, 30);
            com.jinryuu.dragonblockc.saga.Conversas.falar(this, p);
        }
        return true;
    }

    public boolean inimigo() { return hostil; }
    public LutadorEntity comoMorador() { hostil = false; enablePersistence(); return this; }
    public LutadorEntity comoInimigo() { hostil = true; return this; }

    /** Nao se afasta deste ponto. */
    public void fixar(net.minecraft.util.math.BlockPos p) { setHomePosAndDistance(p, 5); casa = p; }
    private net.minecraft.util.math.BlockPos casa;

    /** Skin e nome de uma vez. */
    public void vestir(String id) {
        setSkin(id);
        String nome = Npcs.nomes().get(id);
        if (nome != null) setCustomName(new net.minecraft.util.text.TranslationTextComponent("dragonblockc.npc." + id));
    }

    @Override
    protected void registerAttributes() {
        super.registerAttributes();
        getAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(40.0);
        getAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.28);
        getAttributes().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(6.0);
    }

    @Override
    public boolean attackEntityAsMob(Entity alvo) {
        return alvo.attackEntityFrom(DamageSource.causeMobDamage(this), (float) getAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getValue());
    }

    public String getSkin() { return dataManager.get(SKIN); }
    public void setSkin(String skin) { dataManager.set(SKIN, skin); }

    @Override
    public void writeAdditional(CompoundNBT nbt) {
        super.writeAdditional(nbt);
        nbt.putString("skin", getSkin());
        nbt.putBoolean("hostil", hostil);
        if (casa != null) nbt.putLong("casa", casa.toLong());
    }

    @Override
    public void readAdditional(CompoundNBT nbt) {
        super.readAdditional(nbt);
        hostil = nbt.getBoolean("hostil");
        if (nbt.contains("casa")) fixar(net.minecraft.util.math.BlockPos.fromLong(nbt.getLong("casa")));
        if (nbt.contains("skin")) setSkin(nbt.getString("skin"));
    }

    @Override
    public IPacket<?> createSpawnPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
