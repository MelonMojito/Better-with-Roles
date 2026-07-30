package betterwithroles;

import betterwithroles.config.Data;
import betterwithroles.util.RoleUtil;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.command.TextFormatting;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class RoleBuilder {

	/**
	 * Roles granted to a player, ordered for display: lowest priority number (the most
	 * important role) renders last, closest to the username.
	 */
	public static List<Role> grantedRoles(UUID playerUUID) {
		List<Role> granted = new ArrayList<>();
		for (Role role : Data.Roles.roleDataHashMap.values()) {
			if (role.playersGrantedRole.contains(playerUUID)) {
				granted.add(role);
			}
		}
		granted.sort(Comparator.comparingInt((Role role) -> role.priority).reversed());
		return granted;
	}

	public static @Nullable Role highestPriorityRole(UUID playerUUID) {
		Role highest = null;
		for (Role role : grantedRoles(playerUUID)) {
			if (highest == null || role.priority < highest.priority) {
				highest = role;
			}
		}
		return highest;
	}

	public static @Nullable Role defaultRole() {
		return Data.Roles.roleDataHashMap.get(Data.MainConfig.config.defaultRole);
	}

	public static String buildRoleDisplay(Role role){
		String roleDisplay = "";

		String borderColor = RoleUtil.getCodeOrHex(role.displayBorderColor);
		String roleColor = RoleUtil.getCodeOrHex(role.displayColor);

		if(role.isDisplayUnderlined){
			roleDisplay = roleDisplay + TextFormatting.UNDERLINE.toString();
		}
		if(role.isDisplayBold){
			roleDisplay = roleDisplay + TextFormatting.BOLD.toString();
		}
		if(role.isDisplayItalics){
			roleDisplay = roleDisplay + TextFormatting.ITALIC.toString();
		}

		roleDisplay = roleColor + roleDisplay + role.displayName;

		if(role.isDisplayBorderCustom){
			roleDisplay = borderColor + role.customDisplayBorderPrefix + TextFormatting.RESET + roleDisplay + TextFormatting.RESET + borderColor + role.customDisplayBorderSuffix + " ";
		} else if (role.isDisplayBorderBracket) {
			roleDisplay = borderColor + "[" + TextFormatting.RESET + roleDisplay + TextFormatting.RESET + borderColor + "] ";
		} else if (role.isDisplayBorderNone) {
			roleDisplay = roleDisplay + TextFormatting.RESET + " ";
		} else if (role.isDisplayBorderCaret) {
			roleDisplay = borderColor + "<" + TextFormatting.RESET + roleDisplay + TextFormatting.RESET + borderColor + "> ";
		} else if (role.isDisplayBorderCurly) {
			roleDisplay = borderColor + "{" + TextFormatting.RESET + roleDisplay + TextFormatting.RESET + borderColor + "} ";
		}

		roleDisplay = TextFormatting.RESET + roleDisplay + TextFormatting.RESET;

		return roleDisplay;
	}

	public static String buildRoleUsername(Role role, String username){
		String roleUsername = "";

		String borderColor = RoleUtil.getCodeOrHex(role.usernameBorderColor);
		String roleColor = RoleUtil.getCodeOrHex(role.usernameColor);

		if(role.isUsernameUnderlined){
			roleUsername = roleUsername + TextFormatting.UNDERLINE.toString();
		}
		if(role.isUsernameBold){
			roleUsername = roleUsername + TextFormatting.BOLD.toString();
		}
		if(role.isUsernameItalics){
			roleUsername = roleUsername + TextFormatting.ITALIC.toString();
		}

		roleUsername = roleColor + roleUsername + username;

		if(role.isUsernameBorderCustom){
			roleUsername = borderColor + role.customUsernameBorderPrefix + TextFormatting.RESET + roleUsername + TextFormatting.RESET + borderColor + role.customUsernameBorderSuffix + " ";
		} else if (role.isUsernameBorderBracket) {
			roleUsername = borderColor + "[" + TextFormatting.RESET + roleUsername + TextFormatting.RESET + borderColor + "] ";
		} else if (role.isUsernameBorderNone) {
			roleUsername = roleUsername + TextFormatting.RESET + " ";
		} else if (role.isUsernameBorderCaret) {
			roleUsername = borderColor + "<" + TextFormatting.RESET + roleUsername + TextFormatting.RESET + borderColor + "> ";
		} else if (role.isUsernameBorderCurly) {
			roleUsername = borderColor + "{" + TextFormatting.RESET + roleUsername + TextFormatting.RESET + borderColor + "} ";
		}

		roleUsername = TextFormatting.RESET + roleUsername + TextFormatting.RESET;

		return roleUsername;
	}

	public static String buildRoleTextFormat(Role role){
		String roleTextFormat = "";

		String color = RoleUtil.getCodeOrHex(role.textColor);

		if(role.isTextUnderlined){
			roleTextFormat = roleTextFormat + TextFormatting.UNDERLINE.toString();
		}
		if(role.isTextBold){
			roleTextFormat = roleTextFormat + TextFormatting.BOLD.toString();
		}
		if(role.isTextItalics){
			roleTextFormat = roleTextFormat + TextFormatting.ITALIC.toString();
		}

		roleTextFormat = color + roleTextFormat;

		roleTextFormat = TextFormatting.RESET + roleTextFormat;

		return roleTextFormat;
	}

	/**
	 * Every role tag shown in front of a player's name, honouring the single/multi display mode.
	 */
	public static String buildPlayerRoleDisplay(Player player) {
		Role defaultRole = defaultRole();
		String defaultRoleDisplay = defaultRole != null ? buildRoleDisplay(defaultRole) : null;

		List<Role> granted = grantedRoles(player.uuid);

		if(!granted.isEmpty()){
			if (Data.MainConfig.config.displayMode.equals("single")) {
				Role highest = highestPriorityRole(player.uuid);
				return highest != null ? buildRoleDisplay(highest) : "";
			}

			StringBuilder roleDisplays = new StringBuilder();
			for (Role role : granted) {
				roleDisplays.append(buildRoleDisplay(role));
			}
			if(defaultRoleDisplay != null) {
				return defaultRoleDisplay + roleDisplays;
			}
			return roleDisplays.toString();
		} else if(defaultRoleDisplay != null){
			return defaultRoleDisplay;
		}
		return "";
    }
}
