package net.skymods.skyweather.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.skymods.skyweather.SkyWeather;
import net.skymods.skyweather.weather.WeatherType;

@Mod.EventBusSubscriber(modid = SkyWeather.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.isPaused()) return;

        ClientWeather.tick();
        if (level.dimension() == Level.OVERWORLD) {
            level.setRainLevel(ClientWeather.rain);
            level.setThunderLevel(ClientWeather.thunder);
        }
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog e) {
        if (e.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
        Camera cam = e.getCamera();
        if (cam.getFluidInCamera() != FogType.NONE) return; // eau / lave / neige poudreuse

        float vis = ClientWeather.fog;
        float far = e.getFarPlaneDistance();
        if (vis >= far) return;

        e.setNearPlaneDistance(Math.min(e.getNearPlaneDistance(), vis * 0.1f));
        e.setFarPlaneDistance(vis);
        e.setCanceled(true); // nécessaire pour que Forge applique nos valeurs
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor e) {
        float k = Mth.clamp(1.0f - ClientWeather.fog / 400.0f, 0.0f, 1.0f); // 0 = dégagé, 1 = très dense
        if (k <= 0.001f) return;
        float gray = ClientWeather.target().type() == WeatherType.FOG ? 0.78f : 0.38f;
        e.setRed(Mth.lerp(k, e.getRed(), gray));
        e.setGreen(Mth.lerp(k, e.getGreen(), gray));
        e.setBlue(Mth.lerp(k, e.getBlue(), gray));
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut e) {
        ClientWeather.reset();
    }
}
