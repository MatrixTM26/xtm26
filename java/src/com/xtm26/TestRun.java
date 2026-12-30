package com.xtm26;

import module java.base;

import com.xtm26.stdio.input.ArgumentParser;
import com.xtm26.stdio.input.TerminalPromptInput;
import com.xtm26.stdio.output.HelpPrinter;
import com.xtm26.stdio.output.Logger;
import com.xtm26.stdio.output.TerminalColor;
import com.xtm26.stdio.output.TerminalOutputBorder;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.string.naming.KeyName;
import com.xtm26.system.exception.ExceptionHandler;
import com.xtm26.system.exception.InputException;
import com.xtm26.system.loader.ConfigLoader;
import com.xtm26.system.platform.PlatformDetector;
import com.xtm26.system.signal.keyboard.KeyPressReader;
import com.xtm26.system.signal.keyboard.KeyboardInterruptSignal;
import com.xtm26.system.signal.window.WindowResizeSignal;
import com.xtm26.system.terminal.ansi.AnsiSupport;
import com.xtm26.system.terminal.window.Clear;
import com.xtm26.system.terminal.window.WindowSizeDetector;

final class TestRun {

    private enum Resource { Config, TestRun, TestRunHelp, Missing }

    private enum Option { Help, Level, Color, LogFile }

    private enum Demo { Help, Platform, Logger, Border, Table, Prompt, Keyboard, Signal, Clear, Failure }

    private enum Message { Usage, HelpTitle, MenuTitle, ExitLabel, UnknownValue, PlatformTitle, PropertyHeader, ValueHeader, PlatformLabel, TerminalLabel, ColorLabel, CharsetLabel, ColumnsLabel, RowsLabel, SourceLabel, LogVerbose, LogDebug, LogInfo, LogWarn, LogError, LoadingText, LoadingMilliseconds, DemoHost, DemoPort, DemoPercent, BorderTitle, BorderCaption, LongText, ColoredTitle, ColoredText, FittedText, WideTitle, WideText, StyleText, TableTitle, ModuleHeader, PurposeHeader, TableRows, NamePrompt, NameDefault, NumberPrompt, NumberMinimum, NumberMaximum, SecretPrompt, ConfirmPrompt, ResultTitle, ResultFormat, KeyboardHint, KeyboardUnsupported, KeyFormat, QuitKey, SignalHint, SignalSeconds, SignalCaught, SignalTimeout, SignalUnsupported, ResizeFormat, Cleared, BrokenNumber }

    private final ConfigLoader.Config Text = ConfigLoader.Load(Resource.Config, Resource.TestRun);

    void main(String... Arguments) {
        ExceptionHandler.Install();
        if (!ExceptionHandler.Guard(() -> Start(Arguments))) {
            System.exit(1);
        }
    }

    private void Start(String[] Arguments) {
        var Parsed = ArgumentParser.Parse(Arguments, Option.Help);
        Parsed.Find(Option.Level).ifPresent(Value -> Logger.SetLevel(Choose(Value, Logger.Level.class)));
        Parsed.Find(Option.Color).ifPresent(Value -> AnsiSupport.Use(Choose(Value, AnsiSupport.Mode.class)));
        Parsed.Find(Option.LogFile).ifPresent(Logger::SetFile);

        if (Parsed.Has(Option.Help)) {
            ShowHelp();
        } else if (!Parsed.Values().isEmpty()) {
            Parsed.Values().stream().map(Value -> Choose(Value, Demo.class)).toList().forEach(this::Run);
        } else if (PlatformDetector.IsTerminal()) {
            Menu();
        } else {
            Stream.of(Demo.Platform, Demo.Logger, Demo.Border, Demo.Table, Demo.Failure).forEach(this::Run);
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
            case Keyboard -> ShowKeyboard();
            case Signal -> ShowSignal();
            case Clear -> ShowClear();
            case Failure -> ShowFailure();
        }
    }

    private void ShowHelp() {
        IO.println(Say(Message.Usage));
        HelpPrinter.Print(Say(Message.HelpTitle), ConfigLoader.Load(Resource.Config, Resource.TestRunHelp), Option.values());
    }

    private void ShowPlatform() {
        var Size = WindowSizeDetector.Detect();
        var Rows = List.of(Row(Message.PlatformLabel, PlatformDetector.Current()), Row(Message.TerminalLabel, PlatformDetector.IsTerminal()), Row(Message.ColorLabel, AnsiSupport.IsEnabled()), Row(Message.CharsetLabel, System.out.charset()), Row(Message.ColumnsLabel, Size.Columns()), Row(Message.RowsLabel, Size.Rows()), Row(Message.SourceLabel, Size.Origin()));
        IO.println(TerminalOutputBorder.Table(List.of(Say(Message.PropertyHeader), Say(Message.ValueHeader)), Rows, TerminalOutputBorder.Frame.Default().Titled(Say(Message.PlatformTitle))));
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
        var Base = TerminalOutputBorder.Frame.Default();
        TerminalOutputBorder.Print(Say(Message.LongText), Base.Titled(Say(Message.BorderTitle)).Captioned(Say(Message.BorderCaption)));
        TerminalOutputBorder.Print(TerminalColor.Paint(TerminalColor.Color.Red, Say(Message.ColoredText)), Base.Titled(Say(Message.ColoredTitle)).Aligned(TerminalOutputBorder.Align.Left));
        TerminalOutputBorder.Print(Say(Message.FittedText), Base.Fitted().Colored(TerminalColor.Color.Green));
        TerminalOutputBorder.Print(Say(Message.WideText), Base.Fitted().Titled(Say(Message.WideTitle)));
        for (var Style : TerminalOutputBorder.Style.values()) {
            TerminalOutputBorder.Print(Say(Message.StyleText, KeyName.Of(Style)), Base.Fitted().Styled(Style).Colored(TerminalColor.Color.Yellow));
        }
    }

    private void ShowTable() {
        var Rows = Arrays.stream(Say(Message.TableRows).split(Symbol.Semicolon)).map(Line -> Arrays.asList(Line.split(Symbol.Colon, 2))).toList();
        IO.println(TerminalOutputBorder.Table(List.of(Say(Message.ModuleHeader), Say(Message.PurposeHeader)), Rows, TerminalOutputBorder.Frame.Default().Titled(Say(Message.TableTitle))));
    }

    private void ShowPrompt() {
        var Name = TerminalPromptInput.Ask(Say(Message.NamePrompt), Say(Message.NameDefault));
        var Number = TerminalPromptInput.AskNumber(Say(Message.NumberPrompt), Text.Number(Message.NumberMinimum), Text.Number(Message.NumberMaximum));
        var Length = TerminalPromptInput.AskSecret(Say(Message.SecretPrompt)).map(Value -> Value.length).orElse(0);
        var Confirmed = TerminalPromptInput.Confirm(Say(Message.ConfirmPrompt), true);
        var Chosen = Number.isPresent() ? String.valueOf(Number.getAsInt()) : Symbol.Dash;
        TerminalOutputBorder.Print(Say(Message.ResultTitle), Say(Message.ResultFormat, Name, Chosen, Length, Confirmed));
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
                if (Press.Type() == KeyPressReader.Key.Escape || Press.Type() == KeyPressReader.Key.Interrupt || Press.Value().equals(Say(Message.QuitKey))) {
                    return;
                }
                Logger.Info(Say(Message.KeyFormat), Press.Type(), Press.Value());
            }
        }
    }

    private void ShowSignal() {
        var Seconds = Text.Number(Message.SignalSeconds);
        try (var _ = WindowResizeSignal.Register(Size -> Logger.Info(Say(Message.ResizeFormat), Size.Columns(), Size.Rows())); var Interrupt = KeyboardInterruptSignal.Watch()) {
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
        ExceptionHandler.Guard(() -> ConfigLoader.LoadLocal(Resource.Missing));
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
        return Arrays.stream(Type.getEnumConstants()).filter(Item -> KeyName.Of(Item).equalsIgnoreCase(Value)).findFirst().orElseThrow(() -> new InputException(Say(Message.UnknownValue, Value)));
    }
}
