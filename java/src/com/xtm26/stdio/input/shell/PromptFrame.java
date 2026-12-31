package com.xtm26.stdio.input.shell;

import module java.base;

import com.xtm26.stdio.output.ColorScheme;
import com.xtm26.system.loader.ConfigLoader;

public record PromptFrame(String Title, String Note, Map<PromptSymbol, String> Symbols, ColorScheme<PromptColor> Colors) {
    private enum Resource {
        Stdio,
        Config,
        Input,
        TerminalShellPrompt
    }

    private enum Setting {
        Title,
        Note
    }

    public PromptFrame {
        Symbols = Collections.unmodifiableMap(Symbols);
    }

    public static PromptFrame Default() {
        return From(Defaults());
    }

    public static PromptFrame From(ConfigLoader.Config Custom) {
        var Settings = Custom.Over(Defaults());
        var Symbols = new EnumMap<PromptSymbol, String>(PromptSymbol.class);
        for (var Part : PromptSymbol.values()) {
            Symbols.put(Part, Settings.Text(Part));
        }
        return new PromptFrame(Settings.Text(Setting.Title), Settings.Text(Setting.Note), Symbols, ColorScheme.From(Settings, PromptColor.class));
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
        var Line = new StringBuilder(Mark(PromptSymbol.Top));
        if (!Title.isEmpty()) {
            Line.append(Segment(PromptSymbol.TitleOpen, PromptColor.TitleColor, Title, PromptSymbol.TitleClose));
        }
        if (!Title.isEmpty() && !Note.isEmpty()) {
            Line.append(Mark(PromptSymbol.Separator));
        }
        if (!Note.isEmpty()) {
            Line.append(Segment(PromptSymbol.NoteOpen, PromptColor.NoteColor, Note, PromptSymbol.NoteClose));
        }
        return Symbols.get(PromptSymbol.Middle).isEmpty()
            ? List.of(Line.toString())
            : List.of(Line.toString(), Mark(PromptSymbol.Middle));
    }

    public String Prefix() {
        return Mark(PromptSymbol.Input);
    }

    private String Segment(PromptSymbol Open, PromptColor Part, String Text, PromptSymbol Close) {
        return Mark(Open) + Colors.Paint(Part, Text) + Mark(Close);
    }

    private String Mark(PromptSymbol Part) {
        return Colors.Paint(PromptColor.SymbolColor, Symbols.get(Part));
    }

    public static ConfigLoader.Config Defaults() {
        return ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Input, Resource.TerminalShellPrompt);
    }
}
