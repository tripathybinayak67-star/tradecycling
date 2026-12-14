package dev.tradecycling.network;

import dev.tradecycling.TradeCycling;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CycleTradesPayload() implements CustomPacketPayload {
	public static final CycleTradesPayload INSTANCE = new CycleTradesPayload();
	public static final Type<CycleTradesPayload> TYPE = new Type<>(TradeCycling.id("cycle_trades"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CycleTradesPayload> CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<CycleTradesPayload> type() {
		return TYPE;
	}
}
