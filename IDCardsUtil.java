package eternalpolar.spigot.idcard.Tools;

import java.io.File;
import java.util.logging.Level;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Stores ID cards by player name. Uses '/' as the YAML path separator so that
 * Floodgate names such as ".Steve" are saved and read back unchanged.
 */
public class IDCardsUtil {
    private final JavaPlugin plugin;
    private final File file;
    private YamlConfiguration data;
    private long lastModified;

    public IDCardsUtil(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "idcards.yml");
        if (!file.exists()) {
            plugin.saveResource("idcards.yml", false);
        }
        load();
    }

    private void load() {
        YamlConfiguration fresh = new YamlConfiguration();
        fresh.options().pathSeparator('/');
        try {
            fresh.load(file);
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Could not read idcards.yml", e);
            // Never continue with empty data, or the next save would wipe the file.
            if (data == null) {
                throw new IllegalStateException("Could not read idcards.yml", e);
            }
            return;
        }
        data = fresh;
        lastModified = file.lastModified();
    }

    public void reloadIfModified() {
        if (file.lastModified() != lastModified) {
            load();
        }
    }

    private int read(String name) {
        if (data.isInt(name + "/id")) return data.getInt(name + "/id");
        return data.isInt(name) ? data.getInt(name) : 0;
    }

    public boolean hasPlayerId(String name) {
        reloadIfModified();
        return data.isInt(name + "/id") || data.isInt(name);
    }

    public int getPlayerId(String name) {
        reloadIfModified();
        return read(name);
    }

    public boolean isIdUsed(int id) {
        reloadIfModified();
        for (String name : data.getKeys(false)) {
            if (read(name) == id) return true;
        }
        return false;
    }

    public void addPlayerId(String name, int id) {
        if (isIdUsed(id)) return;
        data.set(name + "/id", id);
        saveConfig();
    }

    public boolean removePlayerId(String name) {
        if (!hasPlayerId(name)) return false;
        data.set(name, null);
        return saveConfig();
    }

    public boolean saveConfig() {
        try {
            data.save(file);
            lastModified = file.lastModified();
            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save idcards.yml", e);
            return false;
        }
    }

    public void shutdown() {
        // Nothing to stop: saves happen immediately.
    }
}
