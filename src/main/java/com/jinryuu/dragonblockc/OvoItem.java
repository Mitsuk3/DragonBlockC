package com.jinryuu.dragonblockc;

import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.function.Function;

/** Ovo de invocacao: cria no bloco clicado o que 'faz' devolver. */
public class OvoItem extends Item {
    private final Function<World, Entity> faz;
    public final int fundo, manchas;

    public OvoItem(int fundo, int manchas, Function<World, Entity> faz, Properties p) { super(p); this.faz = faz; this.fundo = fundo; this.manchas = manchas; }

    @Override
    public ActionResultType onItemUse(ItemUseContext c) {
        World m = c.getWorld();
        if (m.isRemote) return ActionResultType.SUCCESS;
        BlockPos p = c.getPos().offset(c.getFace());
        Entity e = faz.apply(m);
        if (e == null) return ActionResultType.FAIL;
        e.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, m.rand.nextFloat() * 360, 0);
        m.addEntity(e);
        if (c.getPlayer() == null || !c.getPlayer().isCreative()) c.getItem().shrink(1);
        return ActionResultType.SUCCESS;
    }
}
