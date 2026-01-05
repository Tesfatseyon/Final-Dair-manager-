package service;

import javafx.scene.Scene;

import java.util.prefs.Preferences;

public class ThemeService {
    private final Scene scene;
    private final Preferences prefs = Preferences.userNodeForPackage(ThemeService.class);

    public ThemeService(Scene scene) { this.scene = scene; }

    public void apply(String theme) {
        scene.getStylesheets().clear();
        scene.getStylesheets().add(getClass().getResource("/css/" + theme + ".css").toExternalForm());
        prefs.put("theme", theme);
    }

    public void restore() {
        apply(prefs.get("theme", "light"));
    }

    public String current() {
        return prefs.get("theme", "light");
    }
}
