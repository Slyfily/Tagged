package kqffee.tagged.payload;

import kqffee.tagged.Tagged;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record NotificationPayload(NbtCompound nbtCompound) implements CustomPayload {
    public static final Id<NotificationPayload> ID = new Id<>(Identifier.of(Tagged.MOD_ID, "notification"));
    public static final PacketCodec<RegistryByteBuf, NotificationPayload> CODEC = PacketCodec.tuple(PacketCodecs.NBT_COMPOUND, NotificationPayload::nbtCompound, NotificationPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
