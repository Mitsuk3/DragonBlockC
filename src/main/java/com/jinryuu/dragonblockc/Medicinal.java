package com.jinryuu.dragonblockc;

import com.jinryuu.dragonblockc.core.CoreDados;
import com.jinryuu.dragonblockc.core.CoreRegras;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FlowingFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidAttributes;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Liquido medicinal de verdade: corre pelo chao, enche baldes e cura quem mergulha nele. */
public class Medicinal {
    public static final DeferredRegister<Fluid> FLUIDOS = new DeferredRegister<>(ForgeRegistries.FLUIDS, DragonBlockC.MODID);
    public static RegistryObject<FlowingFluid> PARADO, CORRENTE;
    public static RegistryObject<FlowingFluidBlock> BLOCO;
    public static RegistryObject<net.minecraft.item.Item> BALDE;

    private static ResourceLocation tex(String n) { return new ResourceLocation(DragonBlockC.MODID, "block/medical_liquid_" + n); }
    private static ForgeFlowingFluid.Properties prop() {
        return new ForgeFlowingFluid.Properties(PARADO, CORRENTE, FluidAttributes.builder(tex("still"), tex("flow")).overlay(tex("overlay")).luminosity(8).density(1100).viscosity(1500))
                .bucket(BALDE).block(BLOCO);
    }

    static void registrar() {
        PARADO = FLUIDOS.register("medical_liquid", () -> new ForgeFlowingFluid.Source(prop()));
        CORRENTE = FLUIDOS.register("flowing_medical_liquid", () -> new ForgeFlowingFluid.Flowing(prop()));
        BLOCO = ModBlocks.BLOCKS.register("medical_liquid", () -> new Bloco(PARADO, Block.Properties.create(Material.WATER).doesNotBlockMovement().hardnessAndResistance(100).lightValue(8).noDrops()));
        BALDE = ModItems.ITEMS.register("medical_liquid_bucket", () -> new BaldeMedicinalItem(PARADO, new net.minecraft.item.Item.Properties().group(DragonBlockC.ABA).maxStackSize(1)));
    }

    private static class Bloco extends FlowingFluidBlock {
        Bloco(java.util.function.Supplier<? extends FlowingFluid> f, Properties p) { super(f, p); }

        @Override
        public void onEntityCollision(BlockState s, World m, BlockPos p, Entity e) {
            if (m.isRemote || !(e instanceof LivingEntity) || e.ticksExisted % 20 != 0) return;
            LivingEntity v = (LivingEntity) e;
            v.heal(Math.max(1, v.getMaxHealth() * 0.03f));
            if (v instanceof PlayerEntity && CoreDados.racaEscolhida((PlayerEntity) v)) {
                PlayerEntity j = (PlayerEntity) v;
                CoreDados.setKi(j, Math.min(CoreRegras.kiMax(j), CoreDados.ki(j) + CoreRegras.kiMax(j) / 50));
            }
        }
    }
}
