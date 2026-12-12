package io.github.qingchenw.commblock.network;

import dev.architectury.networking.NetworkManager;
import io.github.qingchenw.commblock.CommBlockMod;
import io.github.qingchenw.commblock.client.gui.CommunicationBlockEditScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

public record S2CDeviceListPacket(List<Pair<String, Boolean>> devices) implements CustomPacketPayload {
    public static final Type<S2CDeviceListPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(CommBlockMod.MOD_ID, "device_list"));

    private static final StreamCodec<RegistryFriendlyByteBuf, Pair<String, Boolean>> DEVICE_ENTRY_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Pair::getLeft,
            ByteBufCodecs.BOOL, Pair::getRight,
            Pair::of
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, S2CDeviceListPacket> STREAM_CODEC =
            DEVICE_ENTRY_CODEC.apply(ByteBufCodecs.list())
                    .map(S2CDeviceListPacket::new, S2CDeviceListPacket::devices);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Environment(EnvType.CLIENT)
    public static void receivePacket(S2CDeviceListPacket packet, NetworkManager.PacketContext context) {
        context.queue(() -> {
            if (Minecraft.getInstance().screen instanceof CommunicationBlockEditScreen communicationBlockEditScreen) {
                communicationBlockEditScreen.updateDeviceList(packet.devices());
            }
        });
    }
}
