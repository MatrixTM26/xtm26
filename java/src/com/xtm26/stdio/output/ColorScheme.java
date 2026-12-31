package com.xtm26.stdio.output;

import module java.base;

import com.xtm26.system.loader.ConfigLoader;

public record ColorScheme<T extends Enum<T>>(Map<T, TerminalColor> Colors) {
    public ColorScheme {
        Colors = Collections.unmodifiableMap(Colors);
    }

    public static <T extends Enum<T>> ColorScheme<T> From(ConfigLoader.Config Settings, Class<T> Parts) {
        var Colors = new EnumMap<T, TerminalColor>(Parts);
        for (var Part : Parts.getEnumConstants()) {
            Colors.put(Part, TerminalColor.From(Settings, Part));
        }
        return new ColorScheme<>(Colors);
    }

    public ColorScheme<T> With(T Part, String Names) {
        var Copy = new HashMap<>(Colors);
        Copy.put(Part, TerminalColor.Of(Names));
        return new ColorScheme<>(Copy);
    }

    public TerminalColor Get(T Part) {
        return Colors.get(Part);
    }

    public String Paint(T Part, String Text) {
        return Get(Part).Paint(Text);
    }
}
