package weather2.config;

import java.io.File;

import weather2.Weather;
import weather2.util.WeatherUtil;
import weather2.util.WeatherUtilConfig;

import modconfig.ConfigComment;
import modconfig.IConfigCategory;


public class ConfigMisc implements IConfigCategory {

	//cleanup once GUI plan takes form
	
	//misc
	public static boolean Misc_proxyRenderOverrideEnabled = true;
	//public static boolean Misc_takeControlOfGlobalRain = true;
	public static boolean Misc_windOn = true;
	public static int Misc_simBoxRadiusCutoff = 1024;
	public static int Misc_simBoxRadiusSpawn = 1024;
	public static boolean Misc_ForceVanillaCloudsOff = true;
	public static int Misc_AutoDataSaveIntervalInTicks = 20*60*30;
	public static boolean consoleDebug = false;
	
	//Weather
	@ConfigComment("Если включено, сервер применяет ванильные правила погоды, а weather2 создаёт штормы только когда на сервере включён дождь")
	public static boolean overcastMode = false;
	@ConfigComment("Используется, если overcastMode выключен: 1 = зафиксировать погоду включённой, 0 = зафиксировать выключенной, -1 = не фиксировать, пусть сервер делает что хочет")
	public static int lockServerWeatherMode = 0; //is only used if overcastMode is off
	public static boolean preventServerThunderstorms = true;
	
	//Server tick rates
	@ConfigComment("Как часто в тиках клиенты проверяют состояние погоды на сервере")
	public static int tickerRateSyncWeatherCheckVanilla = 400;
	@ConfigComment("Как часто в тиках синхронизируются данные слабых штормов между сервером и клиентами. Для выделенных серверов может стоит увеличить.")
	public static int tickerRateSyncWeatherLowWind = 40;
	@ConfigComment("Как часто в тиках синхронизируются данные сильных штормов между сервером и клиентами. Для выделенных серверов может стоит увеличить.")
	public static int tickerRateSyncWeatherHighWind = 2;
	@ConfigComment("Как часто в тиках синхронизируются данные вулканов между сервером и клиентами.")
	public static int tickerRateSyncVolcanos = 40;
	@ConfigComment("Как часто в тиках синхронизируются данные ветра и прочие IMC-данные между сервером и клиентами.")
	public static int tickerRateSyncWindAndIMC = 60;
	@ConfigComment("Как часто в тиках запускаются проверки спауна/удаления штормов. ИЗМЕНЕНИЕ ЭТОГО ЗНАЧЕНИЯ ИЗМЕНИТ ЧАСТОТУ ШТОРМОВ ВО СТОЛЬКО ЖЕ РАЗ: например, удвоение сделает штормы вдвое реже (но и 'мёртвые' штормы будут удаляться вдвое дольше).")
	public static int tickerRateSyncStormSpawnOrRemoveChecks = 20;
	
	//tornado
	@ConfigComment("Хватать ли игрока вихрем")
	public static boolean Storm_Tornado_grabPlayer = true;
	@ConfigComment("Герметичные укрытия (стены/крыша, включая стекло) между сущностью и воронкой торнадо блокируют тягу: находящихся внутри не засасывает сквозь твёрдые блоки")
	public static boolean Storm_Tornado_ShelterProtectsFromPull = true;
	@ConfigComment("Запретить захват сущностей, кроме игроков")
	public static boolean Storm_Tornado_grabPlayersOnly = false;
	@ConfigComment("Захватывать выброшенные предметы (EntityItem); переопределяется настройкой только-игроков и чёрным списком")
	public static boolean Storm_Tornado_grabItems = false;
	@ConfigComment("Отрывать ли блоки от земли по заданным условиям. По умолчанию ВЫКЛ: торнадо не повреждают и не захватывают блоки; включите (true), чтобы вернуть разрушение блоков")
	public static boolean Storm_Tornado_grabBlocks = false;
	@ConfigComment("Где торнадо проходит по поверхности, блоки травы превращаются в землю (как трава под овцами), а не отрываются")
	public static boolean Storm_Tornado_TurnGrassToDirt = true;
	@ConfigComment("Торнадо отрывает и раскидывает ТОЛЬКО названные владельцем растения: minecraft:tallgrass:1, yellow_flower, red_flower:0, brown_mushroom, web, BiomesOPlenty:foliage:1/10, lilyBop:0/2, flowers:0/4, harvestcraft:herbgarden:0, berrygarden:0; ландшафт защищает настройка grabBlocks")
	public static boolean Storm_Tornado_ScatterPlants = true;
	@ConfigComment("Захватывать блоки по тому, насколько хорошо их добывает алмазный топор, то есть в основном деревянные")
	public static boolean Storm_Tornado_GrabCond_StrengthGrabbing = true;
	@ConfigComment("Использовать список блоков вместо захвата по рассчитанной прочности блока")
	public static boolean Storm_Tornado_GrabCond_List = false;
	public static boolean Storm_Tornado_GrabCond_List_PartialMatches = false;
	//public static boolean Storm_Tornado_GrabCond_List_TrimSpaces = true;
	@ConfigComment("Трактовать список захвата блоков как чёрный список вместо белого")
	public static boolean Storm_Tornado_GrabListBlacklistMode = false;
	public static String Storm_Tornado_GrabList = "planks, leaves";
	public static int Storm_Tornado_maxBlocksPerStorm = 200;
	public static int Storm_Tornado_maxBlocksGrabbedPerTick = 5;
	@ConfigComment("Как редко блок разрушается, пока крутится в торнадо")
	public static int Storm_Tornado_rarityOfDisintegrate = 15;
	public static int Storm_Tornado_rarityOfBreakOnFall = 5;
	@ConfigComment(":D")
	public static int Storm_Tornado_rarityOfFirenado = -1;
	@ConfigComment("Запрещает отрывать землю, траву, песок и брёвна, переопределяет все прочие условия")
	public static boolean Storm_Tornado_RefinedGrabRules = true;
	@ConfigComment("Направлять начальный курс торнадо к ближайшему игроку")
	public static boolean Storm_Tornado_aimAtPlayerOnSpawn = true;
	@ConfigComment("Точность наведения торнадо на игрока")
	public static int Storm_Tornado_aimAtPlayerAngleVariance = 5;
	@ConfigComment("Множитель скорости вращения воронки смерча (новейшие версии: воронка крутится намного быстрее и выглядит жёстче при формировании)")
	public static double Storm_Tornado_FunnelSpinMultiplier = 1.4D;
	@ConfigComment("Сколько тиков (20 тиков = 1 секунда) горит огонь от огненного смерча, прежде чем сам погаснет; 0 = не тушить насильно")
	public static int Storm_Tornado_FirenadoFireLifetimeTicks = 200;
	@ConfigComment("Максимальная стадия торнадо/циклона: 5 = обычный предел F5, 6 = EF6, 7-10 = шутка про бесконечность")
	public static int Storm_Tornado_MaxStage = 5;
	@ConfigComment("Подкрашивать воронку смерча в цвет поверхности под ним (песок, снег, земля и т.д.)")
	public static boolean Storm_Tornado_FunnelTintByGround = true;
	@ConfigComment("Список простых имён классов сущностей, которых торнадо НЕ захватывает, через запятую (например EntityVillager)")
	public static String Storm_Tornado_GrabEntityBlacklist = "";
	@ConfigComment("Максимум тиков жизни естественного шторма (20 тиков = 1 секунда), 0 = без лимита; штормы от Машины погоды не ограничиваются")
	public static int Storm_MaxLifetimeTicks = 0;
	@ConfigComment("Сильный ветер сносит игрока (как в Weather1 и новых версиях мода)")
	public static boolean Storm_WindPushPlayer = true;
	@ConfigComment("Пыль у земли, показывающая направление и силу ветра при сильном ветре")
	public static boolean Storm_WindDustParticles = true;
	@ConfigComment("Делает погоду скучной! Или мирной?")
	public static boolean Storm_NoTornadosOrCyclones = false;
	public static int Storm_OddsTo1OfHighWindWaterSpout = 150;
	
	//storm
	public static boolean Storm_FlyingBlocksHurt = true;
	@ConfigComment("Максимум штормовых фронтов (облачных образований) на игрока. Уменьшение улучшит сетевой трафик.")
	public static int Storm_MaxPerPlayerPerLayer = 20;
	public static int Storm_Deadly_CollideDistance = 128;
	public static int Storm_LightningStrikeBaseValueOddsTo1 = 200;
	public static boolean Storm_NoRainVisual = false;
	public static int Storm_MaxRadius = 300;
	public static int Storm_AllTypes_TickRateDelay = 60;
	public static int Storm_Rain_WaterBuildUpRate = 10;
	public static int Storm_Rain_WaterSpendRate = 3;
	public static int Storm_Rain_WaterBuildUpOddsTo1FromSource = 15;
	public static int Storm_Rain_WaterBuildUpOddsTo1FromNothing = 100;
	public static int Storm_Rain_WaterBuildUp = 150;
	public static double Storm_TemperatureAdjustRate = 0.1D;
	//public static double Storm_Deadly_MinIntensity = 5.3D;
	public static int Storm_HailPerTick = 10;
	public static int Storm_OddsTo1OfOceanBasedStorm = 300;
	public static int Storm_OddsTo1OfLandBasedStorm = -1;
	public static int Storm_OddsTo1OfProgressionBase = 15;
	public static int Storm_OddsTo1OfProgressionStageMultiplier = 3;
	public static int Storm_ParticleSpawnDelay = 0;
	
	
	//per player storm settings
	public static int Player_Storm_Deadly_OddsTo1 = 30;
	public static int Player_Storm_Deadly_TimeBetweenInTicks = 20*60*20*3; //3 mc days
	public static int Player_Storm_Rain_OddsTo1 = 150;
	
	//per server storm settings
	public static boolean Server_Storm_Deadly_UseGlobalRate = false;
	public static int Server_Storm_Deadly_OddsTo1 = 30;
	public static int Server_Storm_Deadly_TimeBetweenInTicks = 20*60*20*3;
	
	//clouds
	public static int Cloud_ParticleSpawnDelay = 0;
	public static int Cloud_Formation_MinDistBetweenSpawned = 256;
	public static boolean Cloud_Layer1_Enable = false;
	public static int Cloud_Layer0_Height = 200;
	
	//lightning
	public static int Lightning_OddsTo1OfFire = 20;
	public static int Lightning_lifetimeOfFire = 3;
	
	//snow
	public static boolean Snow_PerformSnowfall = false;
	public static boolean Snow_ExtraPileUp = false;
	public static int Snow_RarityOfBuildup = 64;
	public static int Snow_MaxBlockBuildupHeight = 3;
	public static boolean Snow_SmoothOutPlacement = false;
	
	//particles
	public static boolean Wind_Particle_leafs = true;
	public static double Wind_Particle_effect_rate = 1D;
	public static boolean Wind_Particle_air = true;
	public static boolean Wind_Particle_sand = true;//not used since 1.3.2
	public static boolean Wind_Particle_waterfall = true;
	//public static boolean Wind_Particle_snow = false;
	public static boolean Wind_Particle_fire = true;
	public static boolean Wind_NoWindEvents = true;
	public static int Thread_Particle_Process_Delay = 400;
	public static boolean Particle_RainSnow = true;
	public static boolean Particle_VanillaAndWeatherOnly = false;
	public static double Particle_Precipitation_effect_rate = 1D;
	
	//sound
	public static double volWindScale = 0.05D;
	public static double volWaterfallScale = 0.5D;
	public static double volWindTreesScale = 0.5D;
	
	//blocks
	public static double sirenActivateDistance = 256D;
	public static double sensorActivateDistance = 256D;
	public static int Block_sensorID = 1900;
	public static int Block_sirenID = 1901;
	public static int Block_windVaneID = 1902;
	public static int Block_weatherForecastID = 1903;
	public static int Block_weatherMachineID = 1904;
	public static int Block_weatherDeflectorID = 1905;
	public static int Block_anemometer = 1906;
	public static boolean Block_WeatherMachineNoTornadosOrCyclones = false;
	
	//dimension settings
	public static String Dimension_List_Weather = "0,-127";
	public static String Dimension_List_Clouds = "0,-127";
	public static String Dimension_List_Storms = "0,-127";
	public static String Dimension_List_WindEffects = "0,-127";

	public ConfigMisc() {
		
	}
	
	@Override
	public String getConfigFileName() {
		return "Weather2" + File.separator + "Misc";
	}

	@Override
	public String getCategory() {
		return "Weather2: Misc";
	}

	@Override
	public void hookUpdatedValues() {
		//Weather.dbg("block list processing disabled");
		WeatherUtil.doBlockList();
		WeatherUtilConfig.processLists();
		if (Storm_MaxRadius < 1) {
			Storm_MaxRadius = 1;
		}
	}

}
