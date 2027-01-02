package com.xtm26.stdio.input.shell;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.stdio.output.ColorScheme;
import com.xtm26.system.loader.LibrarySettings;
import com.xtm26.system.platform.PlatformDetector;
import com.xtm26.system.platform.SessionInfo;

public record PromptFrame(String Title, String Note, Map<PromptSymbol, String> Symbols, ColorScheme<PromptColor> Colors) {
    private enum Resource {
        Stdio,
        Config,
        Input,
        TerminalShellPrompt
    }

    private enum Setting {
        HostMark,
        HostMarkFallback,
        TopFallback,
        MiddleFallback,
        InputFallback,
        RootMark,
        RootSymbolColor,
        RootTitleColor,
        RootMarkColor
    }

    public PromptFrame {
        Symbols = Collections.unmodifiableMap(Symbols);
    }

    public static PromptFrame Default() {
        var Settings = Defaults();
        var Symbols = new EnumMap<PromptSymbol, String>(PromptSymbol.class);
        for (var Part : PromptSymbol.values()) {
            Symbols.put(Part, Settings.Text(Part));
        }
        Symbols.put(PromptSymbol.Top, Encodable(Settings, PromptSymbol.Top, Setting.TopFallback));
        Symbols.put(PromptSymbol.Middle, Encodable(Settings, PromptSymbol.Middle, Setting.MiddleFallback));
        Symbols.put(PromptSymbol.Input, Encodable(Settings, PromptSymbol.Input, Setting.InputFallback));

        var Title = SessionInfo.UserName()
            + Encodable(Settings, Setting.HostMark, Setting.HostMarkFallback)
            + SessionInfo.HostName();
        var Frame = new PromptFrame(Title, SessionInfo.Directory(), Symbols, ColorScheme.From(Settings, PromptColor.class));

        return SessionInfo.IsRoot()
            ? Frame.Shaped(PromptSymbol.Mark, Settings.Text(Setting.RootMark))
            .Colored(PromptColor.SymbolColor, Settings.Text(Setting.RootSymbolColor))
            .Colored(PromptColor.TitleColor, Settings.Text(Setting.RootTitleColor))
            .Colored(PromptColor.MarkColor, Settings.Text(Setting.RootMarkColor))
            : Frame;
    }

    public static ConfigLoader.Config Defaults() {
        return LibrarySettings.Load(Resource.Stdio, Resource.Config, Resource.Input, Resource.TerminalShellPrompt);
    }

    public PromptFrame Titled(String Value) {
        return new PromptFrame(Value, Note, Symbols, Colors);
    }

    public PromptFrame Noted(String Value) {
        return new PromptFrame(Title, Value, Symbols, Colors);
    }

    public PromptFrame Colored(PromptColor Part, String Names) {
        return new PromptFrame(Title, Note, Symbols, Colors.With(Part, Names));
    }

    public PromptFrame Shaped(PromptSymbol Part, String Value) {
        var Copy = new HashMap<>(Symbols);
        Copy.put(Part, Value);
        return new PromptFrame(Title, Note, Copy, Colors);
    }

    public List<String> Header() {
        var Line = new StringBuilder(Drawn(PromptSymbol.Top));
        if (!Title.isEmpty()) {
            Line.append(Segment(PromptSymbol.TitleOpen, PromptColor.TitleColor, Title, PromptSymbol.TitleClose));
        }
        if (!Title.isEmpty() && !Note.isEmpty()) {
            Line.append(Drawn(PromptSymbol.Separator));
        }
        if (!Note.isEmpty()) {
            Line.append(Segment(PromptSymbol.NoteOpen, PromptColor.NoteColor, Note, PromptSymbol.NoteClose));
        }
        return Symbols.get(PromptSymbol.Middle).isEmpty()
            ? List.of(Line.toString())
            : List.of(Line.toString(), Drawn(PromptSymbol.Middle));
    }

    public String Prefix() {
        return Drawn(PromptSymbol.Input) + Colors.Paint(PromptColor.MarkColor, Symbols.get(PromptSymbol.Mark));
    }

    private static String Encodable(ConfigLoader.Config Settings, Object Key, Object Fallback) {
        var Value = Settings.Text(Key);
        return PlatformDetector.CanEncode(Value) ? Value : Settings.Text(Fallback);
    }

    private String Segment(PromptSymbol Open, PromptColor Part, String Text, PromptSymbol Close) {
        return Drawn(Open) + Colors.Paint(Part, Text) + Drawn(Close);
    }

    private String Drawn(PromptSymbol Part) {
        return Colors.Paint(PromptColor.SymbolColor, Symbols.get(Part));
    }
}
