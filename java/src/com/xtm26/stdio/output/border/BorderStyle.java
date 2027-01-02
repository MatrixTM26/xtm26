package com.xtm26.stdio.output.border;

import com.xtm26.string.naming.KeyName;
import com.xtm26.system.loader.LibrarySettings;
import com.xtm26.system.platform.PlatformDetector;

public enum BorderStyle {
    Rounded,
    Square,
    Heavy,
    Double,
    Ascii,
    Plain;

    public enum Part {
        TopLeft,
        TopRight,
        BottomLeft,
        BottomRight,
        Horizontal,
        Vertical,
        TopJoin,
        BottomJoin,
        LeftJoin,
        RightJoin,
        Cross
    }

    private enum Setting {
        Fallback
    }

    private enum Resource {
        Stdio,
        Config,
        Output,
        Border,
        BorderStyle
    }

    public String Glyphs() {
        var Settings = LibrarySettings.Load(Resource.Stdio, Resource.Config, Resource.Output, Resource.Border, Resource.BorderStyle);
        var Choice = PlatformDetector.CanEncode(Settings.Text(this))
            ? this
            : Settings.Choice(Setting.Fallback, BorderStyle.class);
        var Glyphs = Settings.Text(Choice);
        if (Glyphs.length() != Part.values().length) {
            throw Settings.Invalid(KeyName.Of(Choice), null);
        }
        return Glyphs;
    }
}
