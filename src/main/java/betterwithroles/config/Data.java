package betterwithroles.config;

import betterwithroles.BetterWithRoles;
import betterwithroles.Role;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import melib.config.FileStore;
import melib.config.JsonFile;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.player.PlayerListBox;

import java.io.File;
import java.util.Collection;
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

		private static final FileStore<String, Role> STORE =
			FileStore.byName(new File(configDir, "roles"), gson, Role.class, Role::new, role -> role.roleID)
				//the adapter needs the file name to recover the roleID of pre-versioned role files
				.beforeLoad(fileName -> RoleJsonAdapter.fileName = fileName)
				.afterChange(Data::refreshPlayerList);

		public static Role get(String roleID){
			return STORE.get(roleID);
		}
		public static Role getOrCreate(String roleID){
			return STORE.getOrCreate(roleID);
		}
		public static Role create(String roleID){
			return STORE.create(roleID);
		}
		public static void save(String roleID){
			STORE.save(roleID);
		}
		public static void saveAll(){
			STORE.saveAll();
		}
		public static void delete(String roleID){
			STORE.delete(roleID);
		}
		public static void reload(){
			STORE.reload();
		}
		public static boolean contains(String roleID){
			return STORE.contains(roleID);
		}
		public static Collection<Role> values(){
			return STORE.values();
		}
		public static Map<String, Role> map(){
			return STORE.map();
		}
		public static boolean isEmpty(){
			return STORE.isEmpty();
		}
		public static int size(){
			return STORE.size();
		}
	}

	public static class MainConfig {

		private static final JsonFile<Config> FILE =
			new JsonFile<>(new File(configDir, "config.json"), gson, Config.class, Config::new);

		public static Config config(){
			return FILE.get();
		}
		public static void save(){
			FILE.save();
			refreshPlayerList();
		}
		public static void reload(){
			FILE.reload();
		}
	}
}
