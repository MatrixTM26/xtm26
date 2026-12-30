package com.xtm26.stdio.output.border;

import module java.base;

import com.xtm26.string.naming.KeyName;
import com.xtm26.system.loader.ConfigLoader;

public record BorderSpacing(int Top, int Right, int Bottom, int Left) {

    public BorderSpacing {
        Top = Math.max(Top, 0);
        Right = Math.max(Right, 0);
        Bottom = Math.max(Bottom, 0);
        Left = Math.max(Left, 0);
    }

    public static BorderSpacing From(ConfigLoader.Config Settings, Enum<?> Key) {
        var Sides = Settings.Numbers(Key);
        if (Sides.size() != 4) {
            throw Settings.Invalid(KeyName.Of(Key), null);
        }
        return new BorderSpacing(Sides.get(0), Sides.get(1), Sides.get(2), Sides.get(3));
    }
}
