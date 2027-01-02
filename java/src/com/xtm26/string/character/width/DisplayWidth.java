package com.xtm26.string.character.width;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.string.character.escape.Escape;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.system.loader.LibrarySettings;

public final class DisplayWidth {
    private enum Resource {
        String,
        Config,
        Character,
        Width,
        DisplayWidth
    }

    private enum Setting {
        WideRanges,
        RangeSeparator,
        TabWidth
    }

    private record Span(int Start, int End) {
    }

    private static final ConfigLoader.Config Settings = LibrarySettings.Load(Resource.String, Resource.Config, Resource.Character, Resource.Width, Resource.DisplayWidth);

    private static final List<Span> WideSpans = Settings.Items(Setting.WideRanges).stream()
        .map(Item -> Item.split(Pattern.quote(Settings.Text(Setting.RangeSeparator))))
        .map(Parts -> new Span(Integer.parseInt(Parts[0], 16), Integer.parseInt(Parts[1], 16)))
        .toList();

    private DisplayWidth() {
    }

    public static int Of(String Text) {
        return Escape.Strip(Text).codePoints().map(DisplayWidth::OfCodePoint).sum();
    }

    private static int OfCodePoint(int Code) {
        var Type = Character.getType(Code);
        if (Type == Character.NON_SPACING_MARK || Type == Character.ENCLOSING_MARK
            || Type == Character.FORMAT || Type == Character.CONTROL) {
                return 0;
            }
        var Wide = Character.isEmojiPresentation(Code)
            || WideSpans.stream().anyMatch(Item -> Code >= Item.Start() && Code <= Item.End());
        return Wide ? 2 : 1;
    }

    public static String Fill(String Text, int Width, TextAlign Align) {
        var Free = Math.max(Width - Of(Text), 0);
        var Before = Align.Before(Free);
        return Symbol.Space.repeat(Before) + Text + Symbol.Space.repeat(Free - Before);
    }

    public static String Truncate(String Text, int Width) {
        if (Of(Text) <= Width) {
            return Text;
        }
        var Room = Width - Of(Symbol.Ellipsis);
        if (Room <= 0) {
            return Symbol.Ellipsis.substring(0, Math.clamp(Width, 0, Symbol.Ellipsis.length()));
        }
        return CarryStyles(List.of(Split(Text, Room).getFirst())).getFirst() + Symbol.Ellipsis;
    }

    public static List<String> Wrap(String Text, int Width) {
        var Limit = Math.max(Width, 1);
        var Clean = Text.replace(Escape.Tab, Symbol.Space.repeat(Settings.Number(Setting.TabWidth)));
        var Lines = new ArrayList<String>();
        var Line = new StringBuilder();
        var Used = 0;
        var Started = false;

        for (var Word : Clean.split(Symbol.Space, -1)) {
            var Size = Of(Word);
            if (Started && Used + 1 + Size <= Limit) {
                Line.append(Symbol.Space).append(Word);
                Used += 1 + Size;
                continue;
            }
            if (Started) {
                Lines.add(Line.toString());
                Line.setLength(0);
            }
            var Pieces = Split(Word, Limit);
            Lines.addAll(Pieces.subList(0, Pieces.size() - 1));
            Line.append(Pieces.getLast());
            Used = Of(Pieces.getLast());
            Started = true;
        }
        Lines.add(Line.toString());
        return CarryStyles(Lines);
    }

    private static List<String> Split(String Word, int Limit) {
        var Pieces = new ArrayList<String>();
        var Piece = new StringBuilder();
        var Used = 0;
        var Index = 0;
        var Matcher = Escape.Sequence.matcher(Word);

        while (Index < Word.length()) {
            if (Matcher.region(Index, Word.length()).lookingAt()) {
                Piece.append(Matcher.group());
                Index = Matcher.end();
                continue;
            }
            var Code = Word.codePointAt(Index);
            var Size = OfCodePoint(Code);
            if (Used + Size > Limit && Used > 0) {
                Pieces.add(Piece.toString());
                Piece.setLength(0);
                Used = 0;
            }
            Piece.appendCodePoint(Code);
            Used += Size;
            Index += Character.charCount(Code);
        }
        Pieces.add(Piece.toString());
        return Pieces;
    }

    private static List<String> CarryStyles(List<String> Lines) {
        var Result = new ArrayList<String>();
        var Active = Symbol.Empty;
        for (var Line : Lines) {
            var Prefix = Active;
            var Matcher = Escape.Sequence.matcher(Line);
            while (Matcher.find()) {
                var Found = Matcher.group();
                if (Found.equals(Escape.Reset)) {
                    Active = Symbol.Empty;
                } else if (Found.endsWith(Escape.StyleTerminator)) {
                    Active += Found;
                }
            }
            Result.add(Prefix + Line + (Active.isEmpty() ? Symbol.Empty : Escape.Reset));
        }
        return Result;
    }
}
