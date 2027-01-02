package com.xtm26.stdio.output;

import module java.base;

import com.xtm26.stdio.output.border.BorderCanvas;
import com.xtm26.stdio.output.border.BorderColor;
import com.xtm26.stdio.output.border.BorderFrame;
import com.xtm26.stdio.output.border.BorderStyle;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.string.character.width.DisplayWidth;
import com.xtm26.string.character.width.TextAlign;
import com.xtm26.system.loader.LibrarySettings;

public final class TerminalOutputTable {
    private enum Resource {
        Stdio,
        Config,
        Output,
        Terminal,
        TerminalOutputTable
    }

    private enum Setting {
        ContentAlign
    }

    private TerminalOutputTable() {
    }

    public static BorderFrame DefaultFrame() {
        var Settings = LibrarySettings.Load(Resource.Stdio, Resource.Config, Resource.Output, Resource.Terminal, Resource.TerminalOutputTable);
        return BorderFrame.Default().Aligned(Settings.Choice(Setting.ContentAlign, TextAlign.class));
    }

    public static void Print(List<String> Headers, List<List<String>> Rows, BorderFrame Frame) {
        IO.println(Render(Headers, Rows, Frame));
    }

    public static String Render(List<String> Headers, List<List<String>> Rows, BorderFrame Frame) {
        if (Headers.isEmpty()) {
            return Symbol.Empty;
        }
        var Canvas = new BorderCanvas(Frame, Headers.size());
        var Widths = Fit(Natural(Headers, Rows), Canvas.Room());

        Canvas.Heading(Frame.Title(), BorderColor.TitleColor);
        Canvas.Rule(BorderStyle.Part.TopLeft, BorderStyle.Part.TopJoin, BorderStyle.Part.TopRight, Widths);
        Canvas.Row(Headers, Widths, BorderColor.HeaderColor);
        Canvas.Rule(BorderStyle.Part.LeftJoin, BorderStyle.Part.Cross, BorderStyle.Part.RightJoin, Widths);
        Rows.forEach(Row -> Canvas.Row(Row, Widths, BorderColor.ContentColor));
        Canvas.Rule(BorderStyle.Part.BottomLeft, BorderStyle.Part.BottomJoin, BorderStyle.Part.BottomRight, Widths);
        Canvas.Heading(Frame.Caption(), BorderColor.CaptionColor);
        return Canvas.Render();
    }

    private static int[] Natural(List<String> Headers, List<List<String>> Rows) {
        return IntStream.range(0, Headers.size())
            .map(Column -> Stream.concat(Stream.of(Headers), Rows.stream())
                .filter(Row -> Column < Row.size())
                .flatMap(Row -> Objects.toString(Row.get(Column), Symbol.Empty).lines())
                .mapToInt(DisplayWidth::Of)
                .reduce(1, Math::max))
            .toArray();
    }

    private static int[] Fit(int[] Natural, int Room) {
        var Widths = Natural.clone();
        while (Arrays.stream(Widths).sum() > Room) {
            var Widest = IntStream.range(0, Widths.length)
                .reduce(0, (Best, Index) -> Widths[Index] > Widths[Best] ? Index : Best);
            if (Widths[Widest] <= 1) {
                return Widths;
            }
            Widths[Widest]--;
        }

        var Total = Arrays.stream(Widths).sum();
        var Extra = Room - Total;
        for (var Index = 0; Index < Widths.length; Index++) {
            Widths[Index] += Extra * Widths[Index] / Total;
        }
        var Rest = Room - Arrays.stream(Widths).sum();
        for (var Index = 0; Index < Rest; Index++) {
            Widths[Index % Widths.length]++;
        }
        return Widths;
    }
}
