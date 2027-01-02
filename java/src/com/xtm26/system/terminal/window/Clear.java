package com.xtm26.system.terminal.window;

import com.xtm26.string.character.escape.Escape;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.system.loader.LibrarySettings;
import com.xtm26.system.platform.PlatformDetector;
import com.xtm26.system.process.ProcessRunner;
import com.xtm26.system.terminal.TerminalWriter;
import com.xtm26.system.terminal.ansi.AnsiSupport;

public final class Clear {
    private enum Resource {
        System,
        Config,
        Terminal,
        Window,
        Clear
    }

    private enum Setting {
        UnixCommand,
        WindowsCommand
    }

    private Clear() {
    }

    public static void Screen() {
        if (!PlatformDetector.IsTerminal()) {
            return;
        }
        if (AnsiSupport.IsEnabled()) {
            TerminalWriter.Write(Escape.CursorHome + Escape.ClearScreen + Escape.ClearScrollback);
            return;
        }
        var Settings = LibrarySettings.Load(Resource.System, Resource.Config, Resource.Terminal, Resource.Window, Resource.Clear);
        ProcessRunner.Interact(Settings.Items(
            PlatformDetector.IsWindows() ? Setting.WindowsCommand : Setting.UnixCommand));
    }

    public static void Line() {
        if (!PlatformDetector.IsTerminal()) {
            return;
        }
        if (AnsiSupport.IsEnabled()) {
            TerminalWriter.Write(Escape.CarriageReturn + Escape.ClearLine);
            return;
        }
        var Width = Math.max(WindowSizeDetector.Detect().Columns() - 1, 0);
        TerminalWriter.Write(Escape.CarriageReturn + Symbol.Space.repeat(Width) + Escape.CarriageReturn);
    }

    public static void Above(int Lines) {
        if (!AnsiSupport.IsEnabled()) {
            return;
        }
        for (var Index = 0; Index < Lines; Index++) {
            TerminalWriter.Write(Escape.CursorUp(1) + Escape.ClearLine);
        }
    }
}
