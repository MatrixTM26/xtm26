package com.xtm26.string.character.escape;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.system.loader.LibrarySettings;

public final class Escape {
    private enum Resource {
        String,
        Config,
        Character,
        Escape
    }

    private enum Name {
        NewLine,
        CarriageReturn,
        Tab,
        Control,
        SequenceIntroducer,
        ParameterSeparator,
        StyleTerminator,
        ResetCode,
        CursorHome,
        ClearScreen,
        ClearScrollback,
        ClearLine,
        CursorUp,
        CursorLeft,
        SequencePattern
    }

    private static final ConfigLoader.Config Settings = LibrarySettings.Load(Resource.String, Resource.Config, Resource.Character, Resource.Escape, Resource.Escape);

    private static final String ControlSequence =
        Settings.Text(Name.Control) + Settings.Text(Name.SequenceIntroducer);

    public static final String NewLine = Settings.Text(Name.NewLine);
    public static final String CarriageReturn = Settings.Text(Name.CarriageReturn);
    public static final String Tab = Settings.Text(Name.Tab);
    public static final String StyleTerminator = Settings.Text(Name.StyleTerminator);
    public static final String Reset = Style(List.of(Settings.Text(Name.ResetCode)));
    public static final String CursorHome = ControlSequence + Settings.Text(Name.CursorHome);
    public static final String ClearScreen = ControlSequence + Settings.Text(Name.ClearScreen);
    public static final String ClearScrollback = ControlSequence + Settings.Text(Name.ClearScrollback);
    public static final String ClearLine = ControlSequence + Settings.Text(Name.ClearLine);
    public static final Pattern Sequence = Pattern.compile(Settings.Text(Name.SequencePattern));

    private Escape() {
    }

    public static String Style(List<String> Codes) {
        return ControlSequence + String.join(Settings.Text(Name.ParameterSeparator), Codes) + StyleTerminator;
    }

    public static String CursorUp(int Lines) {
        return Move(Name.CursorUp, Lines);
    }

    public static String CursorLeft(int Columns) {
        return Move(Name.CursorLeft, Columns);
    }

    public static String Strip(String Text) {
        return Sequence.matcher(Text).replaceAll(Symbol.Empty);
    }

    private static String Move(Name Direction, int Count) {
        return Count > 0 ? ControlSequence + Count + Settings.Text(Direction) : Symbol.Empty;
    }
}
