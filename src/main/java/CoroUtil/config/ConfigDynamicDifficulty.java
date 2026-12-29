package CoroUtil.config;

import java.util.Arrays;

import CoroUtil.DimensionChunkCache;
import modconfig.ConfigComment;
import modconfig.IConfigCategory;

public class ConfigDynamicDifficulty implements IConfigCategory {

	@ConfigComment("Собирать данные по чанкам для расчётов сложности; отключите при проблемах со стабильностью сервера, связанных с CoroUtil")
	public static boolean trackChunkData = true;
	
	@ConfigComment("За сколько игровых тиков конкретный игрок достигает максимальной сложности (50 часов)")
	public static int difficulty_MaxTicksOnServer = 20*60*60*50;
	
	@ConfigComment("За сколько игровых тиков конкретный чанк достигает максимальной сложности (50 часов)")
	public static int difficulty_MaxTicksInChunk = 20*60*60*50;
	//public static int difficulty_MaxInventoryRating = 60;
	
	@ConfigComment("Расстояние от спауна, на котором достигается максимальная сложность этой настройки")
	public static int difficulty_DistFromSpawnMax = 5000;
	/*@ConfigComment("How fast it increases difficulty to max distance")
	public static double difficulty_ScaleRate = 1D;*/
	
	public static int difficulty_BestDPSRadius = 4;
	
	public static int difficulty_BestVanillaDPS = 20;
	
	public static double difficulty_MaxDPSLoggable = 500;
	
	public static double difficulty_MaxDPSRatingAllowed = 5;
	
	public static double weightPosOccupy = 1D;
	public static double weightPlayerEquipment = 1.5D;
	public static double weightPlayerServerTime = 1D;
	public static double weightDPS = 1.5D;
	public static double weightHealth = 1D;
	public static double weightDistFromSpawn = 1D;
	
	@ConfigComment("-1 = без ограничения")
	public static double difficulty_Max = -1;
	
	public static boolean difficulty_InfernalMobsOverride = false;
	
	@ConfigComment("Какой уровень сложности считается 100% шансом")
	public static double difficulty_Infernal_Elite_Max = 5F;
	@ConfigComment("Какой уровень сложности считается 100% шансом")
	public static double difficulty_Infernal_Ultra_Max = 5F;
	@ConfigComment("Какой уровень сложности считается 100% шансом")
	public static double difficulty_Infernal_Infernal_Max = 5F;
	
	public static double difficulty_Infernal_Elite_ScaleRate = 1F;
	public static double difficulty_Infernal_Ultra_ScaleRate = 1F;
	public static double difficulty_Infernal_Infernal_ScaleRate = 1F;
	
	@Override
	public String getConfigFileName() {
		return "CoroUtil_DynamicDifficulty";
	}

	@Override
	public String getCategory() {
		return "CoroUtil_DynamicDifficulty";
	}

	@Override
	public void hookUpdatedValues() {
		
	}

}
