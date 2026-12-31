package com.xtm26.stdio.output;

import module java.base;

import com.xtm26.string.character.escape.Escape;
import com.xtm26.system.loader.ConfigLoader;
import com.xtm26.system.terminal.ansi.AnsiSupport;

public record TerminalColor(List<String> Codes) {
    private enum Resource {
        Stdio,
        Config,
        Output,
        Terminal,
        TerminalColor
    }

    private enum Setting {
        CombineSeparator,
        CodePattern,
        HexPattern,
        TrueColorFormat
    }

    private static final ConfigLoader.Config Palette = ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Output, Resource.Terminal, Resource.TerminalColor);

    public static TerminalColor Of(String Names) {
        var Separator = Pattern.quote(Palette.Text(Setting.CombineSeparator));
        return new TerminalColor(Arrays.stream(Names.split(Separator))
            .map(Name -> Resolve(Name.strip()))
            .filter(Code -> !Code.isEmpty())
            .toList());
    }

    public static TerminalColor From(ConfigLoader.Config Settings, Enum<?> Key) {
        return Of(Settings.Text(Key));
    }

    public String Paint(String Text) {
        if (Codes.isEmpty() || Text.isEmpty() || !AnsiSupport.IsEnabled()) {
            return Text;
        }
        var Start = Escape.Style(Codes);
        return Start + Text.replace(Escape.Reset, Escape.Reset + Start) + Escape.Reset;
    }

    private static String Resolve(String Name) {
        if (Name.isEmpty() || Name.matches(Palette.Text(Setting.CodePattern))) {
            return Name;
        }
        if (Name.matches(Palette.Text(Setting.HexPattern))) {
            var Value = Integer.parseInt(Name.substring(1), 16);
            return Palette.Text(Setting.TrueColorFormat)
                .formatted(Value >> 16, (Value >> 8) & 0xFF, Value & 0xFF);
        }
        var Named = Palette.Values().getProperty(Name.toLowerCase(Locale.ROOT));
        if (Named == null) {
            throw Palette.Invalid(Name, null);
        }
        return Named.strip();
    }
}
