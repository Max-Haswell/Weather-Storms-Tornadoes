package weather2.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import weather2.ServerTickHandler;
import weather2.weathersystem.WeatherManagerServer;
import weather2.weathersystem.storm.StormObject;
import CoroUtil.util.CoroUtil;

//v17: handheld tornado sensor - right-click reports direction, distance and severity of the nearest storm
public class ItemTornadoSensor extends Item {

	private static final String[] COMPASS = {"север", "северо-восток", "восток", "юго-восток", "юг", "юго-запад", "запад", "северо-запад"};
	private static final int RANGE = 1024;

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote && player instanceof EntityPlayerMP) {
			//small cooldown so holding the button does not spam chat
			long now = world.getTotalWorldTime();
			if (stack.hasTagCompound()) {
				long last = stack.getTagCompound().getLong("lastUse");
				if (now - last < 20L) return stack;
			} else {
				stack.setTagCompound(new NBTTagCompound());
			}
			stack.getTagCompound().setLong("lastUse", now);

			WeatherManagerServer wm = ServerTickHandler.lookupDimToWeatherMan.get(world.provider.dimensionId);
			if (wm == null) {
				CoroUtil.sendPlayerMsg((EntityPlayerMP) player, "датчик: нет данных о погоде в этом измерении");
				return stack;
			}
			StormObject so = wm.getClosestStorm(Vec3.createVectorHelper(player.posX, StormObject.layers.get(0), player.posZ), RANGE, StormObject.STATE_THUNDER, true);
			if (so == null) {
				CoroUtil.sendPlayerMsg((EntityPlayerMP) player, "датчик: штормов рядом не видно");
				return stack;
			}
			double dx = so.pos.xCoord - player.posX;
			double dz = so.pos.zCoord - player.posZ;
			int dist = (int)Math.sqrt(dx * dx + dz * dz);
			double bearing = Math.toDegrees(Math.atan2(dx, -dz));
			if (bearing < 0D) bearing += 360D;
			String dir = COMPASS[(int)((bearing + 22.5D) / 45D) % 8];
			String namePart = (so.stormType == StormObject.TYPE_WATER && so.stormName != null && so.stormName.length() > 0) ? " «" + so.stormName + "»" : "";
			CoroUtil.sendPlayerMsg((EntityPlayerMP) player, "датчик: " + describe(so) + namePart + ", " + dir + ", ~" + dist + " м");
		}
		return stack;
	}

	private static String describe(StormObject so) {
		if (so.levelCurIntensityStage >= StormObject.STATE_STAGE1) {
			int n = (int)(so.levelCurIntensityStage - StormObject.STATE_FORMING);
			if (so.stormType == StormObject.TYPE_WATER) return "ураган, стадия " + n;
			return "Торнадо F" + n;
		} else if (so.levelCurIntensityStage >= StormObject.STATE_FORMING) {
			return so.stormType == StormObject.TYPE_WATER ? "признак тропического циклона" : "признак торнадо";
		} else if (so.levelCurIntensityStage >= StormObject.STATE_HAIL) {
			return "град";
		} else if (so.levelCurIntensityStage >= StormObject.STATE_HIGHWIND) {
			return "сильный ветер";
		} else if (so.levelCurIntensityStage >= StormObject.STATE_THUNDER) {
			return "гроза";
		}
		return "дождь";
	}
}
