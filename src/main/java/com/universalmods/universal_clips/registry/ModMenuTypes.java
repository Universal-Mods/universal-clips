package com.universalmods.universal_clips.registry;

import com.universalmods.universal_clips.UniversalClips;
import com.universalmods.universal_clips.menu.AutoClipperMenu;
import com.universalmods.universal_clips.menu.ClipMarketMenu;
import com.universalmods.universal_clips.menu.ClipSimulatorMenu;
import com.universalmods.universal_clips.menu.ProbeLauncherMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, UniversalClips.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<AutoClipperMenu>> AUTO_CLIPPER =
            MENUS.register("auto_clipper", () -> IMenuTypeExtension.create(AutoClipperMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ClipMarketMenu>> CLIP_MARKET =
            MENUS.register("clip_market", () -> IMenuTypeExtension.create(ClipMarketMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ClipSimulatorMenu>> CLIP_SIMULATOR =
            MENUS.register("clip_simulator", () -> IMenuTypeExtension.create(ClipSimulatorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ProbeLauncherMenu>> PROBE_LAUNCHER =
            MENUS.register("probe_launcher", () -> IMenuTypeExtension.create(ProbeLauncherMenu::new));

    private ModMenuTypes() {
    }

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
