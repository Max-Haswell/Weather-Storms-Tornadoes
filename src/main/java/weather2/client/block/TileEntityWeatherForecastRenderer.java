package weather2.client.block;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.Vec3;

import org.lwjgl.opengl.GL11;

import weather2.ClientProxy;
import weather2.api.WindReader;
import weather2.block.TileEntityWeatherForecast;
import weather2.weathersystem.storm.StormObject;
import extendedrenderer.ExtendedRenderer;

public class TileEntityWeatherForecastRenderer extends TileEntitySpecialRenderer
{
    public void renderTileEntityAt(TileEntity var1, double x, double y, double z, float var8) {
    	
    	
    	TileEntityWeatherForecast tEnt = (TileEntityWeatherForecast) var1;
    	
    	String particleCount = ExtendedRenderer.rotEffRenderer.getStatistics();
    	
    	//GL11.glColor4f(1F, 1F, 1F, 1F);
    	
    	StormObject so = tEnt.lastTickStormObject;
    	
    	Vec3 pos = Vec3.createVectorHelper(tEnt.xCoord, tEnt.yCoord, tEnt.zCoord);
    	
    	String descSeverity = "";
    	String descDist = "";
    	String descWindAngleCloud = "Угол ветра (облака): " + (int)WindReader.getWindAngle(var1.getWorldObj(), pos, WindReader.WindType.CLOUD);
    	String descWindAngle = "Угол ветра (эффект): " + (int)WindReader.getWindAngle(var1.getWorldObj(), pos, WindReader.WindType.DOMINANT);
    	String descWindSpeed = "Скорость ветра (эффект): " + (((int)(WindReader.getWindSpeed(var1.getWorldObj(), pos, WindReader.WindType.DOMINANT) * 100F)) / 100F);
    	
    	String progression = "";
    	
    	if (so != null) {
    		
    		progression = "Усиливается ";
    		if (so.hasStormPeaked) {
    			progression = "Утихает ";
    		}
    		
    		if (so.levelCurIntensityStage >= StormObject.STATE_STAGE5 + 1) {
    			int stageNum = (int)(so.levelCurIntensityStage - StormObject.levelStormIntensityFormingStartVal);
			descSeverity = "Торнадо F" + stageNum;
			if (so.stormType == StormObject.TYPE_WATER) descSeverity = "Ураган, стадия " + stageNum;
    		} else if (so.levelCurIntensityStage >= StormObject.STATE_STAGE5) {
    			descSeverity = "Торнадо F5";
    			if (so.stormType == StormObject.TYPE_WATER) descSeverity = "Ураган";
    		} else if (so.levelCurIntensityStage >= StormObject.STATE_STAGE4) {
    			descSeverity = "Торнадо F4";
    			if (so.stormType == StormObject.TYPE_WATER) descSeverity = "Тропический циклон, стадия 4";
    		} else if (so.levelCurIntensityStage >= StormObject.STATE_STAGE3) {
    			descSeverity = "Торнадо F3";
    			if (so.stormType == StormObject.TYPE_WATER) descSeverity = "Тропический циклон, стадия 3";
    		} else if (so.levelCurIntensityStage >= StormObject.STATE_STAGE2) {
    			descSeverity = "Торнадо F2";
    			if (so.stormType == StormObject.TYPE_WATER) descSeverity = "Тропический циклон, стадия 2";
    		} else if (so.levelCurIntensityStage >= StormObject.STATE_STAGE1) {
    			descSeverity = "Торнадо F1";
    			if (so.stormType == StormObject.TYPE_WATER) descSeverity = "Тропический циклон, стадия 1";
    		} else if (so.levelCurIntensityStage >= StormObject.STATE_FORMING) {
    			descSeverity = "Признак торнадо";
    			if (so.stormType == StormObject.TYPE_WATER) descSeverity = "Признак тропического циклона";
    		} else if (so.levelCurIntensityStage >= StormObject.STATE_HAIL) {
    			descSeverity = "Град";
    		} else if (so.levelCurIntensityStage >= StormObject.STATE_HIGHWIND) {
    			descSeverity = "Сильный ветер";
    		} else if (so.levelCurIntensityStage >= StormObject.STATE_THUNDER) {
    			descSeverity = "Гроза";
    		} else if (so.attrib_precipitation) {
    			descSeverity = "Ливень";
    			progression = "";
    		}
    		
    		Vec3 posXZ = Vec3.createVectorHelper(tEnt.xCoord, so.pos.yCoord, tEnt.zCoord);
    		
    		descDist = "" + (int)posXZ.distanceTo(so.pos);
    	}
    	
    	int index = 1;

    	boolean oldMode = false;
    	
    	float yOffset = 2.5F;
    	
    	//if (oldMode) {
	    	renderLivingLabel("частицы: " + particleCount, x, y + yOffset, z, 0, 200, 40, RenderManager.instance.playerViewY);
	    	//renderLivingLabel("closest storm type: " + progression + descSeverity, x, y + yOffset - 0.1F * index++, z, 1, RenderManager.instance.playerViewY);
	    	//renderLivingLabel("closest storm dist: " + descDist, x, y + yOffset - 0.1F * index++, z, 1, RenderManager.instance.playerViewY);
	    	//if (so != null) renderLivingLabel("closest storm intensity: " + ((int)(so.levelCurStagesIntensity * 100F) / 100F), x, y + yOffset - 0.1F * index++, z, 1, RenderManager.instance.playerViewY);
	    	//if (so != null) renderLivingLabel("closest storm water level: " + (so.attrib_precipitation ? so.levelWater : 0), x, y + yOffset - 0.1F * index++, z, 1, RenderManager.instance.playerViewY);
	    	renderLivingLabel(descWindAngleCloud, x, y + yOffset - 0.1F * index++, z, 1, RenderManager.instance.playerViewY);
	    	renderLivingLabel(descWindAngle, x, y + yOffset - 0.1F * index++, z, 1, RenderManager.instance.playerViewY);
	    	renderLivingLabel(descWindSpeed, x, y + yOffset - 0.1F * index++, z, 1, RenderManager.instance.playerViewY);
	    	renderLivingLabel(tEnt.tornadoChance >= 100 ? "торнадо рядом!" : "шанс торнадо рядом: ~" + tEnt.tornadoChance + "%", x, y + yOffset - 0.1F * index++, z, 1, RenderManager.instance.playerViewY);
	    	if (so != null && so.stormType == StormObject.TYPE_WATER && so.stormName != null && so.stormName.length() > 0) renderLivingLabel("ураган " + so.stormName, x, y + yOffset - 0.1F * index++, z, 1, RenderManager.instance.playerViewY); //v16 named hurricane
	    	if (so != null && descSeverity.length() > 0) renderLivingLabel(progression + descSeverity, x, y + yOffset - 0.1F * index++, z, 1, RenderManager.instance.playerViewY); //v17 restored closest-storm label
	    	if (so != null && descDist.length() > 0) renderLivingLabel("дистанция: " + descDist + " м", x, y + yOffset - 0.1F * index++, z, 1, RenderManager.instance.playerViewY);
    	//} else {
    		
    		float sizeSimBoxDiameter = 2048;
    		float sizeRenderBoxDiameter = 3;
    		
    		//GL11.glTranslatef((float)x + 0.5F, (float)y, (float)var6 + 0.5F);
    		
    		//renderLivingLabel("x", x, y + 1.4F, z, 1, 10, 10, RenderManager.instance.playerViewY);
    		
    		GL11.glPushMatrix();
    		
    		GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            Tessellator var14 = Tessellator.instance;
    		GL11.glDisable(GL11.GL_TEXTURE_2D);
    		
    		GL11.glTranslatef((float)x + 0.5F, (float)y+1.1F, (float)z + 0.5F);
    		
            var14.startDrawingQuads();
            //int width = var11.getStringWidth(par2Str) / 2;
        
            var14.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.65F);
            var14.addVertex((double)-(sizeRenderBoxDiameter/2), 0, -(double)(sizeRenderBoxDiameter/2));
            var14.addVertex((double)-(sizeRenderBoxDiameter/2), 0, (double)(sizeRenderBoxDiameter/2));
            var14.addVertex((double)(sizeRenderBoxDiameter/2), 0, (double)(sizeRenderBoxDiameter/2));
            var14.addVertex((double)(sizeRenderBoxDiameter/2), 0, -(double)(sizeRenderBoxDiameter/2));
            var14.draw();
            
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_BLEND);
            
            GL11.glPopMatrix();
    		
            renderLivingLabel("\u00A7" + '6' + "|", x, y + 1.2F, z, 1, 10, 10, RenderManager.instance.playerViewY);
            
    		for (int i = 0; i < tEnt.storms.size(); i++) {
    			
    			StormObject storm = tEnt.storms.get(i);
    			
    			GL11.glPushMatrix();
    			
                Vec3 posRenderOffset = Vec3.createVectorHelper(storm.pos.xCoord - tEnt.xCoord, 0, storm.pos.zCoord - tEnt.zCoord);
                posRenderOffset.xCoord /= sizeSimBoxDiameter;
                posRenderOffset.zCoord /= sizeSimBoxDiameter;
                
                posRenderOffset.xCoord *= sizeRenderBoxDiameter;
                posRenderOffset.zCoord *= sizeRenderBoxDiameter;
                
                //Icon particleIcon = CommonProxy.blockWeatherDeflector.getBlockTextureFromSide(0);
                
                GL11.glTranslated(posRenderOffset.xCoord, 0, posRenderOffset.zCoord);
                
                if (storm.levelCurIntensityStage >= StormObject.STATE_FORMING) {
                	if (storm.stormType == StormObject.TYPE_WATER) {
                		renderIcon(x, y + 1.4F, z, 16, 16, RenderManager.instance.playerViewY, ClientProxy.radarIconCyclone);
                		renderLivingLabel("C" + (int)(storm.levelCurIntensityStage - StormObject.levelStormIntensityFormingStartVal), x, y + 1.5F, z, 1, 15, 5, RenderManager.instance.playerViewY);
                	} else {
                		renderIcon(x, y + 1.4F, z, 16, 16, RenderManager.instance.playerViewY, ClientProxy.radarIconTornado);
                		renderLivingLabel("F" + (int)(storm.levelCurIntensityStage - StormObject.levelStormIntensityFormingStartVal), x, y + 1.5F, z, 1, 12, 5, RenderManager.instance.playerViewY);
                	}
                } else if (storm.levelCurIntensityStage >= StormObject.STATE_HAIL) {
                	renderIcon(x, y + 1.4F, z, 16, 16, RenderManager.instance.playerViewY, ClientProxy.radarIconHail);
                	renderIcon(x, y + 1.4F, z, 16, 16, RenderManager.instance.playerViewY, ClientProxy.radarIconWind);
                } else if (storm.levelCurIntensityStage >= StormObject.STATE_HIGHWIND) {
                	renderIcon(x, y + 1.4F, z, 16, 16, RenderManager.instance.playerViewY, ClientProxy.radarIconLightning);
                	renderIcon(x, y + 1.4F, z, 16, 16, RenderManager.instance.playerViewY, ClientProxy.radarIconWind);
                } else if (storm.levelCurIntensityStage >= StormObject.STATE_THUNDER) {
                    renderIcon(x, y + 1.4F, z, 16, 16, RenderManager.instance.playerViewY, ClientProxy.radarIconLightning);
                } else {
                	renderIcon(x, y + 1.4F, z, 16, 16, RenderManager.instance.playerViewY, ClientProxy.radarIconRain);
                }
                
                if (storm.hasStormPeaked && (storm.levelCurIntensityStage > storm.STATE_NORMAL)) {
                	renderLivingLabel("\u00A7" + '4' + "|", x, y + 1.2F, z, 1, 5, 5, RenderManager.instance.playerViewY);
                } else {
                	renderLivingLabel("\u00A7" + '2' + "|", x, y + 1.2F, z, 1, 5, 5, RenderManager.instance.playerViewY);
                }
                
            	//renderLivingLabel("r", x, y + 1.4F, z, 1, 10, 10, RenderManager.instance.playerViewY);
                
                GL11.glTranslated(-posRenderOffset.xCoord, 0, -posRenderOffset.zCoord);
                
                GL11.glPopMatrix();
    		}
    		
    	//}
    	
    	
    	
    }
    
    public void renderIcon(double par3, double par5, double par7, int width, int height, float angle, IIcon parIcon) {
    	
    	float var12 = 0.6F;
        float var13 = 0.016666668F * var12;
        int borderSize = 2;
    	
    	GL11.glPushMatrix();
        GL11.glTranslatef((float)par3 + 0.5F, (float)par5, (float)par7 + 0.5F);
        GL11.glNormal3f(0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-angle, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(-var13, -var13, var13);
        GL11.glDisable(GL11.GL_LIGHTING);
        
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        
        Tessellator var14 = Tessellator.instance;
        byte var15 = 0;
        
        var14.startDrawingQuads();
        
        RenderManager.instance.renderEngine.bindTexture(TextureMap.locationItemsTexture);
        
        float f6 = parIcon.getMinU();
        float f7 = parIcon.getMaxU();
        float f9 = parIcon.getMinV();
        float f8 = parIcon.getMaxV();
        
        var14.setColorRGBA_F(1F, 1F, 1F, 0.6F);
        var14.addVertexWithUV((double)(-width / 2 - borderSize), (double)(-borderSize + var15), 0.0D, f6, f9);
        var14.addVertexWithUV((double)(-width / 2 - borderSize), (double)(height + var15), 0.0D, f6, f8);
        var14.addVertexWithUV((double)(width / 2 + borderSize), (double)(height + var15), 0.0D, f7, f8);
        var14.addVertexWithUV((double)(width / 2 + borderSize), (double)(-borderSize + var15), 0.0D, f7, f9);
        var14.draw();
        
        GL11.glDisable(GL11.GL_BLEND);
        
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
    
    protected void renderLivingLabel(String par2Str, double par3, double par5, double par7, int par9, float angle)
    {
    	renderLivingLabel(par2Str, par3, par5, par7, par9, 200, 80, angle);
    }
    
    protected void renderLivingLabel(String par2Str, double par3, double par5, double par7, int par9, int width, int height, float angle)
    {
        //float var10 = par1EntityLivingBase.getDistanceToEntity(this.renderManager.livingPlayer);

        int borderSize = 2;
        
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    	
        //if (var10 <= (float)par9)
        //{
            FontRenderer var11 = RenderManager.instance.getFontRenderer();
            float var12 = 0.6F;
            float var13 = 0.016666668F * var12;
            GL11.glPushMatrix();
            GL11.glTranslatef((float)par3 + 0.5F, (float)par5, (float)par7 + 0.5F);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-angle, 0.0F, 1.0F, 0.0F);
            //GL11.glRotatef(RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(-var13, -var13, var13);
            GL11.glDisable(GL11.GL_LIGHTING);
            
            if (par9 == 0) {
	            GL11.glDepthMask(false);
	            //GL11.glDisable(GL11.GL_DEPTH_TEST);
	            GL11.glEnable(GL11.GL_BLEND);
	            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
	            Tessellator var14 = Tessellator.instance;
	            byte var15 = 0;
	            
	            //GL11.glDisable(GL11.GL_TEXTURE_2D);
	            var14.startDrawingQuads();
	            //int width = var11.getStringWidth(par2Str) / 2;
	            
	            /*RenderManager.instance.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
	            
	            Icon particleIcon = CommonProxy.blockWeatherDeflector.getBlockTextureFromSide(0);
	            
	            float f6 = particleIcon.getMinU();
	            float f7 = particleIcon.getMaxU();
	            float f8 = particleIcon.getMinV();
	            float f9 = particleIcon.getMaxV();*/
	            
	            /*var14.setColorRGBA_F(1F, 1F, 1F, 1F);
	            var14.addVertexWithUV((double)(-width / 2 - borderSize), (double)(-borderSize + var15), 0.0D, f6, f9);
	            var14.addVertexWithUV((double)(-width / 2 - borderSize), (double)(height + var15), 0.0D, f6, f8);
	            var14.addVertexWithUV((double)(width / 2 + borderSize), (double)(height + var15), 0.0D, f7, f8);
	            var14.addVertexWithUV((double)(width / 2 + borderSize), (double)(-borderSize + var15), 0.0D, f7, f9);*/
            
	            var14.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.25F);
	            var14.addVertex((double)(-width / 2 - borderSize), (double)(-borderSize + var15), 0.0D);
	            var14.addVertex((double)(-width / 2 - borderSize), (double)(height + var15), 0.0D);
	            var14.addVertex((double)(width / 2 + borderSize), (double)(height + var15), 0.0D);
	            var14.addVertex((double)(width / 2 + borderSize), (double)(-borderSize + var15), 0.0D);
	            var14.draw();
            }
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            //var11.drawString(par2Str, -var11.getStringWidth(par2Str) / 2, var15, 553648127);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);
            var11.drawString(par2Str, -width/2+borderSize/*-var11.getStringWidth(par2Str) / 2*/, 0, 0xFFFFFF);
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
        //}
            
            GL11.glEnable(GL11.GL_CULL_FACE);
    }
}
