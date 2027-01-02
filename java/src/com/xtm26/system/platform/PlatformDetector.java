package com.xtm26.system.platform;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.system.loader.LibrarySettings;

public final class PlatformDetector {
    public enum Platform {
        Linux,
        Termux,
        Windows,
        Mac,
        Other
    }

    private enum Resource {
        System,
        Config,
        Platform,
        PlatformDetector
    }

    private enum Setting {
        NameProperty,
        WindowsName,
        MacName,
        LinuxName,
        TermuxVariable,
        PrefixVariable,
        TermuxPackage,
        TerminalDevice
    }

    private static final ConfigLoader.Config Settings = LibrarySettings.Load(Resource.System, Resource.Config, Resource.Platform, Resource.PlatformDetector);

    private PlatformDetector() {
    }

    public static Platform Current() {
        var Name = System.getProperty(Settings.Text(Setting.NameProperty), Symbol.Empty);
        if (Name.startsWith(Settings.Text(Setting.WindowsName))) {
            return Platform.Windows;
        }
        if (Name.startsWith(Settings.Text(Setting.MacName))) {
            return Platform.Mac;
        }
        if (IsTermux()) {
            return Platform.Termux;
        }
        return Name.startsWith(Settings.Text(Setting.LinuxName)) ? Platform.Linux : Platform.Other;
    }

    public static boolean IsWindows() {
        return Current() == Platform.Windows;
    }

    public static boolean IsTerminal() {
        var Device = System.console();
        return Device != null && Device.isTerminal();
    }

    public static File TerminalDevice() {
        return new File(Settings.Text(Setting.TerminalDevice));
    }

    public static boolean HasTerminalDevice() {
        try (var _ = new FileInputStream(TerminalDevice())) {
            return true;
        } catch (IOException _) {
            return false;
        }
    }

    public static boolean CanEncode(CharSequence Text) {
        return System.out.charset().newEncoder().canEncode(Text);
    }

    private static boolean IsTermux() {
        var Package = Settings.Text(Setting.TermuxPackage);
        var Prefix = System.getenv(Settings.Text(Setting.PrefixVariable));
        return System.getenv(Settings.Text(Setting.TermuxVariable)) != null
            || (Prefix != null && Prefix.contains(Package));
    }
}
