package com.xtm26.stdio.input;

import module java.base;

import com.xtm26.stdio.input.shell.PromptColor;
import com.xtm26.stdio.input.shell.PromptFrame;
import com.xtm26.system.exception.ExceptionHandler;
import com.xtm26.system.loader.ConfigLoader;

public final class TerminalShellPrompt {
    private enum Setting {
        HistorySize,
        ExitWords
    }

    private final ConfigLoader.Config Settings;
    private final LineEditor Editor;

    public TerminalShellPrompt() {
        this(PromptFrame.Defaults());
    }

    public TerminalShellPrompt(ConfigLoader.Config Custom) {
        this.Settings = Custom.Over(PromptFrame.Defaults());
        this.Editor = new LineEditor(Settings.Number(Setting.HistorySize));
    }

    public Optional<String> Read(PromptFrame Frame) {
        Frame.Header().forEach(IO::println);
        return Editor.Read(Frame.Prefix(), Frame.Colors().Get(PromptColor.InputColor));
    }

    public void Run(Supplier<PromptFrame> Frame, Predicate<String> Handler) {
        var ExitWords = Settings.Items(Setting.ExitWords);
        var Running = new AtomicBoolean(true);

        while (Running.get()) {
            var Line = Read(Frame.get()).map(String::strip);
            if (Line.isEmpty() || ExitWords.contains(Line.get())) {
                return;
            }
            var Command = Line.get();
            if (!Command.isEmpty()) {
                ExceptionHandler.Guard(() -> Running.set(Handler.test(Command)));
            }
        }
    }
}
