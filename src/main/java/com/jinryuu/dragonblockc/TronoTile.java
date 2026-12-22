package com.jinryuu.dragonblockc;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** So existe para o trono ser desenhado com o modelo original. */
public class TronoTile extends TileEntity {
    public static final DeferredRegister<TileEntityType<?>> TIPOS = new DeferredRegister<>(ForgeRegistries.TILE_ENTITIES, DragonBlockC.MODID);
    @SuppressWarnings("ConstantConditions")
    public static final RegistryObject<TileEntityType<TronoTile>> TIPO = TIPOS.register("trono", () -> TileEntityType.Builder.create(TronoTile::new, ModExtras.bloco("namekian_throne")).build(null));

    public TronoTile() { super(TIPO.get()); }
    @Override public AxisAlignedBB getRenderBoundingBox() { return new AxisAlignedBB(getPos()).grow(1.5).expand(0, 1.5, 0); }
}
