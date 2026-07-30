package betterwithroles.command;

import betterwithroles.Role;
import betterwithroles.RoleBuilder;
import betterwithroles.config.Data;
import betterwithroles.util.Feedback;
import betterwithroles.util.RoleUtil;
import com.mojang.brigadier.Command;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.util.collection.Pair;
import net.minecraft.server.entity.player.PlayerServer;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@SuppressWarnings("SameReturnValue")
public class CommandLogicRole {

	public static int roleReload(PlayerServer sender) {
		Data.Roles.reload();
		Feedback.success(sender, "Reloaded %s Role(s)!", Data.Roles.roleDataHashMap.size());
		Data.MainConfig.reload();
		Feedback.success(sender, "Reloaded Config!");
		return Command.SINGLE_SUCCESS;
	}

	public static int roleList(PlayerServer sender) {
		if (Data.Roles.roleDataHashMap.isEmpty()) {
			sender.sendMessage(TextFormatting.GRAY + "< " + TextFormatting.LIGHT_GRAY + "Roles: " + TextFormatting.GRAY + " >");
			sender.sendMessage(TextFormatting.GRAY + "  -No Roles Created-");
			return Command.SINGLE_SUCCESS;
		}
		sender.sendMessage(TextFormatting.GRAY + "< " + TextFormatting.LIGHT_GRAY + "Roles: " + TextFormatting.GRAY + " >");
		for (Role role : Data.Roles.roleDataHashMap.values()) {
			sender.sendMessage(TextFormatting.GRAY + "  > " + TextFormatting.LIGHT_GRAY + "Role ID: " + TextFormatting.GRAY + "[" + TextFormatting.LIGHT_GRAY + role.roleID + TextFormatting.GRAY + "]" + TextFormatting.LIGHT_GRAY + " - Priority: " + TextFormatting.GRAY + "[" + TextFormatting.LIGHT_GRAY + role.priority + TextFormatting.GRAY + "]");
			sender.sendMessage(TextFormatting.GRAY + "    > " + RoleBuilder.buildRoleDisplay(role)
				+ RoleBuilder.buildRoleUsername(role, sender.getDisplayName())
				+ RoleBuilder.buildRoleTextFormat(role) + "text"
			);
		}
		sender.sendMessage(TextFormatting.GRAY + "<>");
		return Command.SINGLE_SUCCESS;
	}

	public static int roleRevoke(PlayerServer sender, @NotNull Player target, @NotNull Role role){

		if (role.playersGrantedRole.contains(target.uuid)) {
			role.playersGrantedRole.remove(target.uuid);
			role.save();
			Feedback.destructive(sender, "Revoked Role %s from Player %s", role.roleID, target.getDisplayName());
		} else {
			Feedback.error(sender, "Failed to Revoke Role %s from Player %s", role.roleID, target.getDisplayName());
			Feedback.error(sender, "(Player does not have Role!)");
		}

		return Command.SINGLE_SUCCESS;
	}

	public static void roleGrant(PlayerServer sender, String targetUsername, Role role) {
		Pair<UUID, String> profile;
		try {
			profile = RoleUtil.getProfileFromUsername(targetUsername);
		} catch (NullPointerException e) {
			Feedback.error(sender, "Failed to Grant Role %s to Player %s (Player Does not Exist)", role.roleID, targetUsername);
			return;
		}

		String targetUsernameOrDisplayName = profile.getRight();
		UUID targetUUID = profile.getLeft();

		if (!role.playersGrantedRole.contains(targetUUID)) {
			role.playersGrantedRole.add(targetUUID);
			role.save();
			Feedback.success(sender, "Granted Role %s to Player %s", role.roleID, targetUsernameOrDisplayName);
		} else {
			Feedback.error(sender, "Failed to Grant Role %s to Player %s", role.roleID, targetUsernameOrDisplayName);
			Feedback.error(sender, "(Player already has Role!)");
		}
	}

	public static int roleGrant(PlayerServer sender, @NotNull Player target, @NotNull Role role){
		if (!role.playersGrantedRole.contains(target.uuid)){
			role.playersGrantedRole.add(target.uuid);
			role.save();
			Feedback.success(sender, "Granted Role %s to Player %s", role.roleID, target.getDisplayName());
		} else {
			Feedback.error(sender, "Failed to Grant Role %s to Player %s", role.roleID, target.getDisplayName());
			Feedback.error(sender, "(Player already has Role!)");
			return 0;
		}
		return Command.SINGLE_SUCCESS;
	}

	public static int roleCreate(PlayerServer sender, String roleID, int rolePriority) {
		if (Data.Roles.roleDataHashMap.containsKey(roleID)) {
			Feedback.error(sender, "Failed to Create Role with RoleID %s (Role Already Exists)", roleID);
			return Command.SINGLE_SUCCESS;
		}
		Role role = Data.Roles.create(roleID);
		role.displayName = roleID;
		role.priority = rolePriority;
		role.save();
		Feedback.success(sender, "Created Role %s with Priority %s", role.roleID, role.priority);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleDelete(PlayerServer sender, @NotNull Role role) {
		Feedback.destructive(sender, "Deleted Role %s", role.roleID);
		role.delete();
		return Command.SINGLE_SUCCESS;
	}

	public static int roleSetDefaultroleROLEID(PlayerServer sender, @NotNull Role role) {
		Data.MainConfig.config.defaultRole = role.roleID;
		Data.MainConfig.save();
		Feedback.success(sender, "Set Default Role to %s", role.roleID);
		return Command.SINGLE_SUCCESS;

	}

	public static int roleSetDefaultroleNone(PlayerServer sender) {
		Data.MainConfig.config.defaultRole = null;
		Data.MainConfig.save();
		Feedback.destructive(sender, "Removed Default Role");
		return Command.SINGLE_SUCCESS;
	}

	public static int roleSetDisplaymodeSingle(PlayerServer sender) {
		Data.MainConfig.config.displayMode = "single";
		Data.MainConfig.save();
		Feedback.success(sender, "Set Display Mode to %s", "single");
		return Command.SINGLE_SUCCESS;
	}

	public static int roleSetDisplaymodeMulti(PlayerServer sender) {
		Data.MainConfig.config.displayMode = "multi";
		Data.MainConfig.save();
		Feedback.success(sender, "Set Display Mode to %s", "multi");
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditPriority(PlayerServer sender, @NotNull Role role, int priorityValue){
		role.priority = priorityValue;
		role.save();
		Feedback.success(sender, "Set Priority for Role %s to %s", role.roleID, priorityValue);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayName(PlayerServer sender, @NotNull Role role, String displayName) {
		Feedback.success(sender, "Set Display Name for Role %s to %s", role.roleID, displayName);
		role.displayName = displayName;
		role.save();
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayColorCOLOR(PlayerServer sender, @NotNull Role role, String color) {
		role.displayColor = color;
		role.save();
		Feedback.success(sender, "Set Display Color for Role %s to %s", role.roleID, Feedback.colored(color, color));
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayColorHEX(PlayerServer sender, @NotNull Role role, String hex) {
		role.displayColor = hex;
		role.save();
		Feedback.success(sender, "Set Display Color for Role %s to %s", role.roleID, Feedback.colored("#" + hex, hex));
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayUnderline(PlayerServer sender, @NotNull Role role, boolean value) {
		role.isDisplayUnderlined = value;
		role.save();
		Feedback.success(sender, "Set Display Underline for Role %s to %s", role.roleID, value);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayBold(PlayerServer sender, @NotNull Role role, boolean value) {
		role.isDisplayBold = value;
		role.save();
		Feedback.success(sender, "Set Display Bold for Role %s to %s", role.roleID, value);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayItalics(PlayerServer sender, @NotNull Role role, boolean value) {
		role.isDisplayItalics = value;
		role.save();
		Feedback.success(sender, "Set Display Italics for Role %s to %s", role.roleID, value);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayBorderColorCOLOR(PlayerServer sender, @NotNull Role role, String color) {
		role.displayBorderColor = color;
		role.save();
		Feedback.success(sender, "Set Display Border Color for Role %s to %s", role.roleID, Feedback.colored(color, color));
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayBorderColorHEX(PlayerServer sender, @NotNull Role role, String hex) {
		role.displayBorderColor = hex;
		role.save();
		Feedback.success(sender, "Set Display Border Color for Role %s to %s", role.roleID, Feedback.colored("#" + hex, hex));
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayBorderStyleNone(PlayerServer sender, @NotNull Role role) {
		role.isDisplayBorderBracket = false;
		role.isDisplayBorderNone = true;
		role.isDisplayBorderCaret = false;
		role.isDisplayBorderCurly = false;
		role.isDisplayBorderCustom = false;
		role.save();
		Feedback.success(sender, "Set Display Border to %s for Role %s", "None", role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayBorderStyleBracket(PlayerServer sender, @NotNull Role role) {
		role.isDisplayBorderBracket = true;
		role.isDisplayBorderNone = false;
		role.isDisplayBorderCaret = false;
		role.isDisplayBorderCurly = false;
		role.isDisplayBorderCustom = false;
		role.save();
		Feedback.success(sender, "Set Display Border to %s for Role %s", "Bracket", role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayBorderStyleCurly(PlayerServer sender, @NotNull Role role) {
		role.isDisplayBorderBracket = false;
		role.isDisplayBorderNone = false;
		role.isDisplayBorderCaret = false;
		role.isDisplayBorderCurly = true;
		role.isDisplayBorderCustom = false;
		role.save();
		Feedback.success(sender, "Set Display Border to %s for Role %s", "Curly", role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayBorderStyleCaret(PlayerServer sender, @NotNull Role role) {
		role.isDisplayBorderBracket = false;
		role.isDisplayBorderNone = false;
		role.isDisplayBorderCaret = true;
		role.isDisplayBorderCurly = false;
		role.isDisplayBorderCustom = false;
		role.save();
		Feedback.success(sender, "Set Display Border to %s for Role %s", "Caret", role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayBorderStyleCustomPrefix(PlayerServer sender, @NotNull Role role, String customAffix) {
		role.isDisplayBorderBracket = false;
		role.isDisplayBorderNone = false;
		role.isDisplayBorderCaret = false;
		role.isDisplayBorderCurly = false;
		role.isDisplayBorderCustom = true;
		role.customDisplayBorderPrefix = customAffix;
		role.save();
		Feedback.success(sender, "Set Display Border Prefix to %s for Role %s", customAffix, role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditDisplayBorderStyleCustomSuffix(PlayerServer sender, @NotNull Role role, String customAffix) {
		role.isDisplayBorderBracket = false;
		role.isDisplayBorderNone = false;
		role.isDisplayBorderCaret = false;
		role.isDisplayBorderCurly = false;
		role.isDisplayBorderCustom = true;
		role.customDisplayBorderSuffix = customAffix;
		role.save();
		Feedback.success(sender, "Set Display Border Suffix to %s for Role %s", customAffix, role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditUsernameBorderColorCOLOR(PlayerServer sender, @NotNull Role role, String color) {
		role.usernameBorderColor = color;
		role.save();
		Feedback.success(sender, "Set Username Border Color for Role %s to %s", role.roleID, Feedback.colored(color, color));
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditUsernameBorderColorHEX(PlayerServer sender, @NotNull Role role, String hex) {
		role.usernameBorderColor = hex;
		role.save();
		Feedback.success(sender, "Set Username Border Color for Role %s to %s", role.roleID, Feedback.colored("#" + hex, hex));
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditUsernameBorderStyleNone(PlayerServer sender, @NotNull Role role) {
		role.isUsernameBorderBracket = false;
		role.isUsernameBorderNone = true;
		role.isUsernameBorderCaret = false;
		role.isUsernameBorderCurly = false;
		role.isUsernameBorderCustom = false;
		role.save();
		Feedback.success(sender, "Set Username Border to %s for Role %s", "None", role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditUsernameBorderStyleBracket(PlayerServer sender, @NotNull Role role) {
		role.isUsernameBorderBracket = true;
		role.isUsernameBorderNone = false;
		role.isUsernameBorderCaret = false;
		role.isUsernameBorderCurly = false;
		role.isUsernameBorderCustom = false;
		role.save();
		Feedback.success(sender, "Set Username Border to %s for Role %s", "Bracket", role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditUsernameBorderStyleCurly(PlayerServer sender, @NotNull Role role) {
		role.isUsernameBorderBracket = false;
		role.isUsernameBorderNone = false;
		role.isUsernameBorderCaret = false;
		role.isUsernameBorderCurly = true;
		role.isUsernameBorderCustom = false;
		role.save();
		Feedback.success(sender, "Set Username Border to %s for Role %s", "Curly", role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditUsernameBorderStyleCaret(PlayerServer sender, @NotNull Role role) {
		role.isUsernameBorderBracket = false;
		role.isUsernameBorderNone = false;
		role.isUsernameBorderCaret = true;
		role.isUsernameBorderCurly = false;
		role.isUsernameBorderCustom = false;
		role.save();
		Feedback.success(sender, "Set Username Border to %s for Role %s", "Caret", role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditUsernameBorderStyleCustomPrefix(PlayerServer sender, @NotNull Role role, String customAffix) {
		role.isUsernameBorderBracket = false;
		role.isUsernameBorderNone = false;
		role.isUsernameBorderCaret = false;
		role.isUsernameBorderCurly = false;
		role.isUsernameBorderCustom = true;
		role.customUsernameBorderPrefix = customAffix;
		role.save();
		Feedback.success(sender, "Set Username Border Prefix to %s for Role %s", customAffix, role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditUsernameBorderStyleCustomSuffix(PlayerServer sender, @NotNull Role role, String customAffix) {
		role.isUsernameBorderBracket = false;
		role.isUsernameBorderNone = false;
		role.isUsernameBorderCaret = false;
		role.isUsernameBorderCurly = false;
		role.isUsernameBorderCustom = true;
		role.customUsernameBorderSuffix = customAffix;
		role.save();
		Feedback.success(sender, "Set Username Border Suffix to %s for Role %s", customAffix, role.roleID);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditTextColorCOLOR(PlayerServer sender, @NotNull Role role, String color) {
		role.textColor = color;
		role.save();
		Feedback.success(sender, "Set Text Color for Role %s to %s", role.roleID, Feedback.colored(color, color));
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditTextColorHEX(PlayerServer sender, @NotNull Role role, String hex) {
		role.textColor = hex;
		role.save();
		Feedback.success(sender, "Set Text Color for Role %s to %s", role.roleID, Feedback.colored("#" + hex, hex));
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditTextUnderline(PlayerServer sender, @NotNull Role role, boolean value) {
		role.isTextUnderlined = value;
		role.save();
		Feedback.success(sender, "Set Text Underline for Role %s to %s", role.roleID, value);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditTextBold(PlayerServer sender, @NotNull Role role, boolean value) {
		role.isTextBold = value;
		role.save();
		Feedback.success(sender, "Set Text Bold for Role %s to %s", role.roleID, value);
		return Command.SINGLE_SUCCESS;
	}

	public static int roleEditTextItalics(PlayerServer sender, @NotNull Role role, boolean value) {
		role.isTextItalics = value;
		role.save();
		Feedback.success(sender, "Set Text Italics for Role %s to %s", role.roleID, value);
		return Command.SINGLE_SUCCESS;
	}
}
