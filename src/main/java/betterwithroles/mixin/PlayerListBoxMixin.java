package betterwithroles.mixin;

import betterwithroles.RoleBuilder;
import net.minecraft.core.net.packet.PacketPlayerList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.player.PlayerListBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = PlayerListBox.class, remap = false)
public class PlayerListBoxMixin {

	/**
	 * @author MelonMojito
	 * @reason adding Roles to PlayerList
	 */
	@Overwrite
	public static void updateList() {
		MinecraftServer server = MinecraftServer.getInstance();
		int playerCount = server.playerList.playerEntities.size();
		String[] players = new String[playerCount];
		String[] scores = new String[playerCount];
		for (int i = 0; i < playerCount; ++i) {
			PlayerServer player = server.playerList.playerEntities.get(i);
			players[i] = RoleBuilder.buildPlayerRoleDisplay(player) + player.getDisplayName();
			//PacketPlayerList reads entries with a 256 char cap; a longer entry kicks everyone
			if (players[i].length() > 256) {
				players[i] = players[i].substring(0, 256);
			}
			scores[i] = String.valueOf(player.getScore());
		}
		server.playerList.sendPacketToAllPlayers(new PacketPlayerList(playerCount, players, scores));
	}
}
