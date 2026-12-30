package com.xtm26.stdio.output.border;

import module java.base;

import com.xtm26.stdio.output.TerminalColor;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.string.character.width.DisplayWidth;
import com.xtm26.system.loader.ConfigLoader;
import com.xtm26.system.terminal.window.WindowSizeDetector;

public final class BorderCanvas {

    private enum Resource { Stdio, Config, Output, Terminal, TerminalOutputFrame }

    private enum Setting { MaximumWidth, MinimumWidth }

    private final BorderFrame Frame;
    private final String Glyphs;
    private final List<String> Lines = new ArrayList<>();
    private final int Count;
    private final int Width;
    private final int Indent;
    private final int Before;
    private final int After;

    public BorderCanvas(BorderFrame Frame, int Count) {
        var Settings = ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Output, Resource.Terminal, Resource.TerminalOutputFrame);
        var Screen = WindowSizeDetector.Detect().Columns();
        var Margin = Frame.Margin();
        var Maximum = Settings.Number(Setting.MaximumWidth);
        var Free = Math.max(Screen - Margin.Left() - Margin.Right(), Math.min(Screen, Settings.Number(Setting.MinimumWidth)));

        this.Frame = Frame;
        this.Glyphs = Frame.Style().Glyphs();
        this.Count = Count;
        this.Width = Math.max(Maximum > 0 ? Math.min(Free, Maximum) : Free, Count * 2 + 1);
        this.Indent = Math.clamp(Screen - Width, 0, Margin.Left());

        var Padded = Count * (Frame.Padding().Left() + Frame.Padding().Right() + 2) + 1 <= Width;
        this.Before = Padded ? Frame.Padding().Left() : 0;
        this.After = Padded ? Frame.Padding().Right() : 0;
    }

    public int Room() {
        return Width - Count - 1 - Count * (Before + After);
    }

    public void Heading(BorderTitle Label, TerminalColor Color) {
        if (!Label.Text().isEmpty()) {
            var Text = Color.Paint(DisplayWidth.Truncate(Label.Text(), Width));
            Lines.add(DisplayWidth.Fill(Text, Width, Label.Align()).stripTrailing());
        }
    }

    public void Rule(BorderStyle.Part Start, BorderStyle.Part Join, BorderStyle.Part End, int... Widths) {
        var Line = Glyph(BorderStyle.Part.Horizontal);
        var Body = Arrays.stream(Widths).mapToObj(Cell -> Line.repeat(Cell + Before + After)).collect(Collectors.joining(Glyph(Join)));
        Lines.add(Paint(Glyph(Start) + Body + Glyph(End)));
    }

    public void Edge(BorderStyle.Part Start, BorderStyle.Part End, BorderTitle Label, TerminalColor Color) {
        var Inner = Width - 2;
        if (Label.Text().isEmpty() || Inner < 5) {
            Rule(Start, BorderStyle.Part.Horizontal, End, Room());
            return;
        }
        var Line = Glyph(BorderStyle.Part.Horizontal);
        var Text = Symbol.Space + DisplayWidth.Truncate(Label.Text(), Inner - 4) + Symbol.Space;
        var Free = Inner - DisplayWidth.Of(Text);
        var Lead = Label.Align().Before(Free - 2) + 1;
        Lines.add(Paint(Glyph(Start) + Line.repeat(Lead)) + Color.Paint(Text) + Paint(Line.repeat(Free - Lead) + Glyph(End)));
    }

    public void Row(List<String> Cells, int[] Widths, TerminalColor Color) {
        var Wrapped = IntStream.range(0, Widths.length).mapToObj(Column -> (Column < Cells.size() ? Objects.toString(Cells.get(Column), Symbol.Empty) : Symbol.Empty).lines().flatMap(Line -> DisplayWidth.Wrap(Line, Widths[Column]).stream()).toList()).toList();
        var Height = Wrapped.stream().mapToInt(List::size).reduce(1, Math::max);
        var Side = Paint(Glyph(BorderStyle.Part.Vertical));

        for (var Index = 0; Index < Height; Index++) {
            var Line = new StringJoiner(Side, Side, Side);
            for (var Column = 0; Column < Widths.length; Column++) {
                var Text = Index < Wrapped.get(Column).size() ? Wrapped.get(Column).get(Index) : Symbol.Empty;
                Line.add(Symbol.Space.repeat(Before) + DisplayWidth.Fill(Color.Paint(Text), Widths[Column], Frame.ContentAlign()) + Symbol.Space.repeat(After));
            }
            Lines.add(Line.toString());
        }
    }

    public void Blank(int Height, int[] Widths) {
        for (var Index = 0; Index < Height; Index++) {
            Row(List.of(), Widths, Frame.Colors().Content());
        }
    }

    public String Render() {
        var Gap = Symbol.Space.repeat(Indent);
        return Stream.of(Collections.nCopies(Frame.Margin().Top(), Symbol.Empty), Lines.stream().map(Gap::concat).toList(), Collections.nCopies(Frame.Margin().Bottom(), Symbol.Empty)).flatMap(List::stream).collect(Collectors.joining(System.lineSeparator()));
    }

    private String Glyph(BorderStyle.Part Item) {
        return String.valueOf(Glyphs.charAt(Item.ordinal()));
    }

    private String Paint(String Text) {
        return Frame.Colors().Line().Paint(Text);
    }
}
