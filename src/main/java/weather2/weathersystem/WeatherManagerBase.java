package weather2.weathersystem;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import org.apache.commons.io.FileUtils;

import weather2.Weather;
import weather2.volcano.VolcanoObject;
import weather2.weathersystem.storm.StormObject;
import weather2.weathersystem.wind.WindManager;
import CoroUtil.util.CoroUtilFile;

public class WeatherManagerBase {

	//shared stuff, stormfront list
	
	public int dim;
	
	//set once when fsync of the weather save file fails (refused by some filesystems)
	private static boolean syncFailureWarned = false;
	
	//storms
	private List<StormObject> listStormObjects = new ArrayList<StormObject>();
	public HashMap<Long, StormObject> lookupStormObjectsByID = new HashMap<Long, StormObject>();
	public HashMap<Integer, ArrayList<StormObject>> lookupStormObjectsByLayer = new HashMap<Integer, ArrayList<StormObject>>();
	//private ArrayList<ArrayList<StormObject>> listStormObjectsByLayer = new ArrayList<ArrayList<StormObject>>();
	
	//volcanos
	private List<VolcanoObject> listVolcanoes = new ArrayList<VolcanoObject>();
	public HashMap<Long, VolcanoObject> lookupVolcanoes = new HashMap<Long, VolcanoObject>();
	
	//wind
	public WindManager windMan = new WindManager(this);
	
	//for client only
	public boolean isVanillaRainActiveOnServer = false;
	
	public long lastStormFormed = 0;
	
	public WeatherManagerBase(int parDim) {
		dim = parDim;
		lookupStormObjectsByLayer.put(0, new ArrayList<StormObject>());
		lookupStormObjectsByLayer.put(1, new ArrayList<StormObject>());
		lookupStormObjectsByLayer.put(2, new ArrayList<StormObject>());
	}
	
	public void reset() {
		for (int i = 0; i < getStormObjects().size(); i++) {
			StormObject so = getStormObjects().get(i);
			
			so.reset();
		}
		
		getStormObjects().clear();
		lookupStormObjectsByID.clear();
		try {
			lookupStormObjectsByLayer.get(0).clear();
			lookupStormObjectsByLayer.get(1).clear();
			lookupStormObjectsByLayer.get(2).clear();
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		
		for (int i = 0; i < getVolcanoObjects().size(); i++) {
			VolcanoObject vo = getVolcanoObjects().get(i);
			
			vo.reset();
		}
		
		getVolcanoObjects().clear();
		lookupVolcanoes.clear();
		
		windMan.reset();
		
		//NOTE: StormObject.lastUsedStormID is intentionally NOT reset here.
		//It is persisted in WeatherData_<dim>.dat and restored on load; resetting it to 0
		//made new storms reuse IDs that clients may still have synced.
	}
	
	public World getWorld() {
		return null;
	}
	
	public void tick() {
		World world = getWorld();
		if (world != null) {
			//tick storms over a snapshot: removal below mutates listStormObjects,
			//indexing the live list skipped the storm right after each removed one
			List<StormObject> stormsToTick = new ArrayList<StormObject>(getStormObjects());
			for (int i = 0; i < stormsToTick.size(); i++) {
				StormObject so = stormsToTick.get(i);
				if (so.isDead) {
					if (this instanceof WeatherManagerServer) {
						removeStormObject(so.ID);
						((WeatherManagerServer)this).syncStormRemove(so);
					} else if (world.isRemote) {
						Weather.dbg("WARNING!!! - detected isDead storm object still in client side list, had to remove storm object with ID " + so.ID + " from client side, wasnt properly removed via main channels");
						removeStormObject(so.ID);
					}
				} else {
					so.tick();
				}
			}
				
			//tick volcanos
			List<VolcanoObject> volcanosToTick = new ArrayList<VolcanoObject>(getVolcanoObjects());
			for (int i = 0; i < volcanosToTick.size(); i++) {
				volcanosToTick.get(i).tick();
			}

			//tick wind
			windMan.tick();
		}
	}

	public void tickRender(float partialTick) {
		World world = getWorld();
		if (world != null) {
			//tick storms
			for (int i = 0; i < getStormObjects().size(); i++) {
				getStormObjects().get(i).tickRender(partialTick);
			}
		}
	}
	
	public List<StormObject> getStormObjects() {
		return listStormObjects;
	}
	
	public List<StormObject> getStormObjectsByLayer(int layer) {
		return lookupStormObjectsByLayer.get(layer);
	}
	
	public void addStormObject(StormObject so) {
		if (!lookupStormObjectsByID.containsKey(so.ID)) {
			listStormObjects.add(so);
			lookupStormObjectsByID.put(so.ID, so);
			ArrayList<StormObject> byLayer = lookupStormObjectsByLayer.get(so.layer);
			if (byLayer == null) {
				byLayer = new ArrayList<StormObject>();
				lookupStormObjectsByLayer.put(so.layer, byLayer);
			}
			byLayer.add(so);
		} else {
			Weather.dbg("Weather2 WARNING!!! Client received new storm create for an ID that is already active! design bug");
		}
	}
	
	public void removeStormObject(long ID) {
		StormObject so = lookupStormObjectsByID.get(ID);
		
		if (so != null) {
			so.setDead();
			listStormObjects.remove(so);
			lookupStormObjectsByID.remove(ID);
			ArrayList<StormObject> byLayer = lookupStormObjectsByLayer.get(so.layer);
			if (byLayer != null) {
				byLayer.remove(so);
			}
		} else {
			Weather.dbg("error looking up storm ID on server for removal: " + ID + " - lookup count: " + lookupStormObjectsByID.size() + " - last used ID: " + StormObject.lastUsedStormID);
		}
	}
	
	public List<VolcanoObject> getVolcanoObjects() {
		return listVolcanoes;
	}
	
	public void addVolcanoObject(VolcanoObject so) {
		if (!lookupVolcanoes.containsKey(so.ID)) {
			listVolcanoes.add(so);
			lookupVolcanoes.put(so.ID, so);
		} else {
			Weather.dbg("Weather2 WARNING!!! Client received new volcano create for an ID that is already active! design bug");
		}
	}
	
	public void removeVolcanoObject(long ID) {
		VolcanoObject vo = lookupVolcanoes.get(ID);
		
		if (vo != null) {
			vo.setDead();
			listVolcanoes.remove(vo);
			lookupVolcanoes.remove(ID);
			
			Weather.dbg("removing volcano");
		}
	}
	
	public StormObject getClosestStormAny(Vec3 parPos, double maxDist) {
		return getClosestStorm(parPos, maxDist, -1, true);
	}
	
	public StormObject getClosestStorm(Vec3 parPos, double maxDist, int severityFlagMin) {
		return getClosestStorm(parPos, maxDist, severityFlagMin, false);
	}
	
	public StormObject getClosestStorm(Vec3 parPos, double maxDist, int severityFlagMin, boolean orRain) {
		
		StormObject closestStorm = null;
		double closestDistSq = 9999999D * 9999999D;
		double maxDistSq = maxDist * maxDist;
		
		for (int i = 0; i < getStormObjects().size(); i++) {
			StormObject storm = getStormObjects().get(i);
			if (storm.isDead) continue;
			double distSq = storm.pos.squareDistanceTo(parPos);
			/*if (getWorld().isRemote) {
				System.out.println("close storm candidate: " + dist + " - " + storm.state + " - " + storm.attrib_rain);
			}*/
			if (distSq < closestDistSq && distSq <= maxDistSq) {
				if ((storm.attrib_precipitation && orRain) || (severityFlagMin == -1 || storm.levelCurIntensityStage >= severityFlagMin)) {
					closestStorm = storm;
					closestDistSq = distSq;
				}
			}
		}
		
		return closestStorm;
	}
	
	public List<StormObject> getStormsAround(Vec3 parPos, double maxDist) {
		List<StormObject> storms = new ArrayList<StormObject>();
		
		for (int i = 0; i < getStormObjects().size(); i++) {
			StormObject storm = getStormObjects().get(i);
			if (storm.isDead) continue;
			
			if (storm.pos.squareDistanceTo(parPos) < maxDist * maxDist && (storm.attrib_precipitation || storm.levelCurIntensityStage > StormObject.STATE_NORMAL)) {
				storms.add(storm);
			}
		}
		
		return storms;
	}
	
	public void writeToFile() {
		NBTTagCompound mainNBT = new NBTTagCompound();
		NBTTagCompound listVolcanoesNBT = new NBTTagCompound();
		for (int i = 0; i < listVolcanoes.size(); i++) {
			VolcanoObject td = listVolcanoes.get(i);
			NBTTagCompound teamNBT = new NBTTagCompound();
			td.writeToNBT(teamNBT);
			listVolcanoesNBT.setTag("volcano_" + td.ID, teamNBT);
		}
		mainNBT.setTag("volcanoData", listVolcanoesNBT);
		mainNBT.setLong("lastUsedIDVolcano", VolcanoObject.lastUsedID);
		
		NBTTagCompound listStormsNBT = new NBTTagCompound();
		for (int i = 0; i < listStormObjects.size(); i++) {
			StormObject obj = listStormObjects.get(i);
			NBTTagCompound objNBT = obj.writeToNBT();
			listStormsNBT.setTag("storm_" + obj.ID, objNBT);
		}
		mainNBT.setTag("stormData", listStormsNBT);
		mainNBT.setLong("lastUsedIDStorm", StormObject.lastUsedStormID);
		
		mainNBT.setLong("lastStormFormed", lastStormFormed);
		
		String saveFolder = CoroUtilFile.getWorldSaveFolderPath() + CoroUtilFile.getWorldFolderName() + "weather2" + File.separator;
		
		FileOutputStream fos = null;
		try {
			//Write out via a temp file first: a crash/power loss mid-write must not destroy
			//the last good save (previously the .dat was overwritten in place)
			File folder = new File(saveFolder);
			if (!folder.exists()) folder.mkdirs();
			File tmpFile = new File(saveFolder + "WeatherData_" + dim + ".dat.tmp");
			File dataFile = new File(saveFolder + "WeatherData_" + dim + ".dat");
			fos = new FileOutputStream(tmpFile);
	    	CompressedStreamTools.writeCompressed(mainNBT, fos);
	    	try {
	    		fos.getFD().sync();
	    	} catch (java.io.IOException syncEx) {
	    		//fsync is only durability hardening (power-loss safety): on filesystems that refuse
	    		//it with SyncFailedException (e.g. some Windows volumes) the written data is still
	    		//valid, so warn once and continue to close+rename instead of aborting the save
	    		//and spamming a stack trace on every autosave of every dimension
	    		if (!syncFailureWarned) {
	    			syncFailureWarned = true;
	    			Weather.dbg("Weather2 WARNING!!! could not fsync temp save file (" + syncEx + "), continuing without forced disk flush: " + tmpFile.getAbsolutePath());
	    		}
	    	}
	    	fos.close();
	    	fos = null;
	    	if (dataFile.exists() && !dataFile.delete()) {
	    		Weather.dbg("Weather2 WARNING!!! could not replace save file: " + dataFile.getAbsolutePath());
	    	} else if (!tmpFile.renameTo(dataFile)) {
	    		Weather.dbg("Weather2 WARNING!!! could not move temp save file into place: " + tmpFile.getAbsolutePath());
	    	}
		} catch (Exception ex) { ex.printStackTrace(); }
		finally {
			if (fos != null) {
				try { fos.close(); } catch (Exception ex) { ex.printStackTrace(); }
			}
		}
	}
	
	private NBTTagCompound readCompressedNBT(File file) throws Exception {
		FileInputStream fis = new FileInputStream(file);
		try {
			return CompressedStreamTools.readCompressed(fis);
		} finally {
			fis.close();
		}
	}
	
	public void readFromFile() {
		
		NBTTagCompound rtsNBT = new NBTTagCompound();
		
		String saveFolder = CoroUtilFile.getWorldSaveFolderPath() + CoroUtilFile.getWorldFolderName() + "weather2" + File.separator;
		
		boolean readFail = false;
		
		try {
			if ((new File(saveFolder + "WeatherData_" + dim + ".dat")).exists()) {
				rtsNBT = readCompressedNBT(new File(saveFolder + "WeatherData_" + dim + ".dat"));
			} else {
				//readFail = true; - first run, no point
			}
		} catch (Exception ex) { 
			ex.printStackTrace();
			readFail = true;
		}
		
		//If reading file was ok, make a backup and shift names for second backup
		if (!readFail) {
			try {
				File tmp = (new File(saveFolder + "WeatherData_" + dim + "_BACKUP0.dat"));
				if (tmp.exists()) FileUtils.copyFile(tmp, (new File(saveFolder + "WeatherData_" + dim + "_BACKUP1.dat")));
				if ((new File(saveFolder + "WeatherData_" + dim + ".dat").exists())) FileUtils.copyFile((new File(saveFolder + "WeatherData_" + dim + ".dat")), (new File(saveFolder + "WeatherData_" + dim + "_BACKUP0.dat")));
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			
		} else {
			System.out.println("WARNING! Weather2 File: WeatherData.dat failed to load, automatically restoring to backup from previous game run");
			try {
				//auto restore from most recent backup
				if ((new File(saveFolder + "WeatherData_" + dim + "_BACKUP0.dat")).exists()) {
					rtsNBT = readCompressedNBT(new File(saveFolder + "WeatherData_" + dim + "_BACKUP0.dat"));
				} else {
					System.out.println("WARNING! Failed to find backup file WeatherData_BACKUP0.dat, nothing loaded");
				}
			} catch (Exception ex) { 
				ex.printStackTrace();
				System.out.println("WARNING! Error loading backup file WeatherData_BACKUP0.dat, nothing loaded");
			}
		}
		
		lastStormFormed = rtsNBT.getLong("lastStormFormed");
		
		VolcanoObject.lastUsedID = rtsNBT.getLong("lastUsedIDVolcano");
		StormObject.lastUsedStormID = rtsNBT.getLong("lastUsedIDStorm");
		
		NBTTagCompound nbtVolcanoes = rtsNBT.getCompoundTag("volcanoData");
		
		Iterator it = nbtVolcanoes.func_150296_c().iterator();
		
		while (it.hasNext()) {
			String tagName = (String) it.next();
			NBTTagCompound teamData = (NBTTagCompound)nbtVolcanoes.getCompoundTag(tagName);
			
			VolcanoObject to = new VolcanoObject(this);
			try {
				to.readFromNBT(teamData);
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			//to.initAITree();
			addVolcanoObject(to);
			//never reuse an ID that is already on disk, even if the saved counter is stale
			if (to.ID >= VolcanoObject.lastUsedID) {
				VolcanoObject.lastUsedID = to.ID + 1;
			}
			
			//no players can be connected this early in load and playerJoinedServerSyncFull syncs
			//everything to late joiners; only broadcast when we actually are the server manager
			//(previously this cast threw ClassCastException if ever called on the client manager)
			if (this instanceof WeatherManagerServer) {
				((WeatherManagerServer)this).syncVolcanoNew(to);
			}
			
			//listVolcanoes.add(to);
			//lookupVolcanoes.put(to.ID, to);
			
			to.initPost();
		}
		
		NBTTagCompound nbtStorms = rtsNBT.getCompoundTag("stormData");
		
		it = nbtStorms.func_150296_c().iterator();
		
		while (it.hasNext()) {
			String tagName = (String) it.next();
			NBTTagCompound teamData = (NBTTagCompound)nbtStorms.getCompoundTag(tagName);
			
			StormObject to = new StormObject(this);
			try {
				to.readFromNBT(teamData);
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			addStormObject(to);
			//never reuse an ID that is already on disk, even if the saved counter is stale
			if (to.ID >= StormObject.lastUsedStormID) {
				StormObject.lastUsedStormID = to.ID + 1;
			}
			//no players can be connected this early in load and playerJoinedServerSyncFull syncs
			//everything to late joiners; only broadcast when we actually are the server manager
			if (this instanceof WeatherManagerServer) {
				((WeatherManagerServer)this).syncStormNew(to);
			}
			
			//listVolcanoes.add(to);
			//lookupVolcanoes.put(to.ID, to);
			
			//to.initPost();
		}
		
		
	}
}
