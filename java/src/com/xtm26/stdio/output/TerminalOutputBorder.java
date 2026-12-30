package com.xtm26.stdio.output;

import module java.base;

import com.xtm26.stdio.output.border.BorderCanvas;
import com.xtm26.stdio.output.border.BorderFrame;
import com.xtm26.stdio.output.border.BorderStyle;

public final class TerminalOutputBorder {

    private TerminalOutputBorder() {}

    public static void Print(String Title, String Content) {
        Print(Content, BorderFrame.Default().Titled(Title));
    }

    public static void Print(String Content, BorderFrame Frame) {
        IO.println(Render(Content, Frame));
    }

    public static String Render(String Content, BorderFrame Frame) {
        var Canvas = new BorderCanvas(Frame, 1);
        var Widths = new int[] {Canvas.Room()};
        var Colors = Frame.Colors();

        Canvas.Edge(BorderStyle.Part.TopLeft, BorderStyle.Part.TopRight, Frame.Title(), Colors.Title());
        Canvas.Blank(Frame.Padding().Top(), Widths);
        Canvas.Row(List.of(Content), Widths, Colors.Content());
        Canvas.Blank(Frame.Padding().Bottom(), Widths);
        Canvas.Edge(BorderStyle.Part.BottomLeft, BorderStyle.Part.BottomRight, Frame.Caption(), Colors.Caption());
        return Canvas.Render();
    }
}
