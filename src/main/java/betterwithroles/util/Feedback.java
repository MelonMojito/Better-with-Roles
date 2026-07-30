package betterwithroles.util;

import betterwithroles.BetterWithRoles;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.net.packet.PacketPlaySoundDirect;
import net.minecraft.core.sound.SoundCategory;
import net.minecraft.core.sound.SoundTypes;
import net.minecraft.server.entity.player.PlayerServer;
import org.jetbrains.annotations.NotNull;

/**
 * Command feedback using base game text formatting.
 * Arguments (%s) are wrapped in gray brackets: [arg]
 */
public class Feedback {

	public static void success(@NotNull PlayerServer player, @NotNull String message, Object... args) {
		send(player, TextFormatting.LIME, "note.harp", message, args);
	}

	public static void error(@NotNull PlayerServer player, @NotNull String message, Object... args) {
		send(player, TextFormatting.RED, "note.bd", message, args);
	}

	public static void destructive(@NotNull PlayerServer player, @NotNull String message, Object... args) {
		send(player, TextFormatting.ORANGE, "note.snare", message, args);
	}

	/**
	 * An argument rendered in a role's own colour instead of the usual light gray, so
	 * colour changes preview the colour they just set. Accepts a colour name or hex.
	 */
	public static Object colored(Object value, String colorNameOrHex) {
		return new ColoredArg(String.valueOf(value), RoleUtil.getCodeOrHex(colorNameOrHex));
	}

	private record ColoredArg(String value, String colorCode) {
		@Override
		public @NotNull String toString() {
			return value;
		}
	}

	private static void send(@NotNull PlayerServer player, @NotNull TextFormatting color, String soundPath, @NotNull String message, Object... args) {
		player.sendMessage(format(color, message, args));
		BetterWithRoles.LOGGER.info("Sent command feedback: [{}] to player: [username: {}, uuid: {}]", formatRaw(message, args), player.username, player.uuid);
		if (soundPath != null) {
			playSound(player, soundPath);
		}
	}

	public static @NotNull String format(@NotNull TextFormatting color, @NotNull String message, Object... args) {
		Object[] argStrings = new Object[args.length];
		for (int i = 0; i < args.length; i++) {
			String argColor = args[i] instanceof ColoredArg coloredArg
				? coloredArg.colorCode()
				: TextFormatting.LIGHT_GRAY.toString();
			argStrings[i] = "" + TextFormatting.GRAY + "[" + argColor + args[i] + TextFormatting.RESET + TextFormatting.GRAY + "]" + color;
		}
		return color + String.format(message, argStrings);
	}

	private static @NotNull String formatRaw(@NotNull String message, Object... args) {
		Object[] argStrings = new Object[args.length];
		for (int i = 0; i < args.length; i++) {
			argStrings[i] = "[" + args[i] + "]";
		}
		return String.format(message, argStrings);
	}

	public static void playSound(@NotNull PlayerServer player, @NotNull String soundPath) {
		player.playerNetServerHandler.sendPacket(
			new PacketPlaySoundDirect(
				SoundTypes.getSoundId(soundPath),
				SoundCategory.GUI_SOUNDS,
				player.x,
				player.y,
				player.z,
				1f,
				1f
			)
		);
	}
}
