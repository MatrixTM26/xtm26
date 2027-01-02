package com.xtm26.system.signal.window;

import module java.base;

import com.xtm26.system.loader.LibrarySettings;
import com.xtm26.system.signal.SignalBinding;
import com.xtm26.system.terminal.window.WindowSizeDetector;

public final class WindowResizeSignal {
    private enum Resource {
        System,
        Config,
        Signal,
        Window,
        WindowResizeSignal
    }

    private enum Setting {
        SignalName
    }

    private WindowResizeSignal() {
    }

    public static SignalBinding.Registration Register(Consumer<WindowSizeDetector.WindowSize> Action) {
        var Settings = LibrarySettings.Load(Resource.System, Resource.Config, Resource.Signal, Resource.Window, Resource.WindowResizeSignal);
        return SignalBinding.Bind(Settings.Text(Setting.SignalName), () -> Action.accept(WindowSizeDetector.Detect()));
    }
}
