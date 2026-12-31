package com.xtm26.stdio.output.border;

import com.xtm26.stdio.output.ColorScheme;
import com.xtm26.string.character.width.TextAlign;
import com.xtm26.system.loader.ConfigLoader;

public record BorderFrame(BorderStyle Style, ColorScheme<BorderColor> Colors, BorderTitle Title, BorderTitle Caption, BorderSpacing Margin, BorderSpacing Padding, TextAlign ContentAlign, int MaximumWidth) {
    private enum Resource {
        Stdio,
        Config,
        Output,
        Terminal,
        TerminalOutputFrame
    }

    private enum Setting {
        Style,
        Title,
        TitleAlign,
        Caption,
        CaptionAlign,
        ContentAlign,
        Margin,
        Padding,
        MaximumWidth
    }

    public static BorderFrame Default() {
        return From(Defaults());
    }

    public static BorderFrame From(ConfigLoader.Config Custom) {
        var Settings = Custom.Over(Defaults());
        return new BorderFrame(Settings.Choice(Setting.Style, BorderStyle.class), ColorScheme.From(Settings, BorderColor.class), new BorderTitle(Settings.Text(Setting.Title), Settings.Choice(Setting.TitleAlign, TextAlign.class)), new BorderTitle(Settings.Text(Setting.Caption), Settings.Choice(Setting.CaptionAlign, TextAlign.class)), BorderSpacing.From(Settings, Setting.Margin), BorderSpacing.From(Settings, Setting.Padding), Settings.Choice(Setting.ContentAlign, TextAlign.class), Settings.Number(Setting.MaximumWidth));
    }

    public BorderFrame Titled(String Text) {
        return Titled(Text, Title.Align());
    }

    public BorderFrame Titled(String Text, TextAlign Align) {
        var Value = new BorderTitle(Text, Align);
        return new BorderFrame(Style, Colors, Value, Caption, Margin, Padding, ContentAlign, MaximumWidth);
    }

    public BorderFrame Captioned(String Text) {
        return Captioned(Text, Caption.Align());
    }

    public BorderFrame Captioned(String Text, TextAlign Align) {
        var Value = new BorderTitle(Text, Align);
        return new BorderFrame(Style, Colors, Title, Value, Margin, Padding, ContentAlign, MaximumWidth);
    }

    public BorderFrame Styled(BorderStyle Value) {
        return new BorderFrame(Value, Colors, Title, Caption, Margin, Padding, ContentAlign, MaximumWidth);
    }

    public BorderFrame Colored(BorderColor Part, String Names) {
        var Value = Colors.With(Part, Names);
        return new BorderFrame(Style, Value, Title, Caption, Margin, Padding, ContentAlign, MaximumWidth);
    }

    public BorderFrame Aligned(TextAlign Value) {
        return new BorderFrame(Style, Colors, Title, Caption, Margin, Padding, Value, MaximumWidth);
    }

    public BorderFrame Margined(BorderSpacing Value) {
        return new BorderFrame(Style, Colors, Title, Caption, Value, Padding, ContentAlign, MaximumWidth);
    }

    public BorderFrame Padded(BorderSpacing Value) {
        return new BorderFrame(Style, Colors, Title, Caption, Margin, Value, ContentAlign, MaximumWidth);
    }

    public BorderFrame Limited(int Width) {
        return new BorderFrame(Style, Colors, Title, Caption, Margin, Padding, ContentAlign, Width);
    }

    static ConfigLoader.Config Defaults() {
        return ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Output, Resource.Terminal, Resource.TerminalOutputFrame);
    }
}
