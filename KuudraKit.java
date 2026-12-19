package dev.kuudrakit;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class KuudraKit implements ClientModInitializer {
    public static final String MOD_ID = "kuudrakit";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        KuudraKitConfig.load();
        LOGGER.info("KuudraKit loaded, no features registered yet");
    }
}
