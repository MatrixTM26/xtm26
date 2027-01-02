package com.xtm26.stdio.input;

import module java.base;

import com.xtm26.stdio.output.TerminalColor;
import com.xtm26.string.character.escape.Escape;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.string.character.width.DisplayWidth;
import com.xtm26.system.signal.keyboard.KeyPressReader;
import com.xtm26.system.terminal.TerminalWriter;
import com.xtm26.system.terminal.ansi.AnsiSupport;
import com.xtm26.system.terminal.window.WindowSizeDetector;

public final class LineEditor {
    private final int Capacity;
    private final List<String> History = new ArrayList<>();

    public LineEditor(int Capacity) {
        this.Capacity = Math.max(Capacity, 0);
    }

    public Optional<String> Read(String Prefix, TerminalColor Color) {
        var Answer = Capture(Prefix, Color);
        Answer.filter(Line -> !Line.isBlank()).ifPresent(this::Remember);
        return Answer;
    }

    private Optional<String> Capture(String Prefix, TerminalColor Color) {
        if (AnsiSupport.IsEnabled()) {
            var Reader = KeyPressReader.Open();
            if (Reader.isPresent()) {
                try (var Keys = Reader.get()) {
                    return Edit(Keys, Prefix, Color);
                }
            }
        }
        return TerminalPromptInput.ReadLine(Prefix);
    }

    private Optional<String> Edit(KeyPressReader Keys, String Prefix, TerminalColor Color) {
        var Letters = new ArrayList<String>();
        var Draft = Symbol.Empty;
        var Position = History.size();
        var Cursor = 0;
        var Room = Math.max(WindowSizeDetector.Detect().Columns() - DisplayWidth.Of(Prefix) - 1, 1);

        while (true) {
            Draw(Prefix, Color, Letters, Cursor, Room);
            var Press = Keys.Read();
            switch (Press.Type()) {
                case Text -> Letters.add(Cursor++, Press.Value());
                case Backspace -> {
                    if (Cursor > 0) {
                        Letters.remove(--Cursor);
                    }
                }
                case Delete -> {
                    if (Cursor < Letters.size()) {
                        Letters.remove(Cursor);
                    }
                }
                case Left -> Cursor = Math.max(Cursor - 1, 0);
                case Right -> Cursor = Math.min(Cursor + 1, Letters.size());
                case Home -> Cursor = 0;
                case End -> Cursor = Letters.size();
                case Up, Down -> {
                    if (Position == History.size()) {
                        Draft = String.join(Symbol.Empty, Letters);
                    }
                    var Step = Press.Type() == KeyPressReader.Key.Up ? -1 : 1;
                    Position = Math.clamp(Position + Step, 0, History.size());
                    var Recalled = Position == History.size() ? Draft : History.get(Position);
                    Letters.clear();
                    Recalled.codePoints().mapToObj(Character::toString).forEach(Letters::add);
                    Cursor = Letters.size();
                }
                case Enter -> {
                    return Finish(Prefix, Color, Letters, Optional.of(String.join(Symbol.Empty, Letters)));
                }
                case Interrupt -> {
                    return Finish(Prefix, Color, Letters, Optional.of(Symbol.Empty));
                }
                case EndOfInput -> {
                    if (Letters.isEmpty()) {
                        return Finish(Prefix, Color, Letters, Optional.empty());
                    }
                }
                    default -> {
                    }
            }
        }
    }

    private void Remember(String Line) {
        if (!History.isEmpty() && History.getLast().equals(Line)) {
            return;
        }
        History.add(Line);
        while (History.size() > Capacity) {
            History.removeFirst();
        }
    }

    private static Optional<String> Finish(String Prefix, TerminalColor Color, List<String> Letters, Optional<String> Result) {
        Redraw(Prefix, Color.Paint(String.join(Symbol.Empty, Letters)));
        TerminalWriter.Write(System.lineSeparator());
        return Result;
    }

    private static void Draw(String Prefix, TerminalColor Color, List<String> Letters, int Cursor, int Room) {
        var Start = 0;
        while (Width(Letters, Start, Cursor) > Room) {
            Start++;
        }
        var Stop = Cursor;
        while (Stop < Letters.size() && Width(Letters, Start, Stop + 1) <= Room) {
            Stop++;
        }
        Redraw(Prefix, Color.Paint(String.join(Symbol.Empty, Letters.subList(Start, Stop))));
        TerminalWriter.Write(Escape.CursorLeft(Width(Letters, Cursor, Stop)));
    }

    private static void Redraw(String Prefix, String Text) {
        TerminalWriter.Write(Escape.CarriageReturn + Escape.ClearLine + Prefix + Text);
    }

    private static int Width(List<String> Letters, int Start, int Stop) {
        return DisplayWidth.Of(String.join(Symbol.Empty, Letters.subList(Start, Stop)));
    }
}
