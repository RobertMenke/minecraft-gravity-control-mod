package gravity_changer;

import com.mojang.logging.LogUtils;
import gravity_changer.api.RotationParameters;
import gravity_changer.config.GravityChangerConfig;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * Core initializer for the (slimmed) Gravity Changer engine.
 *
 * <p>This is a stripped-down fork of the Gravity Changer / Gravity API mod, ported to
 * Minecraft 1.21.10. It keeps only the player-focused gravity mechanics (physics,
 * collision, camera reorientation and control remapping) plus the public
 * {@link gravity_changer.api.GravityChangerAPI}. Items, potions, plating blocks,
 * mob-specific behaviour and the config GUI have been removed.
 *
 * <p>The actual game feature ("/start random gravity") lives in the
 * {@code randomgravity} package and drives this engine through the API.
 */
public class GravityChangerMod implements ModInitializer {
    public static final String NAMESPACE = "gravity_changer";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** Global config. Plain POJO defaults (no GUI). */
    public static GravityChangerConfig config = new GravityChangerConfig();

    @Override
    public void onInitialize() {
        RotationParameters.updateDefault();
        LOGGER.info("[random-gravity] gravity engine ready");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
    }
}
