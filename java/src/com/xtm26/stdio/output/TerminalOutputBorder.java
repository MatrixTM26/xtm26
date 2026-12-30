package com.xtm26.stdio.output;

import module java.base;

import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.string.character.width.DisplayWidth;
import com.xtm26.system.exception.ConfigException;
import com.xtm26.system.loader.ConfigLoader;
import com.xtm26.system.platform.PlatformDetector;
import com.xtm26.system.terminal.window.WindowSizeDetector;

public final class TerminalOutputBorder {

    public enum Style { Rounded, Square, Heavy, Double, Ascii }

    public enum Align { Left, Center, Right }

    private enum Part { TopLeft, TopRight, BottomLeft, BottomRight, Horizontal, Vertical, TopJoin, BottomJoin, LeftJoin, RightJoin, Cross }

    private enum Resource { Stdio, Config, Output, Terminal, TerminalOutputFrame }

    private enum Setting { Style, BorderColor, TitleColor, TitleAlign, Padding, Expand, MaximumWidth, MinimumWidth }

    private static final ConfigLoader.Config Settings = ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Output, Resource.Terminal, Resource.TerminalOutputFrame);

    public record Frame(String Title, String Caption, Style Border, Align TitleAlign, TerminalColor.Color BorderColor, int Padding, boolean Expand) {

        public static Frame Default() {
            return new Frame(Symbol.Empty, Symbol.Empty, Settings.Choice(Setting.Style, Style.class), Settings.Choice(Setting.TitleAlign, Align.class), Settings.Choice(Setting.BorderColor, TerminalColor.Color.class), Math.max(Settings.Number(Setting.Padding), 0), Settings.Flag(Setting.Expand));
        }

        public Frame Titled(String Value) {
            return new Frame(Value, Caption, Border, TitleAlign, BorderColor, Padding, Expand);
        }

        public Frame Captioned(String Value) {
            return new Frame(Title, Value, Border, TitleAlign, BorderColor, Padding, Expand);
        }

        public Frame Styled(Style Value) {
            return new Frame(Title, Caption, Value, TitleAlign, BorderColor, Padding, Expand);
        }

        public Frame Aligned(Align Value) {
            return new Frame(Title, Caption, Border, Value, BorderColor, Padding, Expand);
        }

        public Frame Colored(TerminalColor.Color Value) {
            return new Frame(Title, Caption, Border, TitleAlign, Value, Padding, Expand);
        }

        public Frame Fitted() {
            return new Frame(Title, Caption, Border, TitleAlign, BorderColor, Padding, false);
        }
    }

    private TerminalOutputBorder() {}

    public static void Print(String Title, String Content) {
        Print(Content, Frame.Default().Titled(Title));
    }

    public static void Print(String Content, Frame Options) {
        IO.println(Render(Content, Options));
    }

    public static String Render(String Content, Frame Options) {
        var Glyphs = Glyphs(Options.Border());
        var Screen = ScreenWidth();
        var Padding = Math.min(Options.Padding(), Math.max((Screen - 3) / 2, 0));
        var Source = Content.isEmpty() ? List.of(Symbol.Empty) : Content.lines().toList();

        var Longest = Source.stream().mapToInt(DisplayWidth::Of).max().orElse(0);
        var Label = Math.max(DisplayWidth.Of(Options.Title()), DisplayWidth.Of(Options.Caption()));
        var Needed = Math.max(Longest + Padding * 2, Label + 4) + 2;
        var Minimum = Math.min(Settings.Number(Setting.MinimumWidth), Screen);
        var Width = Options.Expand() ? Screen : Math.clamp(Needed, Minimum, Screen);
        var Inner = Math.max(Width - 2, 1);
        var Room = Math.max(Inner - Padding * 2, 1);

        var Side = TerminalColor.Paint(Options.BorderColor(), Glyph(Glyphs, Part.Vertical));
        var Gap = Symbol.Space.repeat(Padding);
        var Output = new ArrayList<String>();

        Output.add(Edge(Glyphs, Part.TopLeft, Part.TopRight, Options.Title(), Inner, Options));
        Source.stream().flatMap(Line -> DisplayWidth.Wrap(Line, Room).stream()).forEach(Line -> Output.add(Side + Gap + DisplayWidth.Fill(Line, Room) + Gap + Side));
        Output.add(Edge(Glyphs, Part.BottomLeft, Part.BottomRight, Options.Caption(), Inner, Options));

        return String.join(System.lineSeparator(), Output);
    }

    public static String Table(List<String> Headers, List<List<String>> Rows, Frame Options) {
        var Count = Headers.size();
        if (Count == 0) {
            return Symbol.Empty;
        }
        var Glyphs = Glyphs(Options.Border());
        var Screen = ScreenWidth();
        var Widths = IntStream.range(0, Count).map(Column -> Stream.concat(Stream.of(Headers), Rows.stream()).mapToInt(Row -> DisplayWidth.Of(Cell(Row, Column))).reduce(1, Math::max)).toArray();
        var Padding = Count * (Options.Padding() * 2 + 1) + Count + 1 > Screen ? 0 : Options.Padding();
        var Overhead = Count * Padding * 2 + Count + 1;

        while (Arrays.stream(Widths).sum() + Overhead > Screen) {
            var Widest = IntStream.range(0, Count).reduce(0, (Best, Index) -> Widths[Index] > Widths[Best] ? Index : Best);
            if (Widths[Widest] <= 1) {
                break;
            }
            Widths[Widest]--;
        }

        var Total = Arrays.stream(Widths).sum() + Overhead;
        var Output = new ArrayList<String>();
        if (!Options.Title().isEmpty()) {
            var Title = DisplayWidth.Truncate(Options.Title(), Total);
            var Left = Math.max((Total - DisplayWidth.Of(Title)) / 2, 0);
            Output.add(Symbol.Space.repeat(Left) + TerminalColor.Paint(Settings.Choice(Setting.TitleColor, TerminalColor.Color.class), Title));
        }
        Output.add(Rule(Glyphs, Part.TopLeft, Part.TopJoin, Part.TopRight, Widths, Padding, Options));
        Output.addAll(RowLines(Glyphs, Headers, Widths, Padding, Options));
        Output.add(Rule(Glyphs, Part.LeftJoin, Part.Cross, Part.RightJoin, Widths, Padding, Options));
        Rows.forEach(Row -> Output.addAll(RowLines(Glyphs, Row, Widths, Padding, Options)));
        Output.add(Rule(Glyphs, Part.BottomLeft, Part.BottomJoin, Part.BottomRight, Widths, Padding, Options));

        return String.join(System.lineSeparator(), Output);
    }

    public static int ScreenWidth() {
        var Columns = WindowSizeDetector.Detect().Columns();
        var Maximum = Settings.Number(Setting.MaximumWidth);
        return Math.max(Maximum > 0 ? Math.min(Columns, Maximum) : Columns, 4);
    }

    private static String Glyphs(Style Choice) {
        var Value = Settings.Text(Choice);
        if (!PlatformDetector.CanEncode(Value)) {
            Value = Settings.Text(Style.Ascii);
        }
        if (Value.length() != Part.values().length) {
            throw new ConfigException(Settings.Location() + Symbol.Space + Choice.name());
        }
        return Value;
    }

    private static String Glyph(String Glyphs, Part Item) {
        return String.valueOf(Glyphs.charAt(Item.ordinal()));
    }

    private static String Edge(String Glyphs, Part Left, Part Right, String Label, int Inner, Frame Options) {
        var Line = Glyph(Glyphs, Part.Horizontal);
        if (Label.isEmpty() || Inner < 5) {
            return TerminalColor.Paint(Options.BorderColor(), Glyph(Glyphs, Left) + Line.repeat(Inner) + Glyph(Glyphs, Right));
        }
        var Text = Symbol.Space + DisplayWidth.Truncate(Label, Inner - 4) + Symbol.Space;
        var Free = Inner - DisplayWidth.Of(Text);
        var Before = Math.clamp(switch (Options.TitleAlign()) {
            case Left -> 1;
            case Center -> Free / 2;
            case Right -> Free - 1;
        }, 0, Free);
        return TerminalColor.Paint(Options.BorderColor(), Glyph(Glyphs, Left) + Line.repeat(Before)) + TerminalColor.Paint(Settings.Choice(Setting.TitleColor, TerminalColor.Color.class), Text) + TerminalColor.Paint(Options.BorderColor(), Line.repeat(Free - Before) + Glyph(Glyphs, Right));
    }

    private static String Rule(String Glyphs, Part Left, Part Join, Part Right, int[] Widths, int Padding, Frame Options) {
        var Line = Glyph(Glyphs, Part.Horizontal);
        var Body = Arrays.stream(Widths).mapToObj(Width -> Line.repeat(Width + Padding * 2)).collect(Collectors.joining(Glyph(Glyphs, Join)));
        return TerminalColor.Paint(Options.BorderColor(), Glyph(Glyphs, Left) + Body + Glyph(Glyphs, Right));
    }

    private static List<String> RowLines(String Glyphs, List<String> Row, int[] Widths, int Padding, Frame Options) {
        var Cells = IntStream.range(0, Widths.length).mapToObj(Column -> DisplayWidth.Wrap(Cell(Row, Column), Widths[Column])).toList();
        var Height = Cells.stream().mapToInt(List::size).max().orElse(1);
        var Side = TerminalColor.Paint(Options.BorderColor(), Glyph(Glyphs, Part.Vertical));
        var Gap = Symbol.Space.repeat(Padding);

        return IntStream.range(0, Height).mapToObj(Index -> IntStream.range(0, Widths.length).mapToObj(Column -> Gap + DisplayWidth.Fill(Index < Cells.get(Column).size() ? Cells.get(Column).get(Index) : Symbol.Empty, Widths[Column]) + Gap).collect(Collectors.joining(Side, Side, Side))).toList();
    }

    private static String Cell(List<String> Row, int Column) {
        return Column < Row.size() ? Objects.toString(Row.get(Column), Symbol.Empty) : Symbol.Empty;
    }
}
