package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.TronoBlock;
import com.jinryuu.dragonblockc.TronoTile;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Vector3f;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.util.ResourceLocation;

/** O trono namekuseijin, com o modelo do original. */
public class TronoRenderer extends TileEntityRenderer<TronoTile> {
    private static final ResourceLocation TEX = new ResourceLocation(DragonBlockC.MODID, "textures/entity/trono.png");
    private final ModeloPecas modelo = new ModeloPecas("trono.txt", 256, 128);

    public TronoRenderer(TileEntityRendererDispatcher d) { super(d); }

    @Override
    public void render(TronoTile t, float parcial, MatrixStack pilha, IRenderTypeBuffer buffer, int luz, int camada) {
        pilha.push();
        pilha.translate(0.5, 1.5, 0.5);
        pilha.rotate(Vector3f.YP.rotationDegrees(180 - t.getBlockState().get(TronoBlock.HORIZONTAL_FACING).getHorizontalAngle()));
        pilha.scale(-1, -1, 1);
        modelo.desenhar("trono", pilha, buffer.getBuffer(RenderType.getEntityCutoutNoCull(TEX)), luz, camada, 0xFFFFFF);
        pilha.pop();
    }
}
