package com.quantumclient.module;

import com.quantumclient.module.modules.combat.*;
import com.quantumclient.module.modules.misc.*;
import com.quantumclient.module.modules.movement.*;
import com.quantumclient.module.modules.render.*;
import com.quantumclient.module.modules.world.*;

import javax.swing.text.View;
import java.util.ArrayList;

import java.util.List;

public class ModuleManager {
    private static final List<Module> modules = new ArrayList<>();    private static ModuleManager instance;

    public void init() {
        System.out.println("QuantumClient | ModuleManager.init() - adding modules...");
        //COMBAT
        modules.add(new KillAuraModule());
        modules.add(new AimAssistModule());
        modules.add(new ClickAuraModule());
        modules.add(new BowAimbotModule());
        modules.add(new CriticalsModule());
        modules.add(new FightBotModule());
        modules.add(new CrystalAuraModule());
        modules.add(new AutoTotemModule());
        modules.add(new AntiKnockbackModule());
        modules.add(new ReachModule());
        modules.add(new ArrowDmgModule());
        modules.add(new AutoArmorModule());
        modules.add(new AutoPotionModule());
        modules.add(new AntiCactusModule());
        modules.add(new AutoMaceModule());
        modules.add(new TriggerBotModule());
        modules.add(new AutoAppleModule());
        modules.add(new AnchorAuraModule());
        modules.add(new StrafeModule());
        modules.add(new AntiAimModule());

        //VISUALS
        modules.add(new ChestESPModule());
        modules.add(new BaseFinderModule());
        modules.add(new AllESPModule());
        modules.add(new BlockESPModule());
        modules.add(new HealthTagsModule());
        modules.add(new NameTagsModule());
        modules.add(new AntiWobbleModule());
        modules.add(new SkeletonESPModule());
        modules.add(new CameraDistanceModule());
        modules.add(new FreecamModule());
        modules.add(new NoHurtCamModule());
        modules.add(new PortalESPModule());
        modules.add(new ChestStealerModule());
        modules.add(new NoOverlayModule());
        modules.add(new BreadcrumbsModule());
        modules.add(new ShulkerESPModule());
        modules.add(new ViewmodelModule());
        modules.add(new AttackTrailModule());

        //MOVEMENT
        modules.add(new FlightModule());
        modules.add(new NoFallModule());
        modules.add(new JesusModule());
        modules.add(new AntiAfkModule());
        modules.add(new AntiHungerModule());
        modules.add(new AutoWalkModule());
        modules.add(new BedrockEscapeModule());
        modules.add(new AirWalkModule());
        modules.add(new BoatFlyModule());
        modules.add(new BlinkModule());
        modules.add(new BunnyHopModule());
        modules.add(new FastLadderModule());
        modules.add(new HighJumpModule());
        modules.add(new SpiderModule());
        modules.add(new InvWalkModule());
        modules.add(new SpeedModule());
        modules.add(new ClickTPModule());
        modules.add(new SnowShoeModule());
        modules.add(new ElytraFlyModule());
        modules.add(new NoSlowDownModule());
        modules.add(new StepModule());

        //WORLD
        modules.add(new FullbrightModule());
        modules.add(new AirPlaceModule());
        modules.add(new AutoLeaveModule());
        modules.add(new AutoReconnectModule());
        modules.add(new AutoRespawnModule());
        modules.add(new AutoChatModule());
        modules.add(new FastBreakModule());
        modules.add(new FastPlaceModule());
        modules.add(new XRayModule());
        modules.add(new ScaffoldModule());
        modules.add(new AutoToolModule());
        modules.add(new NukerModule());
        modules.add(new WeatherControlModule());
        modules.add(new TimeDetectorModule());
        modules.add(new AmbienceModule());
        modules.add(new InventoryViewerModule());
        modules.add(new AutoTreeModule());
        modules.add(new AutoMineModule());

        //MISC
        modules.add(new ClickGUIModule());
        modules.add(new NotificationsControlModule());
        modules.add(new WatermarkModule());
        modules.add(new ServerInfoModule());
        modules.add(new EnabledModulesModule());
        modules.add(new RadarModule());
        modules.add(new ArmorHUDModule());
        modules.add(new AntiPacketKickModule());
        modules.add(new NameProtectModule());
        //DiscordRPCModule rpc = new DiscordRPCModule();
        //rpc.toggle();
        //modules.add(rpc);

        System.out.println("QuantumClient | Added modules: " + modules.size());
        for (Module m : modules) {

            System.out.println(" - " + m.getName() + " (KEY: " + m.getKeyBind() + ")");
        }
    }
    public Module getModuleByName(String name) {
        return modules.stream()
                .filter(m -> m.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
    public static <T extends Module> T getModule(Class<T> moduleClass) {
        for (Module module : modules) {
            if (moduleClass.isAssignableFrom(module.getClass())) {
                return (T) module;
            }
        }
        return null;
    }
    public List<Module> getEnabledModules() {
        List<Module> enabled = new ArrayList<>();
        for (Module m : modules) {
            if (m.isEnabled()) {
                enabled.add(m);
            }
        }
        return enabled;
    }
    public Module getModuleByClass(Class<? extends Module> clazz) {
        for (Module m : modules) {
            if (m.getClass() == clazz) return m;
        }
        return null;
    }
    public ModuleManager() {
        instance = this;
    }
    public static ModuleManager getInstance() {
        return instance;
    }
    public List<Module> getModules() { return modules; }
    public List<Module> getModulesByCategory(Module.Category category) {
        List<Module> result = new ArrayList<>();
        for (Module module : modules) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return result;
    }
}
