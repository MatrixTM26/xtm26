package com.xtm26.string.character.escape;

import module java.base;

public final class Escape {

    public static final String NewLine = "\n";
    public static final String CarriageReturn = "\r";
    public static final String Tab = "\t";
    public static final String Backspace = "\b";
    public static final String Bell = "\007";
    public static final String Control = "\033";
    public static final String ControlSequence = Control + "[";
    public static final String StyleTerminator = "m";
    public static final String Reset = ControlSequence + "0m";
    public static final String CursorHome = ControlSequence + "H";
    public static final String ClearScreen = ControlSequence + "2J";
    public static final String ClearScrollback = ControlSequence + "3J";
    public static final String ClearLine = ControlSequence + "2K";
    public static final String HideCursor = ControlSequence + "?25l";
    public static final String ShowCursor = ControlSequence + "?25h";

    public static final Pattern Sequence = Pattern.compile("\033\\[[0-?]*[ -/]*[@-~]|\033\\][^\007\033]*(\007|\033\\\\)");

    private Escape() {}

    public static String Style(String Code) {
        return ControlSequence + Code + StyleTerminator;
    }

    public static String CursorUp(int Lines) {
        return ControlSequence + Lines + "A";
    }

    public static String Strip(String Text) {
        return Sequence.matcher(Text).replaceAll("");
    }
}
