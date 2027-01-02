package com.xtm26.string.character.symbol;

import com.xtm26.ConfigLoader;
import com.xtm26.system.loader.LibrarySettings;

public final class Symbol {
    private enum Resource {
        String,
        Config,
        Character,
        Symbol
    }

    private enum Name {
        LeftSquareBracket,
        RightSquareBracket,
        LeftCurlyBrace,
        RightCurlyBrace,
        VerticalLine,
        HorizontalLine,
        CircleDot,
        SquareDot,
        Tilde,
        Space,
        Dot,
        Dash,
        Pointer,
        Ellipsis,
        Empty
    }

    private static final ConfigLoader.Config Settings = LibrarySettings.Load(Resource.String, Resource.Config, Resource.Character, Resource.Symbol, Resource.Symbol);

    public static final String LeftSquareBracket = Settings.Text(Name.LeftSquareBracket);
    public static final String RightSquareBracket = Settings.Text(Name.RightSquareBracket);
    public static final String LeftCurlyBrace = Settings.Text(Name.LeftCurlyBrace);
    public static final String RightCurlyBrace = Settings.Text(Name.RightCurlyBrace);
    public static final String VerticalLine = Settings.Text(Name.VerticalLine);
    public static final String HorizontalLine = Settings.Text(Name.HorizontalLine);
    public static final String CircleDot = Settings.Text(Name.CircleDot);
    public static final String SquareDot = Settings.Text(Name.SquareDot);
    public static final String Tilde = Settings.Text(Name.Tilde);
    public static final String Space = Settings.Text(Name.Space);
    public static final String Dot = Settings.Text(Name.Dot);
    public static final String Dash = Settings.Text(Name.Dash);
    public static final String Pointer = Settings.Text(Name.Pointer);
    public static final String Ellipsis = Settings.Text(Name.Ellipsis);
    public static final String Empty = Settings.Text(Name.Empty);

    private Symbol() {
    }
}
