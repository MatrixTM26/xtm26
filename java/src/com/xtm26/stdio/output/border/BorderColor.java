package com.xtm26.stdio.output.border;

import module java.base;

import com.xtm26.stdio.output.TerminalColor;
import com.xtm26.system.loader.ConfigLoader;

public record BorderColor(TerminalColor Line, TerminalColor Title, TerminalColor Caption, TerminalColor Header, TerminalColor Content) {

    private enum Setting { LineColor, TitleColor, CaptionColor, HeaderColor, ContentColor }

    public static BorderColor From(ConfigLoader.Config Settings) {
        Function<Setting, TerminalColor> Color = Name -> TerminalColor.Of(Settings.Text(Name));
        return new BorderColor(Color.apply(Setting.LineColor), Color.apply(Setting.TitleColor), Color.apply(Setting.CaptionColor), Color.apply(Setting.HeaderColor), Color.apply(Setting.ContentColor));
    }
}
