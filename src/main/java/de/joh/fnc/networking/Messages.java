package de.joh.fnc.networking;

import de.joh.fnc.FactionsAndCuriosities;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Communication between client and server with packages of this mod.
 * @author Joh0210
 */
@EventBusSubscriber(modid = FactionsAndCuriosities.MOD_ID)
public class Messages {
    private static final String PROTOCOL_VERSION = "1.0";

    /**
     * The mod has no packets of its own yet. New ones are registered here with {@code registrar.playToServer(...)} and
     * {@code registrar.playToClient(...)}.
     */
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event){
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
    }

    public static void sendToServer(CustomPacketPayload message){
        PacketDistributor.sendToServer(message);
    }

    public static void sendToPlayer(CustomPacketPayload message, ServerPlayer player){
        PacketDistributor.sendToPlayer(player, message);
    }
}
