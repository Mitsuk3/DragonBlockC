package com.jinryuu.dragonblockc.ki;

import com.jinryuu.dragonblockc.ModSons;
import com.jinryuu.dragonblockc.core.ClienteEstado;
import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import com.jinryuu.dragonblockc.core.Forma;
import com.jinryuu.dragonblockc.core.Racas;
import com.jinryuu.dragonblockc.core.Visual;
import com.jinryuu.dragonblockc.rede.PacoteEfeito;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import net.minecraftforge.fml.network.NetworkHooks;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Poder de ki, do preparo a explosao. Enquanto carrega, cresce preso a mao (ou boca, testa...) do dono; depois de solto,
 * segue a trajetoria do {@link Golpe}. Raios guardam a origem para o desenho ligar o disparo a ponta.
 */
public class KiEntity extends Entity implements IEntityAdditionalSpawnData {
    public static final String TIPO_DANO = "dragonblockc.ki";
    private static final DataParameter<Boolean> SOLTO = EntityDataManager.createKey(KiEntity.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Float> OX = EntityDataManager.createKey(KiEntity.class, DataSerializers.FLOAT);
    private static final DataParameter<Float> OY = EntityDataManager.createKey(KiEntity.class, DataSerializers.FLOAT);
    private static final DataParameter<Float> OZ = EntityDataManager.createKey(KiEntity.class, DataSerializers.FLOAT);
    /** Escudos em pe, por dono. */
    static final Map<UUID, KiEntity> ESCUDOS = new ConcurrentHashMap<>();

    private Golpe golpe = new Golpe();
    private final Set<UUID> atingidos = new HashSet<>();
    private LivingEntity dono;
    private int idDono = -1, solto;
    private double dano;
    /** Blocos que um raio forte ou um disco ainda atravessa. */
    private double folego;
    /** Tamanho do poder; chefes usam menos que 1. */
    private double fatorCratera = 1;
    /** Linha reta que serve de guia para as trajetorias que balancam. */
    private Vec3d guia = Vec3d.ZERO, rumo = new Vec3d(0, 0, 1);
    private LivingEntity alvo;
    private boolean voltando;
    /** So no cliente: por onde um raio que faz curva passou. */
    public final List<Vec3d> rastro = new ArrayList<>();

    public KiEntity(EntityType<? extends KiEntity> tipo, World mundo) {
        super(tipo, mundo);
        noClip = true;
        ignoreFrustumCheck = true;
        setNoGravity(true);
    }

    // ------------------------------------------------------------------ comeco

    /** Comeca a carregar na mao do dono. */
    public void carregar(LivingEntity dono, Golpe g, double dano) {
        golpe = g;
        this.dono = dono; idDono = dono.getEntityId();
        this.dano = dano;
        Vec3d p = saida(dono, g, escala(dono), false, 1, 0);
        setPosition(p.x, p.y, p.z);
    }

    /** Solta na direcao dada. */
    public void soltar(Vec3d pos, Vec3d direcao) {
        solto = ticksExisted;
        rumo = direcao.normalize();
        if (golpe.trajetoria == Golpe.Trajetoria.CURVA) rumo = girar(rumo, (getEntityId() & 1) == 0 ? 55 : -55);
        guia = pos;
        // Discos fatiam; raios so abrem tunel quando sao fortes.
        folego = golpe.tipo == Golpe.Tipo.DISCO ? 6 + Math.log10(1 + dano) * 10 : golpe.raioContinuo() && golpe.cratera > 0 ? Math.max(0, Math.log10(1 + dano) - 1.3) * 14 : 0;
        folego *= fatorCratera;
        dataManager.set(OX, (float) pos.x); dataManager.set(OY, (float) pos.y); dataManager.set(OZ, (float) pos.z);
        setLocationAndAngles(pos.x, pos.y, pos.z, dono.rotationYaw, dono.rotationPitch);
        setMotion(golpe.noCorpo() ? Vec3d.ZERO : rumo.scale(golpe.velocidade));
        dataManager.set(SOLTO, true);
        if (golpe.trajetoria == Golpe.Trajetoria.TELEGUIADA) alvo = procurar();
        if (golpe.tipo == Golpe.Tipo.ESCUDO) {
            KiEntity antes = ESCUDOS.put(dono.getUniqueID(), this);
            if (antes != null && antes != this) antes.remove();
        } else if (golpe.tipo == Golpe.Tipo.EXPLOSAO) impacto();
    }

    /** Disparo imediato de uma tecnica do jogo (NPCs). */
    public void preparar(LivingEntity dono, Tecnica t, int cor, double dano, Vec3d pos, Vec3d direcao) {
        carregar(dono, Golpe.de(t, cor), dano);
        soltar(pos, direcao);
    }

    public void reduzirCratera(double fator) { fatorCratera = fator; folego *= fator; }

    public Golpe golpe() { return golpe; }
    public boolean estaSolto() { return dataManager.get(SOLTO); }
    public Vec3d origem() { return new Vec3d(dataManager.get(OX), dataManager.get(OY), dataManager.get(OZ)); }
    public LivingEntity dono() {
        if (dono == null && idDono >= 0) { Entity e = world.getEntityByID(idDono); if (e instanceof LivingEntity) dono = (LivingEntity) e; }
        return dono;
    }
    /** 0 a 1 durante o preparo, em degraus (o crescimento e "quadrado", como no resto do jogo). */
    public float tamanho(float parcial) {
        if (estaSolto()) return golpe.tipo == Golpe.Tipo.EXPLOSAO && solto > 0 ? Math.min(1, (1 + (ticksExisted - solto) / 2) / 5f) : 1;
        float f = golpe.preparo <= 0 ? 1 : Math.min(1, (ticksExisted + parcial) / golpe.preparo);
        return 0.25f + 0.75f * (int) (f * 8) / 8f;
    }

    // ------------------------------------------------------------------ de onde sai

    public static double escala(LivingEntity e) {
        if (!(e instanceof PlayerEntity)) return 1;
        Forma f;
        if (e.world.isRemote) {
            Visual v = ClienteEstado.VISUAIS.get(e.getUniqueID());
            f = v == null ? null : Forma.porOrdinal(v.forma);
        } else f = CoreRegras.forma((PlayerEntity) e);
        return f == null ? 1 : Math.max(1, f.escala() * (f.oozaru() ? 0.85 : 1));
    }

    /** Ponto do corpo de onde o poder sai. 'soltando' leva a carga da cintura para a frente. */
    public static Vec3d saida(LivingEntity e, Golpe g, double s, boolean soltando, float parcial, int tiro) {
        Vec3d frente = e.getLook(parcial), olho = e.getEyePosition(parcial).add(0, e.getEyeHeight() * (s - 1), 0);
        double yaw = Math.toRadians(e.rotationYaw);
        Vec3d direita = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        double r = g.raio;
        Golpe.Lancamento l = s > 1.5 && g.lancamento != Golpe.Lancamento.ACIMA && !g.noCorpo() ? Golpe.Lancamento.BOCA : g.lancamento; // Oozaru atira pela boca
        if (g.noCorpo()) return e.getEyePosition(parcial).add(0, e.getEyeHeight() * (s * 0.55 - 1), 0);
        switch (l) {
            case CINTURA:
                if (!soltando) return olho.add(direita.scale(0.42 * s)).add(0, -0.8 * s, 0).subtract(frente.scale(0.15 * s));
                return olho.add(0, -0.35 * s, 0).add(frente.scale(0.9 * s));
            case DUAS_MAOS: case BRACOS_ABERTOS: return olho.add(0, -0.35 * s, 0).add(frente.scale((0.85 + (l == Golpe.Lancamento.BRACOS_ABERTOS ? 0 : r * 0.5)) * s));
            case UMA_MAO: return olho.add(0, -0.3 * s, 0).add(direita.scale(0.32 * s)).add(frente.scale(0.85 * s));
            case DEDO: return olho.add(0, -0.22 * s, 0).add(direita.scale(0.3 * s)).add(frente.scale(0.95 * s));
            case ACIMA: return olho.add(0, (0.75 + r) * s, 0);
            case TESTA: return olho.add(0, 0.12 * s, 0).add(frente.scale(0.55 * s));
            case BOCA: return olho.add(0, -0.15 * s, 0).add(frente.scale((0.4 + r * 0.6) * s));
            case OLHOS: return olho.add(frente.scale(0.4 * s));
            case PEITO: return olho.add(0, -0.55 * s, 0).add(frente.scale((0.35 + r * 0.6) * s));
            case CHUTE: return olho.add(0, -1.15 * s, 0).add(frente.scale(0.95 * s));
            default: // GIRO: os tiros saem em roda
                double a = yaw + tiro * Math.PI * 2 / Math.max(1, g.tiros);
                return olho.add(-Math.sin(a) * 0.9 * s, -0.5 * s, Math.cos(a) * 0.9 * s);
        }
    }

    // ------------------------------------------------------------------ rede

    @Override
    protected void registerData() {
        dataManager.register(SOLTO, false);
        dataManager.register(OX, 0f); dataManager.register(OY, 0f); dataManager.register(OZ, 0f);
    }

    @Override public void writeSpawnData(PacketBuffer b) { golpe.escreverVisual(b); b.writeInt(idDono); b.writeInt(ticksExisted); }
    @Override public void readSpawnData(PacketBuffer b) { golpe = Golpe.lerVisual(b); idDono = b.readInt(); ticksExisted = b.readInt(); }

    // ------------------------------------------------------------------ voo

    @Override
    public void tick() {
        super.tick();
        if (world.isRemote) { cliente(); return; }
        if (dono == null || !dono.isAlive() && (!estaSolto() || golpe.noCorpo())) { remove(); return; } // tambem descarta o que foi salvo com o mundo
        if (!estaSolto()) {
            if (ticksExisted > golpe.preparo + 60) { remove(); return; }
            Vec3d p = saida(dono, golpe, escala(dono), false, 1, 0);
            setPosition(p.x, p.y, p.z);
            return;
        }
        int t = ticksExisted - solto;
        if (golpe.noCorpo()) {
            Vec3d p = saida(dono, golpe, escala(dono), true, 1, 0);
            setPosition(p.x, p.y, p.z);
            if (t > (golpe.tipo == Golpe.Tipo.ESCUDO ? golpe.vida : 14)) remove();
            return;
        }
        if (t > golpe.vida) { if (golpe.trajetoria == Golpe.Trajetoria.MINA) impacto(); else remove(); return; }
        Vec3d v = proximo(t).subtract(getPositionVec());
        setMotion(v);
        if (golpe.trajetoria == Golpe.Trajetoria.MINA && v.lengthSquared() < 1e-6) { vigiar(); return; }
        int passos = Math.max(1, (int) Math.ceil(v.length() / 0.5));
        for (int i = 0; i < passos && isAlive(); i++) {
            setPosition(getPosX() + v.x / passos, getPosY() + v.y / passos, getPosZ() + v.z / passos);
            if (chocar()) return;
            for (LivingEntity a : world.getEntitiesWithinAABB(LivingEntity.class, caixa(golpe.raio))) {
                if (!valido(a) || !atingidos.add(a.getUniqueID())) continue;
                ferir(a, dano);
                if (!golpe.perfura) { impacto(); return; }
            }
            BlockPos p = new BlockPos(getPosX(), getPosY(), getPosZ());
            if (!world.isBlockLoaded(p)) { remove(); return; }
            if (world.getBlockState(p).getMaterial().blocksMovement() && !atravessar(p)) { impacto(); return; }
        }
    }

    private void cliente() {
        if (estaSolto() && solto == 0) solto = Math.max(1, ticksExisted);
        if (!estaSolto() || golpe.noCorpo()) return;
        Vec3d v = getMotion();
        setPosition(getPosX() + v.x, getPosY() + v.y, getPosZ() + v.z);
        if (golpe.raioContinuo() && golpe.trajetoria != Golpe.Trajetoria.RETA) {
            if (rastro.isEmpty()) rastro.add(origem());
            rastro.add(getPositionVec());
            if (rastro.size() > 160) rastro.remove(0);
        }
    }

    private static Vec3d girar(Vec3d v, double graus) {
        double a = Math.toRadians(graus), c = Math.cos(a), s = Math.sin(a);
        return new Vec3d(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
    }

    /** Vira 'rumo' para o ponto, no maximo 'q' por tick. */
    private void virar(Vec3d ponto, double q) {
        Vec3d d = ponto.subtract(getPositionVec());
        if (d.lengthSquared() < 0.01) return;
        Vec3d novo = rumo.scale(1 - q).add(d.normalize().scale(q));
        if (novo.lengthSquared() > 1e-4) rumo = novo.normalize();
    }

    /** Posicao no fim deste tick, conforme a trajetoria. */
    private Vec3d proximo(int t) {
        double vel = golpe.velocidade;
        Vec3d aqui = getPositionVec();
        switch (golpe.trajetoria) {
            case TELEGUIADA:
                if (alvo == null || !alvo.isAlive()) { if (t % 5 == 0) alvo = procurar(); }
                else virar(alvo.getBoundingBox().getCenter(), 0.16 + 0.1 / Math.max(0.5, vel));
                return aqui.add(rumo.scale(vel));
            case CONTROLADA: // vai para onde o dono olha
                Vec3d olho = dono.getEyePosition(1);
                virar(olho.add(dono.getLookVec().scale(olho.distanceTo(aqui) + 6)), 0.3);
                return aqui.add(rumo.scale(vel));
            case CURVA: // sai de lado e fecha na direcao da mira
                if (t < 22) rumo = girar(rumo, ((getEntityId() & 1) == 0 ? -110 : 110) / 22.0 * (t < 11 ? 0.5 : 0.6));
                return aqui.add(rumo.scale(vel));
            case BUMERANGUE:
                if (!voltando && t > golpe.vida * 0.4) { voltando = true; atingidos.clear(); }
                if (voltando) {
                    virar(dono.getBoundingBox().getCenter(), 0.35);
                    if (aqui.distanceTo(dono.getPositionVec()) < 1.6 + vel) { remove(); return aqui; }
                }
                return aqui.add(rumo.scale(vel));
            case ONDULADA: case PARAFUSO: {
                guia = guia.add(rumo.scale(vel));
                Vec3d lado = rumo.crossProduct(new Vec3d(0, 1, 0));
                lado = lado.lengthSquared() < 0.01 ? new Vec3d(1, 0, 0) : lado.normalize();
                double abre = Math.min(1, t / 8.0) * (0.8 + golpe.raio), f = t * 0.55;
                Vec3d des = lado.scale(Math.sin(f) * abre);
                if (golpe.trajetoria == Golpe.Trajetoria.PARAFUSO) des = des.add(lado.crossProduct(rumo).normalize().scale(Math.cos(f) * abre));
                return guia.add(des);
            }
            case MINA: return t < 10 ? aqui.add(rumo.scale(vel * (1 - t / 10.0))) : aqui;
            default: return aqui.add(rumo.scale(vel));
        }
    }

    private LivingEntity procurar() {
        LivingEntity a = dono instanceof PlayerEntity ? Racas.naMira((PlayerEntity) dono, 48) : null;
        if (a != null && valido(a)) return a;
        double perto = 24 * 24;
        for (LivingEntity x : world.getEntitiesWithinAABB(LivingEntity.class, caixa(24))) {
            double d = x.getDistanceSq(getPosX(), getPosY(), getPosZ());
            if (d < perto && valido(x) && x.getBoundingBox().getCenter().subtract(getPositionVec()).normalize().dotProduct(rumo) > 0.2) { perto = d; a = x; }
        }
        return a;
    }

    private void vigiar() {
        if (ticksExisted % 3 != 0) return;
        double r = 1.5 + Math.max(golpe.raio, golpe.explosao * 0.6);
        for (LivingEntity a : world.getEntitiesWithinAABB(LivingEntity.class, caixa(r))) if (valido(a)) { impacto(); return; }
    }

    private boolean valido(LivingEntity a) {
        return a != dono && a.isAlive() && !a.isSpectator() && !a.isPassenger(dono) && !dono.isPassenger(a);
    }

    /** Dois poderes de donos diferentes que se encontram: o mais fraco acaba, o mais forte segue enfraquecido. */
    private boolean chocar() {
        if (dano <= 0) return false;
        for (KiEntity k : world.getEntitiesWithinAABB(KiEntity.class, caixa(golpe.raio + 0.3))) {
            if (k == this || !k.isAlive() || k.dono == null || k.dono == dono || !k.estaSolto() || k.golpe.noCorpo() || k.dano <= 0) continue;
            PacoteEfeito.tremor(this, getPosX(), getPosY(), getPosZ(), 32, 1.5f, 8);
            if (k.dano > dano) { k.dano -= dano; impacto(); return true; }
            dano -= k.dano;
            k.impacto();
        }
        return false;
    }

    /** Abre caminho pelo terreno enquanto houver folego. */
    private boolean atravessar(BlockPos p) {
        if (folego <= 0 || !golpe.quebra) return false;
        ServerWorld mundo = (ServerWorld) world;
        boolean disco = golpe.tipo == Golpe.Tipo.DISCO;
        if (Destruicao.abrir(mundo, getPositionVec(), disco ? Math.min(4, golpe.raio * 1.8) : Math.min(4, golpe.raio * 2.2), disco, dono) == 0) return false;
        folego--;
        return !world.getBlockState(p).getMaterial().blocksMovement();
    }

    private AxisAlignedBB caixa(double r) {
        return new AxisAlignedBB(getPosX() - r, getPosY() - r, getPosZ() - r, getPosX() + r, getPosY() + r, getPosZ() + r);
    }

    // ------------------------------------------------------------------ dano

    private void ferir(LivingEntity a, double quanto) {
        if (quanto <= 0) return;
        DamageSource fonte = new IndirectEntityDamageSource(TIPO_DANO, this, dono).setProjectile();
        a.hurtResistantTime = 0; // varios tiros seguidos contam
        boolean vivo = a.isAlive();
        float antes = a.getHealth();
        if (a.attackEntityFrom(fonte, (float) quanto)) efeito(a, Math.max(0, antes - a.getHealth()));
        // Majin: quem cai para o Raio Doce vira biscoito.
        if (golpe.origem == Tecnica.RAIO_DOCE.ordinal() && vivo && !a.isAlive() && !(a instanceof PlayerEntity)) {
            a.entityDropItem(new net.minecraft.item.ItemStack(net.minecraft.item.Items.COOKIE, 2 + rand.nextInt(4)));
        }
    }

    private void efeito(LivingEntity a, float tirou) {
        int d = a instanceof PlayerEntity || !a.isNonBoss() ? 50 : 100;
        switch (golpe.efeito) {
            case QUEIMAR: a.setFire(d / 20 + 2); break;
            case CONGELAR: a.addPotionEffect(new EffectInstance(Effects.SLOWNESS, d, 3)); a.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, d, 2)); break;
            case PARALISAR: a.addPotionEffect(new EffectInstance(Effects.SLOWNESS, d / 3, 9)); a.addPotionEffect(new EffectInstance(Effects.WEAKNESS, d / 3, 4)); break;
            case ENVENENAR: a.addPotionEffect(new EffectInstance(Effects.WITHER, d, 1)); break;
            case CEGAR: a.addPotionEffect(new EffectInstance(Effects.BLINDNESS, d, 0)); break;
            case DRENAR:
                dono.heal(tirou * 0.25f);
                if (dono instanceof PlayerEntity) CoreDados.setKi((PlayerEntity) dono, Math.min(CoreRegras.kiMax((PlayerEntity) dono), CoreDados.ki((PlayerEntity) dono) + (long) (tirou * 0.5)));
                break;
            case EMPURRAR: a.setMotion(rumo.x * 2.2, 0.5 + rumo.y, rumo.z * 2.2); a.velocityChanged = true; break;
            case LEVITAR: a.addPotionEffect(new EffectInstance(Effects.LEVITATION, d / 2, 2)); break;
            default: break;
        }
    }

    /** O escudo do dono segura o golpe. Devolve o que passou. */
    static float absorver(LivingEntity quem, float quanto) {
        KiEntity k = ESCUDOS.get(quem.getUniqueID());
        if (k == null) return quanto;
        if (!k.isAlive() || k.world != quem.world) { ESCUDOS.remove(quem.getUniqueID(), k); return quanto; }
        float segura = (float) Math.min(quanto, k.dano);
        k.dano -= segura;
        ModSons.tocar(quem, ModSons.MOV_BLOQUEIO.get(), 1.0f);
        if (k.dano <= 0.01) k.remove();
        return quanto - segura;
    }

    /** Fim do poder: dano em area, tremor e cratera. */
    private void impacto() {
        ServerWorld mundo = (ServerWorld) world;
        double e = golpe.explosao;
        Destruicao.cratera(mundo, getPositionVec(), Destruicao.raio(golpe.cratera, dano) * fatorCratera, dono);
        if (e > 0) {
            PacoteEfeito.tremor(this, getPosX(), getPosY(), getPosZ(), 24 + e * 8, (float) (0.8 + e * 0.35), 8 + (int) (e * 2));
            for (LivingEntity a : mundo.getEntitiesWithinAABB(LivingEntity.class, caixa(e))) {
                double d = Math.sqrt(a.getDistanceSq(getPosX(), getPosY(), getPosZ()));
                if (!valido(a) || d > e || !atingidos.add(a.getUniqueID())) continue;
                ferir(a, dano * (golpe.tipo == Golpe.Tipo.EXPLOSAO ? 1 : 0.7) * (1 - d / (e * 1.25)));
            }
            mundo.spawnParticle(ParticleTypes.EXPLOSION, getPosX(), getPosY(), getPosZ(), (int) (e * 4), e / 3, e / 3, e / 3, 0.0);
            mundo.playSound(null, getPosX(), getPosY(), getPosZ(), ModSons.KI_EXPLOSAO.get(), SoundCategory.PLAYERS, 3.0f, 1.0f);
        } else {
            mundo.spawnParticle(ParticleTypes.CRIT, getPosX(), getPosY(), getPosZ(), 10, 0.2, 0.2, 0.2, 0.2);
        }
        if (golpe.tipo != Golpe.Tipo.EXPLOSAO) remove(); // a explosao em volta do corpo ainda aparece crescendo
    }

    @Override
    public void remove() {
        super.remove();
        if (dono != null) ESCUDOS.remove(dono.getUniqueID(), this);
    }

    @Override public boolean isInRangeToRenderDist(double distancia) { return distancia < 160 * 160; }
    @Override protected void readAdditional(CompoundNBT nbt) { }
    @Override protected void writeAdditional(CompoundNBT nbt) { }
    @Override public IPacket<?> createSpawnPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
