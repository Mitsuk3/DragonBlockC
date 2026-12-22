package com.jinryuu.dragonblockc.client;

import com.jinryuu.dragonblockc.RoupaItem;
import com.jinryuu.dragonblockc.core.Espacos;
import com.jinryuu.dragonblockc.core.Visual;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/** Desenha o que esta nos espacos extras: o corpo por baixo da armadura, os pesos e os enfeites por cima. */
class RoupasExtras {
    private static final Map<String, ResourceLocation> TEX = new HashMap<>();
    private final Map<Float, ModeloArmadura> modelos = new HashMap<>();
    /** A camada de fora cresce um pouco a cada enfeite, para um nao piscar dentro do outro. */
    private static float folga(int i) { return i == Espacos.CORPO ? 0.3f : i == Espacos.PESO ? 1.06f : i == Espacos.CABECA ? 1.04f : 1.1f + (i - Espacos.ENFEITES) * 0.03f; }

    void desenhar(MatrixStack p, IRenderTypeBuffer buffer, int luz, int camada, AbstractClientPlayerEntity j, Visual v, PlayerModel<AbstractClientPlayerEntity> dono, Vestes vestes,
                  float passo, float forcaPasso, float idade, float yaw, float pitch) {
        for (int i = 0; i < v.espacos.length; i++) {
            ItemStack s = v.espacos[i];
            if (!(s.getItem() instanceof RoupaItem)) continue;
            RoupaItem r = (RoupaItem) s.getItem();
            vestes.desenhar(p, buffer, luz, camada, r, dono);
            String nome = r.getArmorMaterial().getName();
            if (nome.endsWith("roupa_vazia")) continue;
            EquipmentSlotType onde = r.getEquipmentSlot();
            boolean pernas = onde == EquipmentSlotType.LEGS;
            ModeloArmadura m = modelos.computeIfAbsent(pernas ? folga(i) - 0.4f : folga(i), ModeloArmadura::new);
            dono.setModelAttributes(m);
            m.setRotationAngles(j, passo, forcaPasso, idade, yaw, pitch);
            m.setVisible(false);
            switch (onde) {
                case HEAD: m.bipedHead.showModel = m.bipedHeadwear.showModel = true; break;
                case CHEST: m.bipedBody.showModel = m.bipedRightArm.showModel = m.bipedLeftArm.showModel = true; break;
                case LEGS: m.bipedBody.showModel = m.bipedRightLeg.showModel = m.bipedLeftLeg.showModel = true; break;
                default: m.bipedRightLeg.showModel = m.bipedLeftLeg.showModel = true;
            }
            String base = nome.substring(nome.indexOf(':') + 1) + (pernas ? "_layer_2" : "_layer_1");
            int cor = s.getItem() instanceof IDyeableArmorItem ? ((IDyeableArmorItem) s.getItem()).getColor(s) : 0xFFFFFF;
            pintar(p, buffer, luz, camada, m, base, cor);
            if (s.getItem() instanceof IDyeableArmorItem) pintar(p, buffer, luz, camada, m, base + "_overlay", 0xFFFFFF);
        }
    }

    private static void pintar(MatrixStack p, IRenderTypeBuffer buffer, int luz, int camada, ModeloArmadura m, String nome, int cor) {
        ResourceLocation t = TEX.computeIfAbsent(nome, n -> new ResourceLocation(com.jinryuu.dragonblockc.DragonBlockC.MODID, "textures/models/armor/" + n + ".png"));
        m.render(p, buffer.getBuffer(RenderType.getEntityCutoutNoCull(t)), luz, camada, (cor >> 16 & 255) / 255f, (cor >> 8 & 255) / 255f, (cor & 255) / 255f, 1);
    }
}
