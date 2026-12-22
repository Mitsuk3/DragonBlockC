package com.jinryuu.dragonblockc.mundo;

import com.jinryuu.dragonblockc.ModExtras;
import com.jinryuu.dragonblockc.Recipientes;
import com.jinryuu.dragonblockc.TronoTile;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.IIntArray;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.RegistryObject;

/** Aparelho de gravidade do original: queima combustivel de fornalha e pesa sobre quem estiver a ate 10 blocos. */
public class GravidadeTile extends TileEntity implements ITickableTileEntity, INamedContainerProvider {
    public static final int MAXIMO = 1000;
    private static final int ALCANCE = 10;
    @SuppressWarnings("ConstantConditions")
    public static final RegistryObject<TileEntityType<GravidadeTile>> TIPO = TronoTile.TIPOS.register("gravidade", () -> TileEntityType.Builder.create(GravidadeTile::new, ModExtras.bloco("gravity_device")).build(null));

    /** So chama a classe, para o registro acontecer antes do evento. */
    public static void registrar() { }

    public final Inventory combustivel = new Inventory(1) { @Override public void markDirty() { super.markDirty(); GravidadeTile.this.markDirty(); } };
    private int queima, total, gravidade = 1;
    private final IIntArray numeros = new IIntArray() {
        @Override public int get(int i) { return i == 0 ? queima : i == 1 ? total : gravidade; }
        @Override public void set(int i, int v) { }
        @Override public int size() { return 3; }
    };

    public GravidadeTile() { super(TIPO.get()); }

    public void escolher(int g) { gravidade = Math.max(1, Math.min(MAXIMO, g)); markDirty(); }

    @Override
    public void tick() {
        if (world == null || world.isRemote) return;
        if (queima > 0) queima--;
        if (queima == 0 && gravidade > 1) {
            ItemStack c = combustivel.getStackInSlot(0);
            int t = c.isEmpty() ? 0 : ForgeHooks.getBurnTime(c);
            if (t > 0) {
                queima = total = Math.min(t, Short.MAX_VALUE); // o numero viaja num short ate a tela
                ItemStack resto = c.getContainerItem();
                c.shrink(1);
                if (c.isEmpty()) combustivel.setInventorySlotContents(0, resto);
                markDirty();
            }
        }
        boolean ligado = queima > 0 && gravidade > 1;
        BlockState s = getBlockState();
        if (s.getBlock() instanceof GravidadeBlock && s.get(GravidadeBlock.LIGADO) != ligado) world.setBlockState(pos, s.with(GravidadeBlock.LIGADO, ligado), 3);
        if (ligado && world.getGameTime() % 10 == 0) for (PlayerEntity p : world.getEntitiesWithinAABB(PlayerEntity.class, new AxisAlignedBB(pos).grow(ALCANCE))) Gravidade.pesar(p, gravidade);
    }

    @Override
    public CompoundNBT write(CompoundNBT n) {
        super.write(n);
        n.putInt("queima", queima); n.putInt("total", total); n.putInt("gravidade", gravidade);
        n.put("combustivel", combustivel.getStackInSlot(0).write(new CompoundNBT()));
        return n;
    }

    @Override
    public void read(CompoundNBT n) {
        super.read(n);
        queima = n.getInt("queima"); total = n.getInt("total"); gravidade = Math.max(1, n.getInt("gravidade"));
        combustivel.setInventorySlotContents(0, ItemStack.read(n.getCompound("combustivel")));
    }

    @Override public ITextComponent getDisplayName() { return new TranslationTextComponent("block.dragonblockc.gravity_device"); }
    @Override public Container createMenu(int id, PlayerInventory inv, PlayerEntity p) { return new Recipientes.Gravidade(id, inv, combustivel, numeros, this); }
}
