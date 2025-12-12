import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarFile;

public class PluginManager {
    private final ConfigManager config;
    private final List<String> loadedPlugins = new ArrayList<>();

    public PluginManager(ConfigManager config) {
        this.config = config;
    }

    public void loadPlugins() {
        if (!config.getBoolean("plugins.enabled", true)) {
            LoggerUtil.info("Plugin system is disabled in config.yml");
            return;
        }

        String pluginFolder = config.getString("plugins.folder", "plugins");
        File folder = new File(pluginFolder);

        if (!folder.exists()) {
            folder.mkdirs();
            LoggerUtil.info("Created plugins folder: " + pluginFolder);
            return;
        }

        List<String> enabledPlugins = config.getStringList("plugins.enabled-plugins");
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".jar"));

        if (files == null || files.length == 0) {
            LoggerUtil.info("No plugins found in " + pluginFolder);
            return;
        }

        LoggerUtil.info("Loading plugins from " + pluginFolder + "...");

        for (File file : files) {
            String pluginName = file.getName().replace(".jar", "");

            if (!enabledPlugins.isEmpty() && !enabledPlugins.contains(pluginName)) {
                LoggerUtil.info("Skipping disabled plugin: " + pluginName);
                continue;
            }

            try {
                loadPlugin(file);
                loadedPlugins.add(pluginName);
                LoggerUtil.info("Loaded plugin: " + pluginName);
            } catch (Exception e) {
                LoggerUtil.error("Failed to load plugin " + pluginName + ": " + e.getMessage());
            }
        }

        LoggerUtil.info("Loaded " + loadedPlugins.size() + " plugin(s)");
    }

    private void loadPlugin(File file) throws Exception {
        URL url = file.toURI().toURL();
        URLClassLoader classLoader = new URLClassLoader(new URL[]{url}, getClass().getClassLoader());

        // Try to find and load main class
        try (JarFile jarFile = new JarFile(file)) {
            var manifest = jarFile.getManifest();
            if (manifest != null) {
                String mainClass = manifest.getMainAttributes().getValue("Main-Class");
                if (mainClass != null) {
                    Class<?> clazz = classLoader.loadClass(mainClass);
                    Object instance = clazz.getDeclaredConstructor().newInstance();

                    // Call onEnable if it exists
                    try {
                        var method = clazz.getMethod("onEnable");
                        method.invoke(instance);
                    } catch (NoSuchMethodException ignored) {
                        // Plugin doesn't have onEnable method
                    }
                }
            }
        }
    }

    public void reloadPlugins() {
        unloadPlugins();
        loadPlugins();
    }

    public void unloadPlugins() {
        loadedPlugins.clear();
        LoggerUtil.info("Unloaded all plugins");
    }

    public List<String> getLoadedPlugins() {
        return new ArrayList<>(loadedPlugins);
    }
}
