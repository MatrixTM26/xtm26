package com.xtm26.stdio.output.border;

import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.string.character.width.TextAlign;
import com.xtm26.system.loader.ConfigLoader;

public record BorderFrame(BorderStyle Style, BorderColor Colors, BorderTitle Title, BorderTitle Caption, BorderSpacing Margin, BorderSpacing Padding, TextAlign ContentAlign) {

    private enum Resource { Stdio, Config, Output, Terminal, TerminalOutputFrame }

    private enum Setting { Style, TitleAlign, CaptionAlign, ContentAlign, Margin, Padding }

    public static BorderFrame Default() {
        var Settings = ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Output, Resource.Terminal, Resource.TerminalOutputFrame);
        return new BorderFrame(Settings.Choice(Setting.Style, BorderStyle.class), BorderColor.From(Settings), new BorderTitle(Symbol.Empty, Settings.Choice(Setting.TitleAlign, TextAlign.class)), new BorderTitle(Symbol.Empty, Settings.Choice(Setting.CaptionAlign, TextAlign.class)), BorderSpacing.From(Settings, Setting.Margin), BorderSpacing.From(Settings, Setting.Padding), Settings.Choice(Setting.ContentAlign, TextAlign.class));
    }

    public BorderFrame Titled(String Text) {
        var Value = new BorderTitle(Text, Title.Align());
        return new BorderFrame(Style, Colors, Value, Caption, Margin, Padding, ContentAlign);
    }

    public BorderFrame Captioned(String Text) {
        var Value = new BorderTitle(Text, Caption.Align());
        return new BorderFrame(Style, Colors, Title, Value, Margin, Padding, ContentAlign);
    }

    public BorderFrame Styled(BorderStyle Value) {
        return new BorderFrame(Value, Colors, Title, Caption, Margin, Padding, ContentAlign);
    }

    public BorderFrame Colored(BorderColor Value) {
        return new BorderFrame(Style, Value, Title, Caption, Margin, Padding, ContentAlign);
    }

    public BorderFrame Aligned(TextAlign Value) {
        return new BorderFrame(Style, Colors, Title, Caption, Margin, Padding, Value);
    }
}
