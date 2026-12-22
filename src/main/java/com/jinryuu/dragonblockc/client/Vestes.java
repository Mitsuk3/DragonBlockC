package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.Vestida;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

/** Pecas extras das roupas (casaco, capa, casco, pulseiras, aureola, natal), presas a cada parte do corpo. */
public class Vestes {
    private static final EquipmentSlotType[] ONDE = {EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS, EquipmentSlotType.FEET};
    private final ModeloPecas pecas = new ModeloPecas("vestes.txt", 64, 32);

    void desenhar(MatrixStack p, IRenderTypeBuffer buffer, int luz, int camada, AbstractClientPlayerEntity j, PlayerModel<AbstractClientPlayerEntity> m) {
        for (EquipmentSlotType s : ONDE) desenhar(p, buffer, luz, camada, j.getItemStackFromSlot(s).getItem(), m);
    }

    void desenhar(MatrixStack p, IRenderTypeBuffer buffer, int luz, int camada, Item i, PlayerModel<AbstractClientPlayerEntity> m) {
        if (!(i instanceof Vestida) || ((Vestida) i).veste().isEmpty()) return;
        String v = ((Vestida) i).veste();
        RenderType t = RenderType.getEntityCutoutNoCull(new ResourceLocation(DragonBlockC.MODID, "textures/entity/vestes/" + v + ".png"));
        parte(p, buffer, t, luz, camada, v + ".cabeca", m.bipedHead);
        parte(p, buffer, t, luz, camada, v + ".corpo", m.bipedBody);
        parte(p, buffer, t, luz, camada, v + ".bracoD", m.bipedRightArm);
        parte(p, buffer, t, luz, camada, v + ".bracoE", m.bipedLeftArm);
        parte(p, buffer, t, luz, camada, v + ".pernaD", m.bipedRightLeg);
        parte(p, buffer, t, luz, camada, v + ".pernaE", m.bipedLeftLeg);
    }

    private void parte(MatrixStack p, IRenderTypeBuffer buffer, RenderType t, int luz, int camada, String grupo, ModelRenderer corpo) {
        if (pecas.grupo(grupo) == null) return;
        p.push();
        corpo.translateRotate(p);
        pecas.desenhar(grupo, p, buffer.getBuffer(t), luz, camada, 0xFFFFFF);
        p.pop();
    }
}
