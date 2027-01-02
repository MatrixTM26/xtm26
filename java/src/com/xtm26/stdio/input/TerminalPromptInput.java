package com.xtm26.stdio.input;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.stdio.output.Logger;
import com.xtm26.stdio.output.TerminalColor;
import com.xtm26.string.character.escape.Escape;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.string.character.width.DisplayWidth;
import com.xtm26.system.exception.ExceptionHandler;
import com.xtm26.system.loader.LibrarySettings;
import com.xtm26.system.platform.PlatformDetector;
import com.xtm26.system.signal.keyboard.KeyPressReader;
import com.xtm26.system.terminal.ansi.AnsiSupport;
import com.xtm26.system.terminal.window.Clear;
import com.xtm26.system.terminal.window.WindowSizeDetector;

public final class TerminalPromptInput {
    private enum Resource {
        Stdio,
        Config,
        Input,
        TerminalPromptInput
    }

    private enum Setting {
        PromptSuffix,
        PromptColor,
        DefaultFormat,
        YesWords,
        NoWords,
        YesHint,
        NoHint,
        MaximumAttempts,
        InvalidMessage,
        RangeMessage,
        SelectHint,
        SelectColor,
        HintColor,
        NumberPrompt,
        CancelKeys,
        SecretFormat
    }

    private static final ConfigLoader.Config Settings = LibrarySettings.Load(Resource.Stdio, Resource.Config, Resource.Input, Resource.TerminalPromptInput);

    private TerminalPromptInput() {
    }

    public static Optional<String> Ask(String Prompt) {
        return ReadLine(Label(Prompt));
    }

    static Optional<String> ReadLine(String Prefix) {
        try {
            return Optional.ofNullable(IO.readln(Prefix));
        } catch (IOError Failure) {
            ExceptionHandler.Handle(Failure);
            return Optional.empty();
        }
    }

    public static String Ask(String Prompt, String Fallback) {
        return Ask(Settings.Text(Setting.DefaultFormat).formatted(Prompt, Fallback))
            .map(String::strip)
            .filter(Answer -> !Answer.isEmpty())
            .orElse(Fallback);
    }

    public static OptionalInt AskNumber(String Prompt, int Minimum, int Maximum) {
        return AskUntil(Prompt, Answer -> Parse(Answer).filter(Number -> Number >= Minimum && Number <= Maximum), Settings.Text(Setting.RangeMessage), Minimum, Maximum)
            .map(OptionalInt::of)
            .orElseGet(OptionalInt::empty);
    }

    public static boolean Confirm(String Prompt, boolean Fallback) {
        var Hint = Settings.Text(Fallback ? Setting.YesHint : Setting.NoHint);
        return AskUntil(Prompt + Symbol.Space + Hint, Answer -> Decide(Answer.toLowerCase(Locale.ROOT), Fallback), Settings.Text(Setting.InvalidMessage))
            .orElse(false);
    }

    private static <T> Optional<T> AskUntil(String Prompt, Function<String, Optional<T>> Reader, String Warning, Object... Arguments) {
        for (var Attempt = 0; Attempt < Settings.Number(Setting.MaximumAttempts); Attempt++) {
            var Answer = Ask(Prompt);
            if (Answer.isEmpty()) {
                break;
            }
            var Result = Reader.apply(Answer.get().strip());
            if (Result.isPresent()) {
                return Result;
            }
            Logger.Warn(Warning, Arguments);
        }
        return Optional.empty();
    }

    private static Optional<Integer> Parse(String Answer) {
        try {
            return Optional.of(Integer.parseInt(Answer));
        } catch (NumberFormatException Failure) {
            ExceptionHandler.Trace(Failure);
            return Optional.empty();
        }
    }

    private static Optional<Boolean> Decide(String Answer, boolean Fallback) {
        if (Answer.isEmpty()) {
            return Optional.of(Fallback);
        }
        if (Settings.Items(Setting.YesWords).contains(Answer)) {
            return Optional.of(true);
        }
        return Settings.Items(Setting.NoWords).contains(Answer) ? Optional.of(false) : Optional.empty();
    }

    public static Optional<char[]> AskSecret(String Prompt) {
        var Device = System.console();
        if (Device == null || !Device.isTerminal()) {
            return Ask(Prompt).map(String::toCharArray);
        }
        try {
            return Optional.ofNullable(Device.readPassword(Settings.Text(Setting.SecretFormat), Label(Prompt)));
        } catch (IOError Failure) {
            ExceptionHandler.Handle(Failure);
            return Optional.empty();
        }
    }

    public static OptionalInt Select(String Prompt, List<String> Options) {
        if (Options.isEmpty()) {
            return OptionalInt.empty();
        }
        if (AnsiSupport.IsEnabled()) {
            var Reader = KeyPressReader.Open();
            if (Reader.isPresent()) {
                try (var Keys = Reader.get()) {
                    return SelectByArrow(Prompt, Options, Keys);
                }
            }
        }
        return SelectByNumber(Prompt, Options);
    }

    private static OptionalInt SelectByArrow(String Prompt, List<String> Options, KeyPressReader Keys) {
        var Window = WindowSizeDetector.Detect();
        var Selection = TerminalColor.From(Settings, Setting.SelectColor);
        var Marker = Marker();
        var Indent = Symbol.Space.repeat(DisplayWidth.Of(Marker));
        var Room = Math.max(Window.Columns() - DisplayWidth.Of(Marker) - 2, 1);
        var Visible = Math.clamp(Window.Rows() - 3, 1, Options.size());
        var Selected = 0;
        var First = 0;

        IO.println(Label(Prompt) + TerminalColor.From(Settings, Setting.HintColor).Paint(Settings.Text(Setting.SelectHint)));
        while (true) {
            First = Math.clamp(First, Math.max(Selected - Visible + 1, 0), Selected);
            for (var Index = First; Index < First + Visible; Index++) {
                var Text = DisplayWidth.Truncate(Options.get(Index).replace(Escape.NewLine, Symbol.Space), Room);
                IO.println(Index == Selected
                    ? Selection.Paint(Marker + Symbol.Space + Text)
                    : Indent + Symbol.Space + Text);
            }
            var Press = Keys.Read();
            switch (Press.Type()) {
                case Up -> Selected = Math.floorMod(Selected - 1, Options.size());
                case Down -> Selected = (Selected + 1) % Options.size();
                case Home -> Selected = 0;
                case End -> Selected = Options.size() - 1;
                case Enter -> {
                    return OptionalInt.of(Selected);
                }
                case Escape, Interrupt -> {
                    return OptionalInt.empty();
                }
                case Text -> {
                    if (Settings.Items(Setting.CancelKeys).contains(Press.Value())) {
                        return OptionalInt.empty();
                    }
                }
                    default -> {
                    }
            }
            Clear.Above(Visible);
        }
    }

    private static OptionalInt SelectByNumber(String Prompt, List<String> Options) {
        IO.println(Prompt);
        for (var Index = 0; Index < Options.size(); Index++) {
            IO.println(Symbol.Space + (Index + 1) + Symbol.Dot + Symbol.Space + Options.get(Index));
        }
        var Choice = AskNumber(Settings.Text(Setting.NumberPrompt), 1, Options.size());
        return Choice.isPresent() ? OptionalInt.of(Choice.getAsInt() - 1) : OptionalInt.empty();
    }

    private static String Marker() {
        return PlatformDetector.CanEncode(Symbol.Pointer) ? Symbol.Pointer : Symbol.Dash;
    }

    private static String Label(String Prompt) {
        return TerminalColor.From(Settings, Setting.PromptColor).Paint(Prompt) + Settings.Text(Setting.PromptSuffix);
    }
}
