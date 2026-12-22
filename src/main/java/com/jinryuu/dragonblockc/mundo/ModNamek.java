package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.EsferasMundo;
import com.jinryuu.dragonblockc.LutadorEntity;
import com.jinryuu.dragonblockc.ModBlocks;
import com.jinryuu.dragonblockc.ModEntidades;
import io.netty.buffer.Unpooled;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.DefaultBiomeFeatures;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraft.world.gen.placement.CountRangeConfig;
import net.minecraft.world.gen.placement.FrequencyConfig;
import net.minecraft.world.gen.placement.Placement;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.ModDimension;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.RegisterDimensionsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.server.ServerLifecycleHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Registros e viagem da dimensao de Namekusei. Alturas, arvores e minerio por chunk seguem o DBC 1.4.85. */
@Mod.EventBusSubscriber(modid = DragonBlockC.MODID)
public class ModNamek {
    public static final ResourceLocation ID = new ResourceLocation(DragonBlockC.MODID, "namek");

    private static final DeferredRegister<ModDimension> DIMENSOES = new DeferredRegister<>(ForgeRegistries.MOD_DIMENSIONS, DragonBlockC.MODID);
    private static final DeferredRegister<Biome> BIOMAS = new DeferredRegister<>(ForgeRegistries.BIOMES, DragonBlockC.MODID);
    private static final DeferredRegister<Feature<?>> ESTRUTURAS = new DeferredRegister<>(ForgeRegistries.FEATURES, DragonBlockC.MODID);

    private static final RegistryObject<ModDimension> DIMENSAO = DIMENSOES.register("namek", () -> ModDimension.withFactory(NamekDimension::new));
    public static final RegistryObject<Biome> BIOMA = BIOMAS.register("namek", NamekBiome::new);
    private static final RegistryObject<Feature<NoFeatureConfig>> AJISA = ESTRUTURAS.register("ajisa", () -> new AjisaFeature(NoFeatureConfig::deserialize));

    private static final RegistryObject<Feature<NoFeatureConfig>> MUSGO = ESTRUTURAS.register("musgo_medicinal", () -> new MusgoFeature(NoFeatureConfig::deserialize));
    /** Cerejeiras, mognos e bordos nos biomas de floresta da Terra. */
    public static final RegistryObject<Feature<NoFeatureConfig>> ARVORES = ESTRUTURAS.register("arvores", () -> new ArvoreFeature(NoFeatureConfig::deserialize));

    private static final List<RegistryObject<Feature<NoFeatureConfig>>> CONSTRUCOES = new ArrayList<>();
    static {
        for (ConstrucaoFeature.Tipo t : ConstrucaoFeature.Tipo.values()) {
            CONSTRUCOES.add(ESTRUTURAS.register(t.name().toLowerCase(java.util.Locale.ROOT), () -> new ConstrucaoFeature(t, NoFeatureConfig::deserialize)));
        }
    }

    private static final Set<UUID> VIAGENS = new LinkedHashSet<>();

    static Feature<NoFeatureConfig> construcao(ConstrucaoFeature.Tipo t) { return CONSTRUCOES.get(t.ordinal()).get(); }

    public static void registrar(IEventBus bus) {
        DIMENSOES.register(bus);
        BIOMAS.register(bus);
        ESTRUTURAS.register(bus);
    }

    /** Chamado no setup comum, quando blocos, entidades e geradores ja existem. */
    public static void configurar() {
        NamekBiome b = (NamekBiome) BIOMA.get();
        DefaultBiomeFeatures.addCarvers(b);
        DefaultBiomeFeatures.addOres(b);
        b.addFeature(GenerationStage.Decoration.VEGETAL_DECORATION, MUSGO.get().withConfiguration(IFeatureConfig.NO_FEATURE_CONFIG)
                .withPlacement(Placement.COUNT_HEIGHTMAP.configure(new FrequencyConfig(1))));
        b.addFeature(GenerationStage.Decoration.VEGETAL_DECORATION, AJISA.get().withConfiguration(IFeatureConfig.NO_FEATURE_CONFIG)
                .withPlacement(Placement.COUNT_HEIGHTMAP.configure(new FrequencyConfig(2))));
        for (RegistryObject<Feature<NoFeatureConfig>> f : CONSTRUCOES) {
            if (f != CONSTRUCOES.get(ConstrucaoFeature.Tipo.ALDEIA.ordinal())) continue; // as outras sao de outros planetas
            b.addFeature(GenerationStage.Decoration.SURFACE_STRUCTURES, f.get().withConfiguration(IFeatureConfig.NO_FEATURE_CONFIG)
                    .withPlacement(Placement.COUNT_HEIGHTMAP.configure(new FrequencyConfig(1))));
        }
        // No original sao 10 veios de Warenai por chunk; 4 ja vem de GeracaoMinerios, que cobre todos os biomas.
        b.addFeature(GenerationStage.Decoration.UNDERGROUND_ORES, Feature.ORE.withConfiguration(new OreFeatureConfig(
                OreFeatureConfig.FillerBlockType.NATURAL_STONE, ModBlocks.WARENAI_ORE.get().getDefaultState(), 5))
                .withPlacement(Placement.COUNT_RANGE.configure(new CountRangeConfig(6, 32, 0, 128))));
        b.criatura(EntityClassification.CREATURE, new Biome.SpawnListEntry(ModEntidades.LUTADOR.get(), 10, 1, 3));
        b.criatura(EntityClassification.MONSTER, new Biome.SpawnListEntry(EntityType.ZOMBIE, 100, 1, 4));
        b.criatura(EntityClassification.MONSTER, new Biome.SpawnListEntry(EntityType.SPIDER, 100, 1, 4));
        EntitySpawnPlacementRegistry.<LutadorEntity>register(ModEntidades.LUTADOR.get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                // No Outro Mundo, so no inferno, embaixo das nuvens.
                (t, m, motivo, p, r) -> (!ModMundos.ehAlem(m) || p.getY() < 60) && MobEntity.canSpawnOn(t, m, motivo, p, r));
    }

    @SubscribeEvent
    public static void dimensoes(RegisterDimensionsEvent e) {
        DimensionManager.registerOrGetDimension(ID, DIMENSAO.get(), new PacketBuffer(Unpooled.buffer()), true);
    }

    @Nullable
    public static DimensionType tipo() { return DimensionType.byName(ID); }

    public static boolean ehNamek(net.minecraft.world.IWorld mundo) { return mundo.getDimension().getType() == tipo(); }

    /** Mundo de Namekusei (ou a Terra), carregando-o se preciso. */
    public static ServerWorld mundo(net.minecraft.server.MinecraftServer servidor, boolean namek) {
        DimensionType t = namek ? tipo() : DimensionType.OVERWORLD;
        return servidor.getWorld(t == null ? DimensionType.OVERWORLD : t);
    }

    /** Troca de mundo so no fim do tick do servidor: durante o uso do item o jogador ainda esta sendo atualizado. */
    public static void agendarViagem(ServerPlayerEntity j) { VIAGENS.add(j.getUniqueID()); }

    @SubscribeEvent
    public static void fimDoTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || VIAGENS.isEmpty()) return;
        List<UUID> agora = new ArrayList<>(VIAGENS);
        VIAGENS.clear();
        for (UUID id : agora) {
            ServerPlayerEntity j = ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayerByUUID(id);
            if (j != null && j.isAlive()) viajar(j);
        }
    }

    /** Leva o jogador para o outro planeta, em terra firme perto das mesmas coordenadas. */
    public static void viajar(ServerPlayerEntity j) {
        ServerWorld destino = mundo(j.getServer(), !ehNamek(j.world));
        BlockPos p = pouso(destino, new BlockPos(j.getPosX(), 0, j.getPosZ()));
        j.stopRiding();
        j.teleport(destino, p.getX() + 0.5, p.getY() + 0.2, p.getZ() + 0.5, j.rotationYaw, j.rotationPitch);
        j.fallDistance = 0;
        if (ehNamek(destino)) EsferasMundo.garantir(destino, "namek_dragon_ball", j);
    }

    /** Procura chao seco em volta do ponto; se so houver agua, pousa na superficie dela. */
    static BlockPos pouso(ServerWorld mundo, BlockPos centro) {
        BlockPos reserva = null;
        for (int raio = 0; raio <= 96; raio += 24) {
            for (int lado = 0; lado < (raio == 0 ? 1 : 8); lado++) {
                double ang = lado * Math.PI / 4;
                int x = centro.getX() + (int) (Math.cos(ang) * raio), z = centro.getZ() + (int) (Math.sin(ang) * raio);
                mundo.getChunk(x >> 4, z >> 4);
                int y = mundo.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (y <= 1 || y > 250) continue;
                BlockPos p = new BlockPos(x, y, z);
                if (reserva == null) reserva = p;
                Material chao = mundo.getBlockState(p.down()).getMaterial();
                if (!chao.isLiquid() && chao != Material.LEAVES) return p;
            }
        }
        return reserva != null ? reserva : new BlockPos(centro.getX(), 100, centro.getZ());
    }

    /** Cobre tambem quem chega por comando (/execute in, /forge setdimension). */
    @SubscribeEvent
    public static void mudouDimensao(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getTo() == tipo() && e.getPlayer() instanceof ServerPlayerEntity) {
            ServerPlayerEntity j = (ServerPlayerEntity) e.getPlayer();
            EsferasMundo.garantir(j.getServerWorld(), "namek_dragon_ball", j);
        }
    }
}
