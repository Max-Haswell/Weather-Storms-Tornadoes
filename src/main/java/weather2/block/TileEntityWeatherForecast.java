package weather2.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import weather2.ClientTickHandler;
import weather2.weathersystem.storm.StormObject;

public class TileEntityWeatherForecast extends TileEntity
{
	
	//since client receives data every couple seconds, we need to smooth out everything for best visual
	
	public float smoothAngle = 0;
	public float smoothSpeed = 0;
	
	public float smoothAngleRotationalVel = 0;
	public float smoothAngleRotationalVelAccel = 0;
	
	public float smoothAngleAdj = 0.1F;
	public float smoothSpeedAdj = 0.1F;
	
	public StormObject lastTickStormObject = null;
	
	public List<StormObject> storms = new ArrayList<StormObject>();
	public int tornadoChance = 0; //v14: estimated % tornado spawn chance in the covered area
	
	//public MapHandler mapHandler;

    public void updateEntity()
    {
    	if (worldObj.isRemote) {
    		if (worldObj.getTotalWorldTime() % 200 == 0) {
    			ClientTickHandler.checkClientWeather(); //v18 race guard (1.12.x 41c505d): manager may not exist yet on slow clients
			if (ClientTickHandler.weatherManager == null) return;
			lastTickStormObject = ClientTickHandler.weatherManager.getClosestStorm(Vec3.createVectorHelper(xCoord, StormObject.layers.get(0), zCoord), 1024, StormObject.STATE_THUNDER, true);
    			
    			storms = ClientTickHandler.weatherManager.getStormsAround(Vec3.createVectorHelper(xCoord, StormObject.layers.get(0), zCoord), 1024);
			//v14: 1.20.1-style forecast - estimated tornado chance from nearby land storms (stage + intensity, distance-decayed)
			float bestChance = 0F;
			for (int i = 0; i < storms.size(); i++) {
				StormObject s = storms.get(i);
				if (s == null || s.stormType != StormObject.TYPE_LAND) continue;
				float c = 0F;
				if (s.levelCurIntensityStage >= StormObject.STATE_STAGE1) c = 100F;
				else if (s.levelCurIntensityStage >= StormObject.STATE_FORMING) c = 45F;
				else if (s.levelCurIntensityStage >= StormObject.STATE_HAIL) c = 20F;
				else if (s.levelCurIntensityStage >= StormObject.STATE_HIGHWIND) c = 10F;
				else if (s.levelCurIntensityStage >= StormObject.STATE_THUNDER) c = 4F;
				c += Math.max(0F, Math.min(1F, s.levelCurStagesIntensity)) * 10F;
				double dx = s.pos.xCoord - xCoord;
				double dz = s.pos.zCoord - zCoord;
				double distC = Math.sqrt(dx * dx + dz * dz);
				c *= (float)Math.max(0.15D, 1D - distC / 1024D);
				if (c > 100F) c = 100F;
				if (c > bestChance) bestChance = c;
			}
			tornadoChance = (int)bestChance;
    		}
    	} else {
    		/*if (mapHandler == null) {
    			mapHandler = new MapHandler(this);
    		}
    		mapHandler.tick();*/
    	}
    }

    public void writeToNBT(NBTTagCompound var1)
    {
        super.writeToNBT(var1);
    }

    public void readFromNBT(NBTTagCompound var1)
    {
        super.readFromNBT(var1);

    }
}
