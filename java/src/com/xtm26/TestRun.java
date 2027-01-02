package com.xtm26;

import module java.base;

import com.xtm26.stdio.input.ArgumentParser;
import com.xtm26.stdio.input.TerminalPromptInput;
import com.xtm26.stdio.input.TerminalShellPrompt;
import com.xtm26.stdio.output.HelpPrinter;
import com.xtm26.stdio.output.Logger;
import com.xtm26.stdio.output.TerminalColor;
import com.xtm26.stdio.output.TerminalOutputBorder;
import com.xtm26.stdio.output.TerminalOutputTable;
import com.xtm26.stdio.output.border.BorderColor;
import com.xtm26.stdio.output.border.BorderFrame;
import com.xtm26.stdio.output.border.BorderSpacing;
import com.xtm26.stdio.output.border.BorderStyle;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.string.character.width.TextAlign;
import com.xtm26.string.naming.KeyName;
import com.xtm26.system.exception.ExceptionHandler;
import com.xtm26.system.exception.InputException;
import com.xtm26.system.loader.LibrarySettings;
import com.xtm26.system.platform.PlatformDetector;
import com.xtm26.system.signal.keyboard.KeyPressReader;
import com.xtm26.system.signal.keyboard.KeyboardInterruptSignal;
import com.xtm26.system.signal.window.WindowResizeSignal;
import com.xtm26.system.terminal.ansi.AnsiSupport;
import com.xtm26.system.terminal.window.Clear;
import com.xtm26.system.terminal.window.WindowSizeDetector;

final class TestRun {
    private enum Resource {
        Config,
        TestRun
    }

    private enum Option {
        Help,
        Level,
        Color,
        LogFile
    }

    private enum Demo {
        Help,
        Platform,
        Logger,
        Border,
        Table,
        Prompt,
        Shell,
        Keyboard,
        Signal,
        Clear,
        Failure
    }

    private enum Message {
        Usage,
        HelpTitle,
        MenuTitle,
        ExitLabel,
        UnknownValue,
        PlatformTitle,
        PropertyHeader,
        ValueHeader,
        PlatformLabel,
        TerminalLabel,
        ColorLabel,
        CharsetLabel,
        ColumnsLabel,
        RowsLabel,
        SourceLabel,
        LogVerbose,
        LogDebug,
        LogInfo,
        LogWarn,
        LogError,
        LoadingText,
        LoadingMilliseconds,
        DemoHost,
        DemoPort,
        DemoPercent,
        BorderTitle,
        BorderCaption,
        LongText,
        CustomTitle,
        CustomCaption,
        CustomText,
        CustomStyle,
        CustomAlign,
        CustomLineColor,
        CustomTitleColor,
        CustomContentColor,
        CustomMargin,
        CustomPadding,
        CustomWidth,
        InlineColor,
        InlineWord,
        WideTitle,
        WideText,
        StyleText,
        TableTitle,
        ModuleHeader,
        PurposeHeader,
        TableRows,
        NamePrompt,
        NameDefault,
        NumberPrompt,
        NumberMinimum,
        NumberMaximum,
        SecretPrompt,
        ConfirmPrompt,
        ResultTitle,
        ResultFormat,
        KeyboardHint,
        KeyboardUnsupported,
        KeyFormat,
        QuitKey,
        SignalHint,
        SignalSeconds,
        SignalCaught,
        SignalTimeout,
        SignalUnsupported,
        ResizeFormat,
        Cleared,
        BrokenNumber,
        BatchDemos,
        RowSeparator,
        CellSeparator,
        ShellHint,
        ShellEcho,
        Aliases,
        HelpFile,
        MissingFile
    }

    private final ConfigLoader.Config Text = LibrarySettings.Load(Resource.Config, Resource.TestRun);

    void main(String... Arguments) {
        ExceptionHandler.Install();
        if (!ExceptionHandler.Guard(() -> Start(Arguments))) {
            System.exit(1);
        }
    }

    private void Start(String[] Arguments) {
        var Parsed = ArgumentParser.Parse(Arguments, Text.Items(Message.Aliases), Option.Help);
        Parsed.Find(Option.Level).ifPresent(Value -> Logger.SetLevel(Choose(Value, Logger.Level.class)));
        Parsed.Find(Option.Color).ifPresent(Value -> AnsiSupport.Use(Choose(Value, AnsiSupport.Mode.class)));
        Parsed.Find(Option.LogFile).ifPresent(Location -> {
            Logger.SetFilePath(Location);
            Logger.SetFileEnable(true);
        });

        if (Parsed.Has(Option.Help)) {
            ShowHelp();
        } else if (Parsed.Values().isEmpty() && PlatformDetector.IsTerminal()) {
            Menu();
        } else {
            var Names = Parsed.Values().isEmpty() ? Text.Items(Message.BatchDemos) : Parsed.Values();
            Names.stream().map(Value -> Choose(Value, Demo.class)).toList().forEach(this::Run);
        }
    }

    private void Menu() {
        var Items = Demo.values();
        var Labels = new ArrayList<>(Arrays.stream(Items).map(KeyName::Of).toList());
        Labels.add(Say(Message.ExitLabel));
        while (true) {
            var Choice = TerminalPromptInput.Select(Say(Message.MenuTitle), Labels);
            if (Choice.isEmpty() || Choice.getAsInt() == Items.length) {
                return;
            }
            ExceptionHandler.Guard(() -> Run(Items[Choice.getAsInt()]));
        }
    }

    private void Run(Demo Item) {
        switch (Item) {
            case Help -> ShowHelp();
            case Platform -> ShowPlatform();
            case Logger -> ShowLogger();
            case Border -> ShowBorder();
            case Table -> ShowTable();
            case Prompt -> ShowPrompt();
            case Shell -> ShowShell();
            case Keyboard -> ShowKeyboard();
            case Signal -> ShowSignal();
            case Clear -> ShowClear();
            case Failure -> ShowFailure();
        }
    }

    private void ShowHelp() {
        IO.println(Say(Message.Usage));
        HelpPrinter.Print(Say(Message.HelpTitle), Say(Message.HelpFile), (Object[]) Option.values());
    }

    private void ShowPlatform() {
        var Size = WindowSizeDetector.Detect();
        var Rows = List.of(Row(Message.PlatformLabel, PlatformDetector.Current()), Row(Message.TerminalLabel, PlatformDetector.IsTerminal()), Row(Message.ColorLabel, AnsiSupport.IsEnabled()), Row(Message.CharsetLabel, System.out.charset()), Row(Message.ColumnsLabel, Size.Columns()), Row(Message.RowsLabel, Size.Rows()), Row(Message.SourceLabel, Size.Origin()));
        TerminalOutputTable.Print(List.of(Say(Message.PropertyHeader), Say(Message.ValueHeader)), Rows, TerminalOutputTable.DefaultFrame().Titled(Say(Message.PlatformTitle)));
    }

    private void ShowLogger() {
        if (PlatformDetector.IsTerminal()) {
            Logger.CustomDelay(Say(Message.LoadingText), Duration.ofMillis(Text.Number(Message.LoadingMilliseconds)));
            Clear.Line();
        }
        Logger.Verbose(Say(Message.LogVerbose));
        Logger.Debug(Say(Message.LogDebug));
        Logger.Info(Say(Message.LogInfo), Say(Message.DemoHost), Text.Number(Message.DemoPort));
        Logger.Warn(Say(Message.LogWarn), Text.Number(Message.DemoPercent));
        Logger.Error(Say(Message.LogError), Say(Message.DemoHost));
    }

    private void ShowBorder() {
        var Base = BorderFrame.Default();
        TerminalOutputBorder.Print(Say(Message.LongText), Base.Titled(Say(Message.BorderTitle)).Captioned(Say(Message.BorderCaption)));

        var Custom = Base
            .Titled(Say(Message.CustomTitle), Choose(Say(Message.CustomAlign), TextAlign.class))
            .Captioned(Say(Message.CustomCaption))
            .Styled(Choose(Say(Message.CustomStyle), BorderStyle.class))
            .Colored(BorderColor.LineColor, Say(Message.CustomLineColor))
            .Colored(BorderColor.TitleColor, Say(Message.CustomTitleColor))
            .Colored(BorderColor.ContentColor, Say(Message.CustomContentColor))
            .Margined(BorderSpacing.Of(Text.Numbers(Message.CustomMargin)))
            .Padded(BorderSpacing.Of(Text.Numbers(Message.CustomPadding)))
            .Limited(Text.Number(Message.CustomWidth));
        var Word = TerminalColor.Of(Say(Message.InlineColor)).Paint(Say(Message.InlineWord));
        TerminalOutputBorder.Print(Say(Message.CustomText, Word), Custom);

        TerminalOutputBorder.Print(Say(Message.WideTitle), Say(Message.WideText));
        for (var Style : BorderStyle.values()) {
            TerminalOutputBorder.Print(Say(Message.StyleText, KeyName.Of(Style)), Base.Styled(Style));
        }
    }

    private void ShowTable() {
        var Rows = Arrays.stream(Say(Message.TableRows).split(Pattern.quote(Say(Message.RowSeparator))))
            .map(Line -> Arrays.asList(Line.split(Pattern.quote(Say(Message.CellSeparator)), 2)))
            .toList();
        TerminalOutputTable.Print(List.of(Say(Message.ModuleHeader), Say(Message.PurposeHeader)), Rows, TerminalOutputTable.DefaultFrame().Titled(Say(Message.TableTitle)));
    }

    private void ShowPrompt() {
        var Name = TerminalPromptInput.Ask(Say(Message.NamePrompt), Say(Message.NameDefault));
        var Number = TerminalPromptInput.AskNumber(Say(Message.NumberPrompt), Text.Number(Message.NumberMinimum), Text.Number(Message.NumberMaximum));
        var Length = TerminalPromptInput.AskSecret(Say(Message.SecretPrompt)).map(Value -> Value.length).orElse(0);
        var Confirmed = TerminalPromptInput.Confirm(Say(Message.ConfirmPrompt), true);
        var Chosen = Number.isPresent() ? String.valueOf(Number.getAsInt()) : Symbol.Dash;
        TerminalOutputBorder.Print(Say(Message.ResultTitle), Say(Message.ResultFormat, Name, Chosen, Length, Confirmed));
    }

    private void ShowShell() {
        IO.println(Say(Message.ShellHint));
        new TerminalShellPrompt().Run(Command -> {
            Logger.Info(Say(Message.ShellEcho), Command);
            return true;
        });
    }

    private void ShowKeyboard() {
        var Reader = KeyPressReader.Open();
        if (Reader.isEmpty()) {
            Logger.Warn(Say(Message.KeyboardUnsupported));
            return;
        }
        try (var Keys = Reader.get()) {
            IO.println(Say(Message.KeyboardHint));
            while (true) {
                var Press = Keys.Read();
                if (Press.Type() == KeyPressReader.Key.Escape || Press.Type() == KeyPressReader.Key.Interrupt
                    || Press.Type() == KeyPressReader.Key.EndOfInput
                    || Press.Value().equals(Say(Message.QuitKey))) {
                        return;
                    }
                Logger.Info(Say(Message.KeyFormat), Press.Type(), Press.Value());
            }
        }
    }

    private void ShowSignal() {
        var Seconds = Text.Number(Message.SignalSeconds);
        try (var _ = WindowResizeSignal.Register(
            Size -> Logger.Info(Say(Message.ResizeFormat), Size.Columns(), Size.Rows()));
            var Interrupt = KeyboardInterruptSignal.Watch()) {
                if (!Interrupt.Binding().IsActive()) {
                    Logger.Warn(Say(Message.SignalUnsupported));
                    return;
                }
                Logger.Info(Say(Message.SignalHint), Seconds);
                var Caught = Interrupt.Await(Duration.ofSeconds(Seconds));
                Logger.Info(Say(Caught ? Message.SignalCaught : Message.SignalTimeout));
            }
    }

    private void ShowClear() {
        Clear.Screen();
        Logger.Info(Say(Message.Cleared));
    }

    private void ShowFailure() {
        ExceptionHandler.Guard(() -> ConfigLoader.Load(Say(Message.MissingFile), Message.Usage));
        ExceptionHandler.Guard(() -> Integer.parseInt(Say(Message.BrokenNumber)));
    }

    private List<String> Row(Message Label, Object Value) {
        return List.of(Say(Label), String.valueOf(Value));
    }

    private String Say(Message Key, Object... Arguments) {
        var Template = Text.Text(Key);
        return Arguments.length == 0 ? Template : Template.formatted(Arguments);
    }

    private <T extends Enum<T>> T Choose(String Value, Class<T> Type) {
        return KeyName.Match(Value, Type)
            .orElseThrow(() -> new InputException(Say(Message.UnknownValue, Value)));
    }
}
