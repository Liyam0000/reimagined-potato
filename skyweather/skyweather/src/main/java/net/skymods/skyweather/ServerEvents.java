package net.skymods.skyweather;

import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.skymods.skyweather.network.WeatherNetwork;
import net.skymods.skyweather.weather.WeatherData;
import net.skymods.skyweather.weather.WeatherManager;
import net.skymods.skyweather.weather.WeatherType;

@Mod.EventBusSubscriber(modid = SkyWeather.MODID)
public final class ServerEvents {
    private ServerEvents() {}

    private static final Random RNG = new Random();
    /** true = éclairs purement visuels (pas de feu, pas de dégâts). */
    private static final boolean LIGHTNING_VISUAL_ONLY = true;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent e) {
        // La météo vanilla est remplacée par SkyWeather : on la coupe.
        e.getServer().getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, e.getServer());
        for (ServerLevel l : e.getServer().getAllLevels()) {
            l.setWeatherParameters(6000, 0, false, false);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 10 != 0) return;

        ServerLevel level = sp.serverLevel();
        boolean overworld = level.dimension() == Level.OVERWORLD;
        WeatherData d = overworld
                ? WeatherManager.sample(level.getServer(), sp.getX(), sp.getZ())
                : WeatherData.CLEAR;
        WeatherNetwork.sendTo(sp, d);

        if (overworld && d.type() == WeatherType.STORM && sp.tickCount % 20 == 0) {
            maybeLightning(level, sp, d);
        }
    }

    private static void maybeLightning(ServerLevel level, ServerPlayer sp, WeatherData d) {
        if (RNG.nextFloat() > 0.08f + 0.22f * d.intensity()) return; // probabilité par seconde
        double ang = RNG.nextDouble() * Math.PI * 2.0;
        double dist = 30.0 + RNG.nextDouble() * 90.0;
        int x = (int) (sp.getX() + Math.cos(ang) * dist);
        int z = (int) (sp.getZ() + Math.sin(ang) * dist);
        BlockPos probe = new BlockPos(x, 0, z);
        if (!level.hasChunkAt(probe)) return;
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, probe);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(Vec3.atBottomCenterOf(top));
        bolt.setVisualOnly(LIGHTNING_VISUAL_ONLY);
        level.addFreshEntity(bolt);
    }
}
