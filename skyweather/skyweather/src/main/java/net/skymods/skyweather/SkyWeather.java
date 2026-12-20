package net.skymods.skyweather;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.skymods.skyweather.network.WeatherNetwork;

@Mod(SkyWeather.MODID)
public class SkyWeather {
    public static final String MODID = "skyweather";

    public SkyWeather() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(WeatherNetwork::register);
    }
}
