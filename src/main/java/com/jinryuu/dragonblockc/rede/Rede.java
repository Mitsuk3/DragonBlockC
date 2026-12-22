package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.DragonBlockC;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public class Rede {
    private static final String PROTOCOLO = "2";
    public static final SimpleChannel CANAL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DragonBlockC.MODID, "principal"), () -> PROTOCOLO, PROTOCOLO::equals, PROTOCOLO::equals);

    public static void registrar() {
        int id = 0;
        CANAL.registerMessage(id++, PacoteAcao.class, PacoteAcao::codificar, PacoteAcao::decodificar, PacoteAcao::tratar);
        CANAL.registerMessage(id++, PacoteSync.class, PacoteSync::codificar, PacoteSync::decodificar, PacoteSync::tratar);
        CANAL.registerMessage(id++, PacoteAbrirDesejos.class, PacoteAbrirDesejos::codificar, PacoteAbrirDesejos::decodificar, PacoteAbrirDesejos::tratar);
        CANAL.registerMessage(id++, PacoteDesejo.class, PacoteDesejo::codificar, PacoteDesejo::decodificar, PacoteDesejo::tratar);
    }

    public static void sincronizar(ServerPlayerEntity p) {
        CANAL.send(PacketDistributor.PLAYER.with(() -> p), PacoteSync.de(p));
    }
}
