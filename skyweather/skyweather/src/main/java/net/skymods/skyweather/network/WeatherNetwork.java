package net.skymods.skyweather.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.skymods.skyweather.SkyWeather;
import net.skymods.skyweather.weather.WeatherData;

public final class WeatherNetwork {
    private WeatherNetwork() {}

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SkyWeather.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public static void register() {
        CHANNEL.registerMessage(0, WeatherSyncPacket.class,
                WeatherSyncPacket::encode, WeatherSyncPacket::decode, WeatherSyncPacket::handle);
    }

    public static void sendTo(ServerPlayer player, WeatherData data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new WeatherSyncPacket(data));
    }
}
