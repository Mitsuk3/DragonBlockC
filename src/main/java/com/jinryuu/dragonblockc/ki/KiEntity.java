package com.jinryuu.dragonblockc.ki;

import com.jinryuu.dragonblockc.ModSons;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkHooks;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Projetil de ki. Raios guardam a origem para o desenho ligar o disparo a ponta. */
public class KiEntity extends Entity {
    public static final String TIPO_DANO = "dragonblockc.ki";
    private static final DataParameter<Integer> TECNICA = EntityDataManager.createKey(KiEntity.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> COR = EntityDataManager.createKey(KiEntity.class, DataSerializers.VARINT);
    private static final DataParameter<Float> OX = EntityDataManager.createKey(KiEntity.class, DataSerializers.FLOAT);
    private static final DataParameter<Float> OY = EntityDataManager.createKey(KiEntity.class, DataSerializers.FLOAT);
    private static final DataParameter<Float> OZ = EntityDataManager.createKey(KiEntity.class, DataSerializers.FLOAT);
    private final Set<UUID> atingidos = new HashSet<>();
    private LivingEntity dono;
    private double dano;
    /** Blocos que um raio forte ou um disco ainda atravessa. */
    private double folego;
    /** Tamanho do poder; chefes usam menos que 1. */
    private double fatorCratera = 1;

    public KiEntity(EntityType<? extends KiEntity> tipo, World mundo) {
        super(tipo, mundo);
        noClip = true;
        ignoreFrustumCheck = true;
        setNoGravity(true);
    }

    public void preparar(LivingEntity dono, Tecnica t, int cor, double dano, Vec3d pos, Vec3d direcao) {
        this.dono = dono; this.dano = dano;
        // Discos fatiam; raios so abrem tunel quando sao fortes, como no Dragon Mine Z.
        folego = t.forma == Tecnica.Forma.DISCO ? 6 + Math.log10(1 + dano) * 10 : t.forma == Tecnica.Forma.RAIO && t.cratera() > 0 ? Math.max(0, Math.log10(1 + dano) - 1.3) * 14 : 0;
        dataManager.set(TECNICA, t.ordinal());
        dataManager.set(COR, cor);
        dataManager.set(OX, (float) pos.x); dataManager.set(OY, (float) pos.y); dataManager.set(OZ, (float) pos.z);
        setLocationAndAngles(pos.x, pos.y, pos.z, dono.rotationYaw, dono.rotationPitch);
        setMotion(direcao.normalize().scale(t.velocidade));
    }

    public Tecnica tecnica() { return Tecnica.porOrdinal(dataManager.get(TECNICA)); }
    public int cor() { return dataManager.get(COR); }
    public Vec3d origem() { return new Vec3d(dataManager.get(OX), dataManager.get(OY), dataManager.get(OZ)); }

    @Override
    protected void registerData() {
        dataManager.register(TECNICA, 0);
        dataManager.register(COR, 0xFFFFFF);
        dataManager.register(OX, 0f); dataManager.register(OY, 0f); dataManager.register(OZ, 0f);
    }

    @Override
    public void tick() {
        super.tick();
        Tecnica t = tecnica();
        Vec3d v = getMotion();
        if (world.isRemote) { setPosition(getPosX() + v.x, getPosY() + v.y, getPosZ() + v.z); return; }
        if (dono == null || ticksExisted > t.vida) { remove(); return; } // tambem descarta o que foi salvo com o mundo
        int passos = Math.max(1, (int) Math.ceil(v.length() / 0.5));
        for (int i = 0; i < passos && isAlive(); i++) {
            setPosition(getPosX() + v.x / passos, getPosY() + v.y / passos, getPosZ() + v.z / passos);
            for (LivingEntity alvo : world.getEntitiesWithinAABB(LivingEntity.class, caixa(t.raio))) {
                if (alvo == dono || !alvo.isAlive() || alvo.isPassenger(dono) || dono.isPassenger(alvo) || !atingidos.add(alvo.getUniqueID())) continue;
                ferir(alvo, dano);
                if (!t.perfura) { impacto(t); return; }
            }
            BlockPos p = new BlockPos(getPosX(), getPosY(), getPosZ());
            if (!world.isBlockLoaded(p)) { remove(); return; }
            if (world.getBlockState(p).getMaterial().blocksMovement() && !atravessar(t, p)) { impacto(t); return; }
        }
    }

    /** Abre caminho pelo terreno enquanto houver folego. */
    private boolean atravessar(Tecnica t, BlockPos p) {
        if (folego <= 0) return false;
        ServerWorld mundo = (ServerWorld) world;
        boolean disco = t.forma == Tecnica.Forma.DISCO;
        if (Destruicao.abrir(mundo, getPositionVec(), disco ? 1.6 : Math.min(4, t.raio * 2.2), disco, dono) == 0) return false;
        folego--;
        return !world.getBlockState(p).getMaterial().blocksMovement();
    }

    public void reduzirCratera(double fator) { fatorCratera = fator; folego *= fator; }

    private AxisAlignedBB caixa(double r) {
        return new AxisAlignedBB(getPosX() - r, getPosY() - r, getPosZ() - r, getPosX() + r, getPosY() + r, getPosZ() + r);
    }

    private void ferir(LivingEntity alvo, double quanto) {
        if (quanto <= 0) return;
        DamageSource fonte = new IndirectEntityDamageSource(TIPO_DANO, this, dono).setProjectile();
        alvo.hurtResistantTime = 0; // varios tiros seguidos contam
        boolean vivo = alvo.isAlive();
        alvo.attackEntityFrom(fonte, (float) quanto);
        // Majin: quem cai para o Raio Doce vira biscoito.
        if (tecnica() == Tecnica.RAIO_DOCE && vivo && !alvo.isAlive() && !(alvo instanceof net.minecraft.entity.player.PlayerEntity)) {
            alvo.entityDropItem(new net.minecraft.item.ItemStack(net.minecraft.item.Items.COOKIE, 2 + rand.nextInt(4)));
        }
    }

    /** Fim do projetil: dano em area, tremor e cratera. */
    private void impacto(Tecnica t) {
        ServerWorld mundo = (ServerWorld) world;
        double cratera = Destruicao.raio(t.cratera(), dano) * fatorCratera;
        Destruicao.cratera(mundo, getPositionVec(), cratera, dono);
        if (t.explosao > 0) com.jinryuu.dragonblockc.rede.PacoteEfeito.tremor(this, getPosX(), getPosY(), getPosZ(), 24 + t.explosao * 8, (float) (0.8 + t.explosao * 0.35), 8 + (int) (t.explosao * 2));
        if (t.explosao > 0) {
            for (LivingEntity alvo : mundo.getEntitiesWithinAABB(LivingEntity.class, caixa(t.explosao))) {
                double d = Math.sqrt(alvo.getDistanceSq(getPosX(), getPosY(), getPosZ()));
                if (alvo == dono || d > t.explosao || !atingidos.add(alvo.getUniqueID())) continue;
                ferir(alvo, dano * 0.7 * (1 - d / (t.explosao * 1.25)));
            }
            mundo.spawnParticle(ParticleTypes.EXPLOSION, getPosX(), getPosY(), getPosZ(), (int) (t.explosao * 4),
                    t.explosao / 3, t.explosao / 3, t.explosao / 3, 0.0);
            mundo.playSound(null, getPosX(), getPosY(), getPosZ(), ModSons.KI_EXPLOSAO.get(), SoundCategory.PLAYERS, 3.0f, 1.0f);
        } else {
            mundo.spawnParticle(ParticleTypes.CRIT, getPosX(), getPosY(), getPosZ(), 10, 0.2, 0.2, 0.2, 0.2);
        }
        remove();
    }

    @Override public boolean isInRangeToRenderDist(double distancia) { return distancia < 160 * 160; }
    @Override protected void readAdditional(CompoundNBT nbt) { }
    @Override protected void writeAdditional(CompoundNBT nbt) { }
    @Override public IPacket<?> createSpawnPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
