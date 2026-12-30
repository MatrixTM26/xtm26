package com.xtm26.stdio.output;

import com.xtm26.string.character.escape.Escape;
import com.xtm26.system.loader.ConfigLoader;
import com.xtm26.system.terminal.ansi.AnsiSupport;

public final class TerminalColor {

    public enum Color { Default, Black, Red, Green, Yellow, Blue, Magenta, Cyan, White, Gray, Bold, Dim }

    private enum Resource { Stdio, Config, Output, Terminal, TerminalColor }

    private static final ConfigLoader.Config Settings = ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Output, Resource.Terminal, Resource.TerminalColor);

    private TerminalColor() {}

    public static String Paint(Color Choice, String Text) {
        if (Choice == Color.Default || Text.isEmpty() || !AnsiSupport.IsEnabled()) {
            return Text;
        }
        return Escape.Style(Settings.Text(Choice)) + Text + Escape.Reset;
    }
}
