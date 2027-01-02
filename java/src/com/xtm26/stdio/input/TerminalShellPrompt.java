package com.xtm26.stdio.input;

import module java.base;

import com.xtm26.stdio.input.shell.PromptColor;
import com.xtm26.stdio.input.shell.PromptFrame;
import com.xtm26.system.exception.ExceptionHandler;

public final class TerminalShellPrompt {
    private enum Setting {
        HistorySize,
        ExitWords
    }

    private final List<String> ExitWords;
    private final LineEditor Editor;

    public TerminalShellPrompt() {
        this(PromptFrame.Defaults().Number(Setting.HistorySize), PromptFrame.Defaults().Items(Setting.ExitWords));
    }

    public TerminalShellPrompt(int HistorySize, List<String> ExitWords) {
        this.ExitWords = List.copyOf(ExitWords);
        this.Editor = new LineEditor(HistorySize);
    }

    public Optional<String> Read() {
        return Read(PromptFrame.Default());
    }

    public Optional<String> Read(PromptFrame Frame) {
        Frame.Header().forEach(IO::println);
        return Editor.Read(Frame.Prefix(), Frame.Colors().Get(PromptColor.InputColor));
    }

    public void Run(Predicate<String> Handler) {
        Run(PromptFrame::Default, Handler);
    }

    public void Run(Supplier<PromptFrame> Frame, Predicate<String> Handler) {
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
