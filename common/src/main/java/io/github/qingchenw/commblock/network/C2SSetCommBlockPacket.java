package io.github.qingchenw.commblock.network;

import dev.architectury.networking.NetworkManager;
import io.github.qingchenw.commblock.CommBlockMod;
import io.github.qingchenw.commblock.blockentity.CommunicationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public record C2SSetCommBlockPacket(BlockPos pos, String device, byte[] data) implements CustomPacketPayload {
    public static final Type<C2SSetCommBlockPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(CommBlockMod.MOD_ID, "set_comm_block"));

    public static final StreamCodec<RegistryFriendlyByteBuf, C2SSetCommBlockPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, C2SSetCommBlockPacket::pos,
            ByteBufCodecs.STRING_UTF8, C2SSetCommBlockPacket::device,
            ByteBufCodecs.BYTE_ARRAY, C2SSetCommBlockPacket::data,
            C2SSetCommBlockPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void receivePacket(C2SSetCommBlockPacket packet, NetworkManager.PacketContext context) {
        final Player player = context.getPlayer();
        context.queue(() -> {
            if (!player.canUseGameMasterBlocks()) {
                player.sendSystemMessage(Component.translatable("advMode.notAllowed"));
                return;
            }
            if (player.level().getBlockEntity(packet.pos()) instanceof CommunicationBlockEntity communicationBlockEntity) {
                communicationBlockEntity.setDevice(packet.device());
                communicationBlockEntity.setData(packet.data());
                communicationBlockEntity.onUpdated();
                player.sendSystemMessage(Component.translatable("communication.setData.success"));
            }
        });
    }
}
