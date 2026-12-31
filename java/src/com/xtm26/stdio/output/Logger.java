package com.xtm26.stdio.output;

import module java.base;

import com.xtm26.string.character.escape.Escape;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.system.loader.ConfigLoader;
import com.xtm26.system.terminal.TerminalWriter;

public final class Logger {
    public enum Level {
        Verbose,
        Debug,
        Info,
        Warn,
        Error
    }

    private enum Resource {
        Stdio,
        Config,
        Output,
        Logger
    }

    private enum Setting {
        Level,
        Verbose,
        ConsoleTime,
        FileEnable,
        FilePath,
        TimeFormat,
        ColorBracket,
        ColorVerbose,
        ColorDebug,
        ColorInfo,
        ColorWarn,
        ColorError,
        LineToken
    }

    private static final ConfigLoader.Config Settings = ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Output, Resource.Logger, Resource.Logger);

    private static volatile Level Minimum = Settings.Choice(Setting.Level, Level.class);
    private static volatile boolean Detailed = Settings.Flag(Setting.Verbose);
    private static volatile String Target = Settings.Flag(Setting.FileEnable)
        ? Settings.Text(Setting.FilePath)
        : Symbol.Empty;

    private Logger() {
    }

    public static void SetLevel(Level Value) {
        Minimum = Value;
        Detailed = Detailed || Value == Level.Verbose;
    }

    public static void SetFile(String Location) {
        Target = Location;
    }

    private static boolean IsVisible(Level Value) {
        return Value == Level.Verbose ? Detailed : Value.compareTo(Minimum) >= 0;
    }

    public static void Verbose(String Message, Object... Arguments) {
        Emit(Level.Verbose, Message, Arguments);
    }

    public static void Debug(String Message, Object... Arguments) {
        Emit(Level.Debug, Message, Arguments);
    }

    public static void Info(String Message, Object... Arguments) {
        Emit(Level.Info, Message, Arguments);
    }

    public static void Warn(String Message, Object... Arguments) {
        Emit(Level.Warn, Message, Arguments);
    }

    public static void Error(String Message, Object... Arguments) {
        Emit(Level.Error, Message, Arguments);
    }

    public static void Custom(String Text, Object... Arguments) {
        TerminalWriter.Write(Format(Text, Arguments));
    }

    public static void CustomDelay(String Text, Duration Delay) {
        Custom(Text);
        try {
            Thread.sleep(Delay);
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
    }

    private static synchronized void Emit(Level Current, String Message, Object[] Arguments) {
        if (!IsVisible(Current)) {
            return;
        }
        var Text = Format(Message, Arguments);
        var Tag = Current.name().toUpperCase(Locale.ROOT);
        var Time = Bracketed(Timestamp()) + Symbol.Space;
        var Bracket = TerminalColor.From(Settings, Setting.ColorBracket);

        IO.println((Settings.Flag(Setting.ConsoleTime) ? Time : Symbol.Empty)
            + Bracket.Paint(Symbol.LeftSquareBracket)
            + TerminalColor.From(Settings, ColorOf(Current)).Paint(Tag)
            + Bracket.Paint(Symbol.RightSquareBracket)
            + Symbol.Space + Text);

        if (!Target.isEmpty()) {
            Store(Time + Bracketed(Tag) + Symbol.Space + Escape.Strip(Text));
        }
    }

    private static Setting ColorOf(Level Current) {
        return switch (Current) {
            case Verbose -> Setting.ColorVerbose;
            case Debug -> Setting.ColorDebug;
            case Info -> Setting.ColorInfo;
            case Warn -> Setting.ColorWarn;
            case Error -> Setting.ColorError;
        };
    }

    private static String Bracketed(String Text) {
        return Symbol.LeftSquareBracket + Text + Symbol.RightSquareBracket;
    }

    private static String Timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(Settings.Text(Setting.TimeFormat)));
    }

    private static String Format(String Message, Object... Arguments) {
        if (Arguments.length == 0) {
            return Message.replace(Settings.Text(Setting.LineToken), System.lineSeparator());
        }
        try {
            return Message.formatted(Arguments);
        } catch (IllegalFormatException Failure) {
            return Message + Symbol.Space + Bracketed(Failure.getMessage());
        }
    }

    private static void Store(String Line) {
        try {
            var Location = Path.of(Target).toAbsolutePath();
            Files.createDirectories(Location.getParent());
            Files.writeString(Location, Line + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException | IllegalArgumentException | SecurityException Failure) {
            IO.println(TerminalColor.From(Settings, Setting.ColorError).Paint(Bracketed(Failure.getClass().getSimpleName()))
                + Symbol.Space + Failure.getMessage());
        }
    }
}
