package betterwithroles;

import betterwithroles.command.CommandRole;
import betterwithroles.config.Data;
import melib.MelibCommands;
import melib.MelibServer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.net.command.CommandManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import turniplabs.halplibe.HalpLibe;

public class BetterWithRoles implements ModInitializer {

	public static final String MOD_ID = HalpLibe.registerMod("betterwithroles", true);
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final boolean isServer = FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;

	@Override
	public void onInitialize() {
		LOGGER.info("Better with Roles initializing!");
		Data.MainConfig.reload();
		Data.Roles.reload();
		MelibCommands.onServerRegister(BetterWithRoles::registerServerCommands);
		MelibServer.onStarted(BetterWithRoles::afterServerStart);
		LOGGER.info("Better with Roles initialized!");
	}

	public static void registerServerCommands() {
		CommandManager.registerCommand(new CommandRole());
	}

	public static void afterServerStart() {
		if (isServer) {
			Data.MainConfig.reload();
			Data.Roles.reload();
		}
	}
}
