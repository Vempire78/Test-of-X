package dev.xclient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dev.xclient.armorhud.ArmorHudSettings;
import dev.xclient.crosshair.CrosshairIndicatorSettings;
import dev.xclient.freelook.FreeLookSettings;
import dev.xclient.healthindicators.HealthIndicatorsSettings;
import dev.xclient.nofriendlyfire.NoFriendlyFireSettings;
import dev.xclient.hitbox.HitBoxSettings;
import dev.xclient.motionblur.MotionBlurSettings;
import dev.xclient.rescale.RescaleSettings;
import dev.xclient.shieldstatus.ShieldStatusSettings;

public final class ModuleManager {
    private final List<ClientModule> modules = new ArrayList<>();
    // Name -> module, so isEnabled() is one lookup instead of a scan of every module.
    private final Map<String, ClientModule> byName = new HashMap<>();

    public ModuleManager() {
        add("FPS","HUD","Current frames per second.",true);
        add("Coordinates","HUD","Player XYZ coordinates.",true);
        add("Armor Status","PvP","Equipped armor and durability.",false);
        add("Potion Effects","PvP","Active effects and timers.",false);
        add("Armor HUD","PvP","Armor and held-item durability HUD with custom settings.",false);
        add("Keystrokes","HUD","Movement keys and mouse buttons.",false);
        add("SMP Info","SMP","Server and session information.",false);
        add("Zoom","HUD","Smooth configurable camera zoom.",true);
        add("Brightness","Visuals","Adjustable full-scene brightness.",true);
        add("Totem Tweaks","PvP","Customize held totem size and pop animation.",true);
        add("Shield Fixes","PvP","Fix remote shield blocking animations and shield sounds.",true);
        add("Shield Status","PvP","Color shields by status: working or disabled by an axe.",true);
        add("Auto Sprint Fix","HUD","Keep toggle-sprint state when respawning.",true);
        add("Motion Blur","Visuals","Smooth camera motion blur (first and third person).",false);
        add("Crosshair Indicator","PvP","Corner brackets around the crosshair when aiming at a player.",true);
        add("Free Look","Visuals","Look around freely without changing your movement direction. Key is set in settings (None by default).",false);
        add("Rescale","Visuals","Stretched resolution: force a custom aspect ratio (4:3, 5:4, custom).",false);
        add("HitBox","PvP","Custom hitboxes: colours, shield, pearls, weapon filter. No F3+B needed.",false);
        add("No Friendly Fire","PvP","Stops you from hitting protected players (your friends). Keys are set in settings (None by default).",false);
        add("Health Indicators","PvP","Hearts or numbers above players and mobs. Key is set in settings (None by default).",false);
    }

    private void add(String n,String c,String d,boolean e){ClientModule m=new ClientModule(n,c,d,e);modules.add(m);byName.put(n,m);}

    public List<ClientModule> all(){return Collections.unmodifiableList(modules);}

    public boolean isEnabled(String name){ClientModule m=byName.get(name);return m!=null&&m.enabled();}

    public void load(XClientConfig config){
        for(ClientModule m:modules)m.setEnabled(Boolean.parseBoolean(config.values.getProperty("module."+m.name(),Boolean.toString(m.enabled()))));
        ArmorHudSettings.enabled = isEnabled("Armor HUD");
        ShieldStatusSettings.enabled = isEnabled("Shield Status");
        MotionBlurSettings.enabled = isEnabled("Motion Blur");
        CrosshairIndicatorSettings.enabled = isEnabled("Crosshair Indicator");
        RescaleSettings.enabled = isEnabled("Rescale");
        HitBoxSettings.enabled = isEnabled("HitBox");
        FreeLookSettings.enabled = isEnabled("Free Look");
        HealthIndicatorsSettings.enabled = isEnabled("Health Indicators");
        NoFriendlyFireSettings.enabled = isEnabled("No Friendly Fire");
    }

    public void save(XClientConfig config){
        for(ClientModule m:modules)config.values.setProperty("module."+m.name(),Boolean.toString(m.enabled()));
        ArmorHudSettings.enabled = isEnabled("Armor HUD");
        ShieldStatusSettings.enabled = isEnabled("Shield Status");
        MotionBlurSettings.enabled = isEnabled("Motion Blur");
        CrosshairIndicatorSettings.enabled = isEnabled("Crosshair Indicator");
        RescaleSettings.enabled = isEnabled("Rescale");
        HitBoxSettings.enabled = isEnabled("HitBox");
        FreeLookSettings.enabled = isEnabled("Free Look");
        HealthIndicatorsSettings.enabled = isEnabled("Health Indicators");
        NoFriendlyFireSettings.enabled = isEnabled("No Friendly Fire");
        config.save();
    }
                                                                                               }

