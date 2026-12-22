package com.jinryuu.dragonblockc.rede;

import com.jinryuu.dragonblockc.DragonBlockC;
import com.jinryuu.dragonblockc.core.Visual;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public class Rede {
    private static final String PROTOCOLO = "6";
    public static final SimpleChannel CANAL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DragonBlockC.MODID, "principal"), () -> PROTOCOLO, PROTOCOLO::equals, PROTOCOLO::equals);

    public static void registrar() {
        int id = 0;
        CANAL.registerMessage(id++, PacoteAcao.class, PacoteAcao::codificar, PacoteAcao::decodificar, PacoteAcao::tratar);
        CANAL.registerMessage(id++, PacoteSync.class, PacoteSync::codificar, PacoteSync::decodificar, PacoteSync::tratar);
        CANAL.registerMessage(id++, PacoteAbrirDesejos.class, PacoteAbrirDesejos::codificar, PacoteAbrirDesejos::decodificar, PacoteAbrirDesejos::tratar);
        CANAL.registerMessage(id++, PacoteDesejo.class, PacoteDesejo::codificar, PacoteDesejo::decodificar, PacoteDesejo::tratar);
        CANAL.registerMessage(id++, PacoteVisual.class, PacoteVisual::codificar, PacoteVisual::decodificar, PacoteVisual::tratar);
        CANAL.registerMessage(id++, PacotePersonagem.class, PacotePersonagem::codificar, PacotePersonagem::decodificar, PacotePersonagem::tratar);
        CANAL.registerMessage(id++, PacoteMovimento.class, PacoteMovimento::codificar, PacoteMovimento::decodificar, PacoteMovimento::tratar);
        CANAL.registerMessage(id++, PacoteEfeito.class, PacoteEfeito::codificar, PacoteEfeito::decodificar, PacoteEfeito::tratar);
        CANAL.registerMessage(id++, PacoteTexto.class, PacoteTexto::codificar, PacoteTexto::decodificar, PacoteTexto::tratar);
        CANAL.registerMessage(id++, PacoteSaga.class, PacoteSaga::codificar, PacoteSaga::decodificar, PacoteSaga::tratar);
        CANAL.registerMessage(id++, PacoteTecnicas.class, PacoteTecnicas::codificar, PacoteTecnicas::decodificar, PacoteTecnicas::tratar);
        CANAL.registerMessage(id++, PacoteEditarTecnica.class, PacoteEditarTecnica::codificar, PacoteEditarTecnica::decodificar, PacoteEditarTecnica::tratar);
        CANAL.registerMessage(id++, PacoteStatus.class, PacoteStatus::codificar, PacoteStatus::decodificar, PacoteStatus::tratar);
        CANAL.registerMessage(id++, PacoteMelhorar.class, PacoteMelhorar::codificar, PacoteMelhorar::decodificar, PacoteMelhorar::tratar);
        CANAL.registerMessage(id++, PacoteViagem.class, PacoteViagem::codificar, PacoteViagem::decodificar, PacoteViagem::tratar);
    }

    /** Aparencia de p para ele mesmo e para todos que o enxergam. */
    public static void enviarVisual(ServerPlayerEntity p) {
        CANAL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), new PacoteVisual(p.getUniqueID(), Visual.de(p)));
    }

    /** Aparencia de 'alvo' so para quem acabou de comecar a enxerga-lo. */
    public static void enviarVisual(ServerPlayerEntity alvo, ServerPlayerEntity para) {
        CANAL.send(PacketDistributor.PLAYER.with(() -> para), new PacoteVisual(alvo.getUniqueID(), Visual.de(alvo)));
    }

    public static void sincronizar(ServerPlayerEntity p) {
        CANAL.send(PacketDistributor.PLAYER.with(() -> p), PacoteSync.de(p));
    }
}
