package ru.bladecore;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class BladeCorePlugin extends JavaPlugin {

    private static BladeCorePlugin instance;
    private boolean licensed = false;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        String key = getConfig().getString("license-key", "").trim();
        if (key.isEmpty()) {
            shutdownWithError("Лицензионный ключ не указан в plugins/BladeCore/config.yml!");
            return;
        }

        LicenseClient.VerifyResult result = LicenseClient.verify("BladeCore", key, Bukkit.getPort());
        if (!result.valid()) {
            shutdownWithError("Ошибка лицензии: " + result.message());
            return;
        }

        licensed = true;
        getLogger().info("Лицензия BladeCore успешно подтверждена!");
    }

    public void shutdownWithError(String reason) {
        getLogger().severe("==========================================");
        getLogger().severe("[BladeCore] " + reason);
        getLogger().severe("[BladeCore] Сервер будет выключен.");
        getLogger().severe("==========================================");
        Bukkit.shutdown();
    }

    public static BladeCorePlugin getInstance() {
        return instance;
    }

    public boolean isLicensed() {
        return licensed;
    }
}
