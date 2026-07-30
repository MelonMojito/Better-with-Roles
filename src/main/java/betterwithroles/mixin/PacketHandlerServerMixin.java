package betterwithroles.mixin;

import betterwithroles.BetterWithRoles;
import betterwithroles.Role;
import betterwithroles.RoleBuilder;
import betterwithroles.config.Data;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.net.packet.PacketMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = PacketHandlerServer.class, remap = false)
public abstract class PacketHandlerServerMixin {
	@Shadow
	private PlayerServer playerEntity;

	@Shadow
	private MinecraftServer mcServer;

	@Inject(at = @At(shift = At.Shift.AFTER, value = "INVOKE", target = "Lnet/minecraft/core/net/ChatEmotes;process(Ljava/lang/String;)Ljava/lang/String;"), method = "handleMessage", cancellable = true)
	public void handleMessage(PacketMessage packet, CallbackInfo ci, @Local String message) {

		String formatted;
		try {
			formatted = buildChatMessage(message);
		} catch (Exception e) {
			//never take the player's connection down over a role display; fall through to vanilla chat
			BetterWithRoles.LOGGER.error("Failed to apply role formatting to a chat message", e);
			return;
		}
		if (formatted == null) return;

		BetterWithRoles.LOGGER.info(formatted);
		this.mcServer.playerList.sendEncryptedChatToAllPlayers(formatted);
		ci.cancel();
	}

	@Nullable
	private String buildChatMessage(String message) {
		Role defaultRole = RoleBuilder.defaultRole();
		String defaultRoleDisplay = defaultRole != null ? RoleBuilder.buildRoleDisplay(defaultRole) : null;

		String displayName = this.playerEntity.getDisplayName();
		List<Role> granted = RoleBuilder.grantedRoles(this.playerEntity.uuid);

		//username and text style come from the player's highest priority role
		String roleUsername = "" + TextFormatting.RESET + TextFormatting.WHITE + "<" + displayName + TextFormatting.RESET + "> ";
		String roleTextFormatting = "" + TextFormatting.WHITE;
		Role highest = RoleBuilder.highestPriorityRole(this.playerEntity.uuid);
		if (highest != null) {
			roleUsername = RoleBuilder.buildRoleUsername(highest, displayName);
			roleTextFormatting = RoleBuilder.buildRoleTextFormat(highest);
		}

		if (!granted.isEmpty()) {
			if (Data.MainConfig.config().displayMode.equals("multi")) {
				StringBuilder roleDisplays = new StringBuilder();
				for (Role role : granted) {
					roleDisplays.append(RoleBuilder.buildRoleDisplay(role));
				}
				if (defaultRoleDisplay != null) {
					return defaultRoleDisplay + roleDisplays + roleUsername + roleTextFormatting + message;
				}
				return roleDisplays + roleUsername + roleTextFormatting + message;
			} else if (Data.MainConfig.config().displayMode.equals("single")) {
				return RoleBuilder.buildRoleDisplay(highest) + roleUsername + roleTextFormatting + message;
			}
			//unrecognised display mode: leave the message to vanilla
			return null;
		}

		if (defaultRoleDisplay != null) {
			return defaultRoleDisplay
				+ RoleBuilder.buildRoleUsername(defaultRole, displayName)
				+ RoleBuilder.buildRoleTextFormat(defaultRole)
				+ message;
		}
		return roleUsername + message;
	}
}
