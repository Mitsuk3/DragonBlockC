package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.ModBlocks;
import io.netty.buffer.Unpooled;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.provider.SingleBiomeProvider;
import net.minecraft.world.biome.provider.SingleBiomeProviderSettings;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.dimension.OverworldDimension;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.FlatChunkGenerator;
import net.minecraft.world.gen.FlatGenerationSettings;
import net.minecraft.world.gen.FlatLayerInfo;
import net.minecraft.world.gen.GenerationSettings;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilderConfig;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.ModDimension;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.world.RegisterDimensionsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.server.ServerLifecycleHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Outro Mundo (nuvens, palacio do Enma, Caminho da Serpente e, embaixo, o inferno), Sala do Tempo (vazio branco), planeta Vegeta e Reino Nulo. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class ModMundos {
    private static final ResourceLocation ALEM = new ResourceLocation(DragonBlockC.MODID, "alem"), TEMPO = new ResourceLocation(DragonBlockC.MODID, "tempo"),
            VEGETA = new ResourceLocation(DragonBlockC.MODID, "vegeta"), NULO = new ResourceLocation(DragonBlockC.MODID, "nulo");
    /** Pontos de chegada dentro das construcoes originais. */
    public static final Vec3d CHEGADA_ALEM = new Vec3d(76, 91, 60.5), CHEGADA_KAIOH = new Vec3d(110.5, 116, -3710.5), CHEGADA_TEMPO = new Vec3d(55.5, 35, 40.5),
            CHEGADA_KAMI = new Vec3d(70.5, 217, 47.5), CHEGADA_INFERNO = new Vec3d(76, 31, 60), CHEGADA_NULO = new Vec3d(73.5, 129, 104.5);

    private static final DeferredRegister<ModDimension> DIMENSOES = new DeferredRegister<>(ForgeRegistries.MOD_DIMENSIONS, DragonBlockC.MODID);
    private static final DeferredRegister<Biome> BIOMAS = new DeferredRegister<>(ForgeRegistries.BIOMES, DragonBlockC.MODID);
    private static final RegistryObject<ModDimension> DIM_ALEM = DIMENSOES.register("alem", () -> ModDimension.withFactory(Alem::new));
    private static final RegistryObject<ModDimension> DIM_TEMPO = DIMENSOES.register("tempo", () -> ModDimension.withFactory(Tempo::new));
    private static final RegistryObject<ModDimension> DIM_VEGETA = DIMENSOES.register("vegeta", () -> ModDimension.withFactory(Vegeta::new));
    private static final RegistryObject<ModDimension> DIM_NULO = DIMENSOES.register("nulo", () -> ModDimension.withFactory(Nulo::new));
    public static final RegistryObject<Biome> BIOMA_VEGETA = BIOMAS.register("vegeta", VegetaBiome::new);
    public static final RegistryObject<Biome> BIOMA_NULO = BIOMAS.register("nulo", () -> new BiomaVazio(0x250939));
    public static final RegistryObject<Biome> BIOMA_ALEM = BIOMAS.register("alem", () -> new BiomaVazio(0xF0B8D8));
    public static final RegistryObject<Biome> BIOMA_TEMPO = BIOMAS.register("tempo", () -> new BiomaVazio(0xFFFFFF));

    private static class Viagem { DimensionType para; Vec3d p; float yaw; }
    private static final Map<UUID, Viagem> VIAGENS = new LinkedHashMap<>();

    public static void registrar(IEventBus bus) { DIMENSOES.register(bus); BIOMAS.register(bus); }

    @SubscribeEvent
    public static void dimensoes(RegisterDimensionsEvent e) {
        DimensionManager.registerOrGetDimension(ALEM, DIM_ALEM.get(), new PacketBuffer(Unpooled.buffer()), true);
        DimensionManager.registerOrGetDimension(TEMPO, DIM_TEMPO.get(), new PacketBuffer(Unpooled.buffer()), true);
        DimensionManager.registerOrGetDimension(VEGETA, DIM_VEGETA.get(), new PacketBuffer(Unpooled.buffer()), true);
        DimensionManager.registerOrGetDimension(NULO, DIM_NULO.get(), new PacketBuffer(Unpooled.buffer()), true);
    }

    public static DimensionType tipoAlem() { return DimensionType.byName(ALEM); }
    public static DimensionType tipoTempo() { return DimensionType.byName(TEMPO); }
    public static DimensionType tipoVegeta() { return DimensionType.byName(VEGETA); }
    public static DimensionType tipoNulo() { return DimensionType.byName(NULO); }
    public static boolean ehVegeta(IWorld m) { return m.getDimension().getType() == tipoVegeta(); }
    public static boolean ehNulo(IWorld m) { return m.getDimension().getType() == tipoNulo(); }
    public static boolean ehAlem(IWorld m) { return m.getDimension().getType() == tipoAlem(); }
    public static boolean ehTempo(IWorld m) { return m.getDimension().getType() == tipoTempo(); }

    // ------------------------------------------------------------------ viagens

    /** A troca de mundo so acontece no fim do tick do servidor. */
    public static void agendar(PlayerEntity j, DimensionType para, Vec3d p, float yaw) {
        Viagem v = new Viagem();
        v.para = para; v.p = p; v.yaw = yaw;
        VIAGENS.put(j.getUniqueID(), v);
    }

    /** Destinos da nave: 0 Terra, 1 Namekusei, 2 Vegeta. Pousa em chao seco perto das mesmas coordenadas. */
    public static final int PLANETAS = 3;
    public static void agendarPlaneta(ServerPlayerEntity j, int destino) {
        DimensionType t = destino == 1 ? ModNamek.tipo() : destino == 2 ? tipoVegeta() : DimensionType.OVERWORLD;
        if (t == null || j.world.getDimension().getType() == t) return;
        agendar(j, t, null, j.rotationYaw);
    }

    /** Cama ou ponto de origem da Terra. */
    public static void agendarCasa(ServerPlayerEntity j) {
        ServerWorld terra = j.getServer().getWorld(DimensionType.OVERWORLD);
        BlockPos cama = j.getBedLocation(DimensionType.OVERWORLD), o = cama != null ? cama : terra.getSpawnPoint();
        BlockPos p = ModNamek.pouso(terra, new BlockPos(o.getX(), 0, o.getZ()));
        agendar(j, DimensionType.OVERWORLD, new Vec3d(p.getX() + 0.5, p.getY() + 0.2, p.getZ() + 0.5), j.rotationYaw);
    }

    @SubscribeEvent
    public static void fimDoTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || VIAGENS.isEmpty()) return;
        Map<UUID, Viagem> agora = new LinkedHashMap<>(VIAGENS);
        VIAGENS.clear();
        agora.forEach((id, v) -> {
            ServerPlayerEntity j = ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayerByUUID(id);
            if (j == null || !j.isAlive() || v.para == null) return;
            ServerWorld m = j.getServer().getWorld(v.para);
            j.stopRiding();
            if (v.p == null) { // viagem entre planetas: o pouso so pode ser procurado aqui, com o mundo de destino carregado
                BlockPos b = ModNamek.pouso(m, new BlockPos(j.getPosX(), 0, j.getPosZ()));
                v.p = new Vec3d(b.getX() + 0.5, b.getY() + 0.1, b.getZ() + 0.5);
            }
            Lugares.preparar(m, new BlockPos(v.p));
            j.teleport(m, v.p.x, v.p.y + 0.1, v.p.z, v.yaw, 0);
            j.setMotion(0, 0, 0);
            j.fallDistance = 0;
        });
    }

    // ------------------------------------------------------------------ dimensoes

    private abstract static class Plano extends OverworldDimension {
        Plano(World m, DimensionType t) { super(m, t); }

        abstract Biome bioma();
        abstract void camadas(FlatGenerationSettings s);

        @Override
        public ChunkGenerator<? extends GenerationSettings> createChunkGenerator() {
            FlatGenerationSettings s = new FlatGenerationSettings();
            s.setBiome(bioma());
            camadas(s);
            s.updateLayers();
            return new FlatChunkGenerator(world, new SingleBiomeProvider(new SingleBiomeProviderSettings(world.getWorldInfo()).setBiome(bioma())), s);
        }

        @Override public float calculateCelestialAngle(long tempo, float parcial) { return 0.0f; }
        @Override public boolean isSurfaceWorld() { return false; }
        @Override public boolean canRespawnHere() { return false; }
        @Override public SleepResult canSleepAt(PlayerEntity j, BlockPos p) { return SleepResult.DENY; }
        @OnlyIn(Dist.CLIENT) @Override public float[] calcSunriseSunsetColors(float angulo, float parcial) { return null; }
    }

    public static class Alem extends Plano {
        public Alem(World m, DimensionType t) { super(m, t); }
        @Override Biome bioma() { return BIOMA_ALEM.get(); }

        @Override
        void camadas(FlatGenerationSettings s) {
            s.getFlatLayers().add(new FlatLayerInfo(1, Blocks.BEDROCK));
            s.getFlatLayers().add(new FlatLayerInfo(25, Blocks.NETHERRACK));
            s.getFlatLayers().add(new FlatLayerInfo(5, Blocks.RED_TERRACOTTA));  // chao do inferno: y 30
            s.getFlatLayers().add(new FlatLayerInfo(38, Blocks.AIR));
            s.getFlatLayers().add(new FlatLayerInfo(2, ModBlocks.NUVEM_ALEM.get())); // mar de nuvens: da para cair por ele
        }

        @OnlyIn(Dist.CLIENT) @Override public Vec3d getFogColor(float angulo, float parcial) { return new Vec3d(0.98, 0.80, 0.55); }
    }

    public static class Tempo extends Plano {
        public Tempo(World m, DimensionType t) { super(m, t); }
        @Override Biome bioma() { return BIOMA_TEMPO.get(); }

        @Override
        void camadas(FlatGenerationSettings s) {
            s.getFlatLayers().add(new FlatLayerInfo(1, Blocks.BEDROCK));
            s.getFlatLayers().add(new FlatLayerInfo(31, Blocks.WHITE_CONCRETE)); // a escadaria original comeca em y 32
        }

        @OnlyIn(Dist.CLIENT) @Override public Vec3d getFogColor(float angulo, float parcial) { return new Vec3d(1, 1, 1); }
        @OnlyIn(Dist.CLIENT) @Override public boolean doesXZShowFog(int x, int z) { return true; }
    }

    /** Vazio sem chao: so existem as arenas. */
    public static class Nulo extends Plano {
        public Nulo(World m, DimensionType t) { super(m, t); }
        @Override Biome bioma() { return BIOMA_NULO.get(); }
        @Override void camadas(FlatGenerationSettings s) { s.getFlatLayers().add(new FlatLayerInfo(1, Blocks.AIR)); }
        @OnlyIn(Dist.CLIENT) @Override public Vec3d getFogColor(float angulo, float parcial) { return new Vec3d(0x25 / 255.0, 0x09 / 255.0, 0x39 / 255.0); } // cor do original
    }

    /** Planeta dos saiyajins: mesmo relevo de Namekusei, terra nua e mar vermelho. Aqui ha noite, e a lua cheia vale para o Oozaru. */
    public static class Vegeta extends OverworldDimension {
        public Vegeta(World m, DimensionType t) { super(m, t); }

        @Override
        public ChunkGenerator<? extends GenerationSettings> createChunkGenerator() {
            SingleBiomeProvider b = new SingleBiomeProvider(new SingleBiomeProviderSettings(world.getWorldInfo()).setBiome(BIOMA_VEGETA.get()));
            return new net.minecraft.world.gen.OverworldChunkGenerator(world, b, new net.minecraft.world.gen.OverworldGenSettings());
        }

        @Override public boolean canRespawnHere() { return false; }
        @Override public SleepResult canSleepAt(PlayerEntity j, BlockPos p) { return SleepResult.DENY; }

        @OnlyIn(Dist.CLIENT)
        @Override
        public Vec3d getFogColor(float angulo, float parcial) {
            double luz = Math.max(0.08, Math.min(1, Math.cos(angulo * Math.PI * 2) * 2 + 0.5));
            return new Vec3d(0.95 * luz, 0.42 * luz, 0.36 * luz);
        }
    }

    private static class BiomaVazio extends Biome {
        private final int ceu;

        BiomaVazio(int ceu) {
            super(new Biome.Builder()
                    .surfaceBuilder(SurfaceBuilder.DEFAULT, new SurfaceBuilderConfig(Blocks.STONE.getDefaultState(), Blocks.STONE.getDefaultState(), Blocks.STONE.getDefaultState()))
                    .precipitation(Biome.RainType.NONE).category(Biome.Category.NONE)
                    .depth(0.1f).scale(0.0f).temperature(0.5f).downfall(0.0f).waterColor(0x3F76E4).waterFogColor(0x050533).parent(null));
            this.ceu = ceu;
        }

        void criatura(net.minecraft.entity.EntityClassification tipo, SpawnListEntry entrada) { addSpawn(tipo, entrada); }
        @OnlyIn(Dist.CLIENT) @Override public int getSkyColor() { return ceu; }
    }

    /** Ogros do inferno e saiyajins. */
    public static void configurar() {
        ((VegetaBiome) BIOMA_VEGETA.get()).configurar();
        ((BiomaVazio) BIOMA_ALEM.get()).criatura(net.minecraft.entity.EntityClassification.CREATURE,
                new Biome.SpawnListEntry(com.jinryuu.dragonblockc.ModEntidades.LUTADOR.get(), 10, 1, 2));
    }
}
