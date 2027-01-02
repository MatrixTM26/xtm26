package com.xtm26.system.terminal.ansi;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.system.foreign.NativeFunction;
import com.xtm26.system.loader.LibrarySettings;
import com.xtm26.system.platform.PlatformDetector;
import com.xtm26.system.terminal.console.WindowsConsole;

public final class AnsiSupport {
    public enum Mode {
        Auto,
        Always,
        Never
    }

    private enum Resource {
        System,
        Config,
        Terminal,
        Ansi,
        AnsiSupport
    }

    private enum Setting {
        ColorMode,
        NoColorVariable,
        TermVariable,
        DumbTerminal,
        WindowsVariables,
        GetModeFunction,
        SetModeFunction,
        VirtualTerminalFlag
    }

    private static final ConfigLoader.Config Settings = LibrarySettings.Load(Resource.System, Resource.Config, Resource.Terminal, Resource.Ansi, Resource.AnsiSupport);

    private static volatile Mode Selected = Settings.Choice(Setting.ColorMode, Mode.class);
    private static Boolean WindowsReady;

    private AnsiSupport() {
    }

    public static void Use(Mode Value) {
        Selected = Value;
    }

    public static boolean IsEnabled() {
        return switch (Selected) {
            case Always -> true;
            case Never -> false;
            case Auto -> Detect();
        };
    }

    private static boolean Detect() {
        if (System.getenv(Settings.Text(Setting.NoColorVariable)) != null || !PlatformDetector.IsTerminal()) {
            return false;
        }
        if (PlatformDetector.IsWindows()) {
            return HasWindowsSupport();
        }
        return !Settings.Text(Setting.DumbTerminal).equals(System.getenv(Settings.Text(Setting.TermVariable)));
    }

    private static synchronized boolean HasWindowsSupport() {
        if (WindowsReady == null) {
            WindowsReady = false;
            WindowsReady = EnableVirtualTerminal()
                || Settings.Items(Setting.WindowsVariables).stream().anyMatch(Name -> System.getenv(Name) != null);
        }
        return WindowsReady;
    }

    private static boolean EnableVirtualTerminal() {
        var Device = WindowsConsole.Output();
        var Reader = WindowsConsole.Function(Settings.Text(Setting.GetModeFunction), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS));
        var Writer = WindowsConsole.Function(Settings.Text(Setting.SetModeFunction), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_INT));
        if (Device.isEmpty() || Reader.isEmpty() || Writer.isEmpty()) {
            return false;
        }
        try (var Memory = Arena.ofConfined()) {
            var State = Memory.allocate(ValueLayout.JAVA_INT);
            if ((int) NativeFunction.Call(Reader.get(), Device.get(), State) == 0) {
                return false;
            }
            var Flags = State.get(ValueLayout.JAVA_INT, 0) | Settings.Number(Setting.VirtualTerminalFlag);
            return (int) NativeFunction.Call(Writer.get(), Device.get(), Flags) != 0;
        }
    }
}
