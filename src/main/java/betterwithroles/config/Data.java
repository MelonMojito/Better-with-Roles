package betterwithroles.config;

import betterwithroles.BetterWithRoles;
import betterwithroles.Role;
import com.b100.utils.FileUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.player.PlayerListBox;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Data {

	public static Gson gson = new GsonBuilder()
		.registerTypeAdapter(Role.class, new RoleJsonAdapter())
		.setPrettyPrinting().create();

	private static final String configDir = FabricLoader.getInstance().getConfigDir() + "/" + BetterWithRoles.MOD_ID;

	/** Refreshes the tab list so role changes show up without a relog. No-op before the server exists. */
	private static void refreshPlayerList(){
		if(MinecraftServer.getInstance() != null){
			PlayerListBox.updateList();
		}
	}

	public static class Roles {

		public static final Map<String, Role> roleDataHashMap = new HashMap<>();
		private static final String roleDir = configDir + "/roles";

		public static Role create(String roleID){
			Role role = new Role(roleID);
			roleDataHashMap.put(roleID, role);
			save(roleID);
			return role;
		}
		public static void delete(String roleID){
			roleDataHashMap.remove(roleID);
			if(!new File(roleDir, roleID + ".json").delete()){
				BetterWithRoles.LOGGER.error("(IO ERROR) Could not delete file for role {}", roleID);
			}
			refreshPlayerList();
		}
		public static void reload(){
			roleDataHashMap.clear();
			File dir = new File(roleDir);
			dir.mkdirs();
			File[] files = dir.listFiles();
			if (files != null) {
				for (File child : files) {
					try {
						RoleJsonAdapter.fileName = child.getName().replace(".json", "");
						Role role = gson.fromJson(new JsonReader(new FileReader(child)), Role.class);
						roleDataHashMap.put(role.roleID, role);
					} catch (FileNotFoundException e) {
						BetterWithRoles.LOGGER.error("Could not find file {} while trying to reload roles!", child);
						continue;
					}
				}
			} else {
				BetterWithRoles.LOGGER.error("Role config dir does not exist!");
			}
			refreshPlayerList();
		}
		public static void save(String roleID){
			File file = FileUtils.createNewFile(new File(roleDir, roleID + ".json"));
			try (FileWriter writer = new FileWriter(file)) {
				gson.toJson(get(roleID), Role.class, writer);
				refreshPlayerList();
			} catch (IOException e) {
				BetterWithRoles.LOGGER.error("Role {} failed to save!", roleID);
			}
		}
		public static void saveAll(){
			for(Role role : roleDataHashMap.values()){
				role.save();
			}
		}
		public static Role get(String roleID){
			return roleDataHashMap.get(roleID);
		}

		public static Role getOrCreate(String roleID) {
			if(!roleDataHashMap.containsKey(roleID)){
				create(roleID);
			}
			return get(roleID);
		}
	}

	public static class MainConfig {
		public static Config config = new Config();

		public static void save(){
			File file = FileUtils.createNewFile(new File(configDir, "config.json"));
			try (FileWriter writer = new FileWriter(file)) {
				gson.toJson(config, Config.class, writer);
				refreshPlayerList();
			} catch (IOException e) {
				BetterWithRoles.LOGGER.error("Config failed to save!");
			}
		}
		public static void reload(){
			File configFile = new File(configDir, "config.json");
			if(!configFile.exists()){
				save();
				return;
			}
			try {
				Config loaded = gson.fromJson(new JsonReader(new FileReader(configFile)), Config.class);
				if(loaded != null){
					config = loaded;
				}
			} catch (FileNotFoundException e) {
				BetterWithRoles.LOGGER.error("Could not reload Config!");
			}
		}
	}
}
