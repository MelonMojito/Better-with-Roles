package betterwithroles.config;

public class Config {

	//roleID of the role every player gets shown, or null for none
	public String defaultRole = null;

	//"multi" shows every granted role, "single" shows only the highest priority one
	public String displayMode = "multi";
}
