package net.skymods.skyweather.network;

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.skymods.skyweather.client.ClientWeather;
import net.skymods.skyweather.weather.WeatherData;
import net.skymods.skyweather.weather.WeatherType;

public class WeatherSyncPacket {
    private final WeatherData data;

    public WeatherSyncPacket(WeatherData data) {
        this.data = data;
    }

    public static void encode(WeatherSyncPacket p, FriendlyByteBuf buf) {
        buf.writeByte(p.data.type().ordinal());
        buf.writeFloat(p.data.intensity());
        buf.writeFloat(p.data.windX());
        buf.writeFloat(p.data.windZ());
    }

    public static WeatherSyncPacket decode(FriendlyByteBuf buf) {
        WeatherType type = WeatherType.byOrdinal(buf.readByte());
        float intensity = buf.readFloat();
        float wx = buf.readFloat();
        float wz = buf.readFloat();
        return new WeatherSyncPacket(new WeatherData(type, intensity, wx, wz));
    }

    public static void handle(WeatherSyncPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientWeather.receive(p.data)));
        ctx.get().setPacketHandled(true);
    }
}
