package ru.bladecore;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

/**
 * Публичный API для ваших платных плагинов.
 * Добавьте depend: [BladeCore] в plugin.yml и вызовите BladeCoreAPI.verifyPlugin(this) в onEnable().
 */
public final class BladeCoreAPI {

    private BladeCoreAPI() {
    }

    /**
     * Проверяет, активирована ли лицензия BladeCore.
     * Если лицензия не подтверждена — выключает сервер и возвращает false.
     */
    public static boolean verifyPlugin(Plugin plugin) {
        BladeCorePlugin core = BladeCorePlugin.getInstance();
        if (core == null || !core.isLicensed()) {
            if (core != null) {
                core.shutdownWithError("Плагин " + plugin.getName() + " не может работать без активной лицензии BladeCore!");
            } else {
                Bukkit.shutdown();
            }
            return false;
        }
        return true;
    }
}
