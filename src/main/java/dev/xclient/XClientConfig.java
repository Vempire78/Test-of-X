package dev.xclient;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import dev.xclient.armorhud.ArmorHudSettings;
import dev.xclient.crosshair.CrosshairIndicatorSettings;
import dev.xclient.hitbox.HitBoxSettings;
import dev.xclient.motionblur.MotionBlurSettings;
import dev.xclient.rescale.RescaleSettings;
import dev.xclient.shieldstatus.ShieldStatusSettings;

public final class XClientConfig {
    final Properties values=new Properties();
    private final Path file=FabricLoader.getInstance().getConfigDir().resolve("xclient.properties");
    public int fpsX=8,fpsY=8,coordsX=8,coordsY=22,armorX=8,armorY=42,potionX=8,potionY=70,
        durabilityX=8,durabilityY=150,keysX=8,keysY=180,infoX=8,infoY=250,hudColor=0xFFFFFF;
    public String potionPreset="Default";
    public double zoomMultiplier=3.0;
    public int zoomKeyCode=67;
    public boolean zoomToggleMode=false;
    public int brightnessLevel=100;
    public int brightnessKeyCode=66;
    public boolean brightnessToggleMode=true;
    public float totemSize=1.0F;
    public float popSize=0.3F;
    public boolean disableEquipAnimation=false;
    public boolean popAnimation=true;
    public int animationSpeed=40;
    public boolean lockRotationPosition=false;
    public boolean disableRotations=false;
    public boolean shieldFactorDelay=false;
    public boolean staticSize=false;
    public boolean enableTotemSizeChange=false;
    public float totemSizeChangeSpeed=1.0F;
    public float minTotemSize=0.5F;
    public float maxTotemSize=1.0F;
    public void load(){
        if(Files.exists(file))try(InputStream in=Files.newInputStream(file)){values.load(in);}catch(IOException ignored){}
        values.keySet().removeIf(key -> key.toString().startsWith("hitbox.")
            || key.toString().startsWith("entity_bounds.")
            || key.toString().equals("module.Entity Bounds"));
        fpsX=i("hud.fps.x",8);fpsY=i("hud.fps.y",8);coordsX=i("hud.coords.x",8);coordsY=i("hud.coords.y",22);
        armorX=i("hud.armor.x",8);armorY=i("hud.armor.y",42);potionX=i("hud.potion.x",8);potionY=i("hud.potion.y",70);
        durabilityX=i("hud.durability.x",8);durabilityY=i("hud.durability.y",150);keysX=i("hud.keys.x",8);keysY=i("hud.keys.y",180);
        infoX=i("hud.info.x",8);infoY=i("hud.info.y",250);hudColor=i("hud.color",0xFFFFFF);
        potionPreset=values.getProperty("potion.preset","Default");
        try{zoomMultiplier=Double.parseDouble(values.getProperty("zoom.multiplier","3.0"));}catch(NumberFormatException ignored){zoomMultiplier=3.0;}
        zoomMultiplier=Math.max(2.0,Math.min(6.0,zoomMultiplier));
        zoomToggleMode=Boolean.parseBoolean(values.getProperty("zoom.toggle_mode","false"));
        try{zoomKeyCode=Integer.parseInt(values.getProperty("zoom.key_code","67"));}catch(NumberFormatException ignored){zoomKeyCode=67;}
        try{brightnessLevel=Integer.parseInt(values.getProperty("brightness.level","100"));}catch(NumberFormatException ignored){brightnessLevel=100;}
        brightnessLevel=Math.max(0,Math.min(100,brightnessLevel));
        try{brightnessKeyCode=Integer.parseInt(values.getProperty("brightness.key_code","66"));}catch(NumberFormatException ignored){brightnessKeyCode=66;}
        brightnessToggleMode=Boolean.parseBoolean(values.getProperty("brightness.toggle_mode","true"));
        totemSize=readFloat("totem.size",1.0F,0.05F,2.0F);
        popSize=readFloat("totem.pop_size",0.3F,0.05F,2.0F);
        disableEquipAnimation=Boolean.parseBoolean(values.getProperty("totem.disable_equip_animation","false"));
        popAnimation=Boolean.parseBoolean(values.getProperty("totem.pop_animation","true"));
        animationSpeed=i("totem.animation_speed",40);
        animationSpeed=Math.max(1,Math.min(100,animationSpeed));
        lockRotationPosition=Boolean.parseBoolean(values.getProperty("totem.lock_rotation_position","false"));
        disableRotations=Boolean.parseBoolean(values.getProperty("totem.disable_rotations","false"));
        shieldFactorDelay=Boolean.parseBoolean(values.getProperty("shield.factor_delay","false"));
        staticSize=Boolean.parseBoolean(values.getProperty("totem.static_size","false"));
        enableTotemSizeChange=Boolean.parseBoolean(values.getProperty("totem.enable_size_change","false"));
        totemSizeChangeSpeed=readFloat("totem.size_change_speed",1.0F,0.1F,5.0F);
        minTotemSize=readFloat("totem.min_size",0.5F,0.05F,2.0F);
        maxTotemSize=readFloat("totem.max_size",1.0F,0.05F,2.0F);
        if(minTotemSize>maxTotemSize){float swap=minTotemSize;minTotemSize=maxTotemSize;maxTotemSize=swap;}
        ShieldStatusSettings.load(values);
        MotionBlurSettings.load(values);
        CrosshairIndicatorSettings.load(values);
        RescaleSettings.load(values);
        HitBoxSettings.load(values);
        ArmorHudSettings.load(values);
        dev.xclient.keystrokes.KeystrokesSettings.load(values);
        dev.xclient.coordinates.CoordinatesSettings.load(values);
        dev.xclient.freelook.FreeLookSettings.load(values);
        dev.xclient.healthindicators.HealthIndicatorsSettings.load(values);
        dev.xclient.nofriendlyfire.NoFriendlyFireSettings.load(values);
    }
    public int getModuleKeyCode(String moduleName) {
        String key = moduleKeyProperty(moduleName);
        return i(key, -1);
    }

    public void setModuleKeyCode(String moduleName, int keyCode) {
        values.setProperty(moduleKeyProperty(moduleName), Integer.toString(keyCode));
        save();
    }

    private String moduleKeyProperty(String moduleName) {
        return "module.key." + moduleName.toLowerCase(java.util.Locale.ROOT).replace(' ', '_');
    }

    private int i(String k,int d){try{return Integer.parseInt(values.getProperty(k,Integer.toString(d)));}catch(NumberFormatException e){return d;}}
    public void save(){
        put("hud.fps.x",fpsX);put("hud.fps.y",fpsY);put("hud.coords.x",coordsX);put("hud.coords.y",coordsY);
        put("hud.armor.x",armorX);put("hud.armor.y",armorY);put("hud.potion.x",potionX);put("hud.potion.y",potionY);
        put("hud.durability.x",durabilityX);put("hud.durability.y",durabilityY);put("hud.keys.x",keysX);put("hud.keys.y",keysY);
        put("hud.info.x",infoX);put("hud.info.y",infoY);put("hud.color",hudColor);values.setProperty("potion.preset",potionPreset);values.setProperty("zoom.multiplier",Double.toString(zoomMultiplier));values.setProperty("zoom.toggle_mode",Boolean.toString(zoomToggleMode));values.setProperty("zoom.key_code",Integer.toString(zoomKeyCode));values.setProperty("brightness.level",Integer.toString(brightnessLevel));values.setProperty("brightness.key_code",Integer.toString(brightnessKeyCode));values.setProperty("brightness.toggle_mode",Boolean.toString(brightnessToggleMode));
        values.setProperty("totem.size",Float.toString(totemSize));
        values.setProperty("totem.pop_size",Float.toString(popSize));
        values.setProperty("totem.disable_equip_animation",Boolean.toString(disableEquipAnimation));
        values.setProperty("totem.pop_animation",Boolean.toString(popAnimation));
        values.setProperty("totem.animation_speed",Integer.toString(animationSpeed));
        values.setProperty("totem.lock_rotation_position",Boolean.toString(lockRotationPosition));
        values.setProperty("totem.disable_rotations",Boolean.toString(disableRotations));
        values.setProperty("shield.factor_delay",Boolean.toString(shieldFactorDelay));
        values.setProperty("totem.static_size",Boolean.toString(staticSize));
        values.setProperty("totem.enable_size_change",Boolean.toString(enableTotemSizeChange));
        values.setProperty("totem.size_change_speed",Float.toString(totemSizeChangeSpeed));
        values.setProperty("totem.min_size",Float.toString(minTotemSize));
        values.setProperty("totem.max_size",Float.toString(maxTotemSize));
        ShieldStatusSettings.save(values);
        MotionBlurSettings.save(values);
        CrosshairIndicatorSettings.save(values);
        RescaleSettings.save(values);
        HitBoxSettings.save(values);
        ArmorHudSettings.save(values);
        dev.xclient.keystrokes.KeystrokesSettings.save(values);
        dev.xclient.coordinates.CoordinatesSettings.save(values);
        dev.xclient.freelook.FreeLookSettings.save(values);
        dev.xclient.healthindicators.HealthIndicatorsSettings.save(values);
        dev.xclient.nofriendlyfire.NoFriendlyFireSettings.save(values);
        try{Files.createDirectories(file.getParent());try(OutputStream out=Files.newOutputStream(file)){values.store(out,"XClient configuration");}}catch(IOException ignored){}
    }
    private float readFloat(String key,float fallback,float min,float max){
        try{return Math.max(min,Math.min(max,Float.parseFloat(values.getProperty(key,Float.toString(fallback)))));}
        catch(NumberFormatException ignored){return fallback;}
    }
    public float heldTotemSize(){
        if(!enableTotemSizeChange)return totemSize;
        double wave=Math.sin(System.currentTimeMillis()/1000.0*totemSizeChangeSpeed)/2.0+0.5;
        return (float)(minTotemSize+wave*(maxTotemSize-minTotemSize));
    }
    private void put(String k,int v){values.setProperty(k,Integer.toString(v));}
}
