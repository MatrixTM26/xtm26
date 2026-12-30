package com.xtm26.stdio.output;

import module java.base;

import com.xtm26.string.character.escape.Escape;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.system.loader.ConfigLoader;
import com.xtm26.system.terminal.ansi.AnsiSupport;

public record TerminalColor(String Code) {

    private enum Resource { Stdio, Config, Output, Terminal, TerminalColor }

    private enum Setting { CodePattern, HexPattern, TrueColorFormat }

    private static final ConfigLoader.Config Palette = ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Output, Resource.Terminal, Resource.TerminalColor);

    public static TerminalColor Of(String Names) {
        return new TerminalColor(Arrays.stream(Names.split(Pattern.quote(Symbol.Plus))).map(Name -> Resolve(Name.strip())).filter(Value -> !Value.isEmpty()).collect(Collectors.joining(Symbol.Semicolon)));
    }

    public String Paint(String Text) {
        if (Code.isEmpty() || Text.isEmpty() || !AnsiSupport.IsEnabled()) {
            return Text;
        }
        return Escape.Style(Code) + Text + Escape.Reset;
    }

    private static String Resolve(String Name) {
        if (Name.isEmpty() || Name.matches(Palette.Text(Setting.CodePattern))) {
            return Name;
        }
        if (Name.matches(Palette.Text(Setting.HexPattern))) {
            var Value = Integer.parseInt(Name.substring(1), 16);
            return Palette.Text(Setting.TrueColorFormat).formatted(Value >> 16, (Value >> 8) & 0xFF, Value & 0xFF);
        }
        var Named = Palette.Values().getProperty(Name.toLowerCase(Locale.ROOT));
        if (Named == null) {
            throw Palette.Invalid(Name, null);
        }
        return Named.strip();
    }
}
