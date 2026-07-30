package betterwithroles.util;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.collection.Pair;
import net.minecraft.core.util.helper.UUIDHelper;
import net.minecraft.server.MinecraftServer;

import java.util.HashMap;
import java.util.UUID;

public class RoleUtil {

	public static final HashMap<String, String> colorSectionMap = new HashMap<>();
	static{
		colorSectionMap.put("purple", "§a");
		colorSectionMap.put("blue", "§b");
		colorSectionMap.put("brown", "§c");
		colorSectionMap.put("green", "§d");
		colorSectionMap.put("red", "§e");
		colorSectionMap.put("black", "§f");
		colorSectionMap.put("orange", "§1");
		colorSectionMap.put("magenta", "§2");
		colorSectionMap.put("light_blue", "§3");
		colorSectionMap.put("yellow", "§4");
		colorSectionMap.put("lime", "§5");
		colorSectionMap.put("pink", "§6");
		colorSectionMap.put("grey", "§7");
		colorSectionMap.put("gray", "§7");
		colorSectionMap.put("light_grey", "§8");
		colorSectionMap.put("light_gray", "§8");
		colorSectionMap.put("cyan", "§9");
		colorSectionMap.put("white", "§0");
	}

	/** A named colour maps to its section code; anything else is treated as a hex colour. */
	public static String getCodeOrHex(String string){
		string = string.toLowerCase();
		if (colorSectionMap.containsKey(string)){
			string = colorSectionMap.get(string);
		} else{
			string = "§<" + string + ">";
		}
		return string;
	}

	public static String breakDownHex(String dirtyHex){
		StringBuilder hex = new StringBuilder();
		for (int i = 0; i < dirtyHex.length(); i++){
			char c = dirtyHex.charAt(i);
			if(Character.isDigit(c) || Character.isLetter(c)){
				hex.append(c);
			}
		}
		return String.valueOf(hex);
	}

	public static Pair<UUID, String> getProfileFromUsername(String username) throws NullPointerException {
		UUID uuid;
		String usernameOrDisplayName;

		Player target = MinecraftServer.getInstance().playerList.getPlayerEntity(username);

		if(target != null){
			uuid = target.uuid;
			usernameOrDisplayName = target.getDisplayName();
		} else {
			uuid = UUIDHelper.getUUIDFromName(username);
			if(uuid == null){
				throw new NullPointerException();
			}
			usernameOrDisplayName = username;
		}
		return Pair.of(uuid, usernameOrDisplayName);
	}
}
