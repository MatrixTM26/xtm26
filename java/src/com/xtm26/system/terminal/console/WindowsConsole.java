package com.xtm26.system.terminal.console;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.system.foreign.NativeFunction;
import com.xtm26.system.loader.LibrarySettings;

public final class WindowsConsole {
    private enum Resource {
        System,
        Config,
        Terminal,
        Console,
        WindowsConsole
    }

    private enum Setting {
        Library,
        HandleFunction,
        OutputHandle
    }

    private static final ConfigLoader.Config Settings = LibrarySettings.Load(Resource.System, Resource.Config, Resource.Terminal, Resource.Console, Resource.WindowsConsole);

    private WindowsConsole() {
    }

    public static Optional<MethodHandle> Function(String Name, FunctionDescriptor Descriptor) {
        return NativeFunction.Find(Settings.Text(Setting.Library), Name, Descriptor);
    }

    public static Optional<MemorySegment> Output() {
        return Function(Settings.Text(Setting.HandleFunction), FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.JAVA_INT))
            .map(Handle -> (MemorySegment) NativeFunction.Call(Handle, Settings.Number(Setting.OutputHandle)));
    }
}
