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
     * Проверяет лицензию для указанного плагина, используя ключ из plugins/BladeCore/config.yml.
     * Если ключ неверный или не указан — выключает сервер.
     */
    public static boolean verifyPlugin(Plugin plugin) {
        BladeCorePlugin core = BladeCorePlugin.getInstance();
        if (core == null || !core.isLicensed()) {
            Bukkit.shutdown();
            return false;
        }

        String key = core.getConfig().getString("license-key", "").trim();
        if (key.isEmpty()) {
            core.shutdownWithError("Лицензионный ключ не указан для плагина " + plugin.getName() + "!");
            return false;
        }

        LicenseClient.VerifyResult result = LicenseClient.verify(plugin.getName(), key, Bukkit.getPort());
        if (!result.valid()) {
            core.shutdownWithError("Ошибка лицензии для " + plugin.getName() + ": " + result.message());
            return false;
        }

        return true;
    }
}
