package fr.alessdevita.devlibfx.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ThemeDetector {

    public static String getOSTheme() {
        final String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return getWindowsTheme();
        } else if (os.contains("mac")) {
            return getMacOSTheme();
        } else if (os.contains("nix") || os.contains("nux") || os.contains("aix")) {
            return getLinuxTheme();
        }
        return "Unknown OS";
    }

    public static String getWindowsTheme() {
        try {
            final ProcessBuilder builder = new ProcessBuilder(
                    "powershell.exe",
                    "-Command",
                    "(Get-ItemProperty -Path HKCU:\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize).AppsUseLightTheme");
            builder.redirectErrorStream(true);
            final Process process = builder.start();
            final BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            if (line != null) {
                final int themeValue = Integer.parseInt(line.trim());
                return themeValue == 1 ? "Light" : "Dark";
            }
        } catch (final Exception e) {
            e.printStackTrace();
        }
        return "Unknown";
    }

    public static String getMacOSTheme() {
        try {
            final ProcessBuilder builder = new ProcessBuilder("defaults", "read", "-g", "AppleInterfaceStyle");
            builder.redirectErrorStream(true);
            final Process process = builder.start();
            final BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            return (line != null && line.equals("Dark")) ? "Dark" : "Light";
        } catch (final Exception e) {
            e.printStackTrace();
        }
        return "Unknown";
    }

    public static String getLinuxTheme() {
        try {
            final ProcessBuilder builder = new ProcessBuilder("gsettings", "get", "org.gnome.desktop.interface", "gtk-theme");
            builder.redirectErrorStream(true);
            final Process process = builder.start();
            final BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            if (line != null) {
                return line.toLowerCase().contains("dark") ? "Dark" : "Light";
            }
        } catch (final Exception e) {
            e.printStackTrace();
        }
        return "Unknown";
    }
}