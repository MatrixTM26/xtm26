package com.xtm26.system.exception;

import module java.base;

import com.xtm26.stdio.output.Logger;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.system.loader.LibrarySettings;

public final class ExceptionHandler {
    private enum Resource {
        System,
        Config,
        Exception,
        ExceptionHandler
    }

    private enum Setting {
        InternalPackages,
        ReportFormat,
        CauseFormat
    }

    @FunctionalInterface
    public interface Task {
        void Run() throws Exception;
    }

    private ExceptionHandler() {
    }

    public static void Install() {
        Thread.setDefaultUncaughtExceptionHandler((_, Failure) -> Handle(Failure));
    }

    public static boolean Guard(Task Action) {
        try {
            Action.Run();
            return true;
        } catch (InterruptedException Failure) {
            Thread.currentThread().interrupt();
            Handle(Failure);
        } catch (Exception Failure) {
            Handle(Failure);
        }
        return false;
    }

    public static void Handle(Throwable Failure) {
        try {
            Logger.Error(Describe(Failure));
            Trace(Failure);
        } catch (RuntimeException | LinkageError Secondary) {
            Failure.addSuppressed(Secondary);
            Failure.printStackTrace();
        }
    }

    public static void Trace(Throwable Failure) {
        var Buffer = new StringWriter();
        Failure.printStackTrace(new PrintWriter(Buffer, true));
        Logger.Debug(Buffer.toString().stripTrailing());
    }

    private static String MessageOf(Throwable Failure) {
        return Objects.requireNonNullElse(Failure.getMessage(), Symbol.Dash);
    }

    private static String Describe(Throwable Failure) {
        var Settings = LibrarySettings.Load(Resource.System, Resource.Config, Resource.Exception, Resource.ExceptionHandler);
        var Internal = Settings.Items(Setting.InternalPackages);
        var Location = Arrays.stream(Failure.getStackTrace())
            .filter(Frame -> Internal.stream().noneMatch(Frame.getClassName()::startsWith))
            .findFirst()
            .map(StackTraceElement::toString)
            .orElse(Symbol.Dash);
        var Report = Settings.Text(Setting.ReportFormat)
            .formatted(Failure.getClass().getSimpleName(), MessageOf(Failure), Location);
        var Cause = Failure.getCause();
        return Cause == null
            ? Report
            : Settings.Text(Setting.CauseFormat)
            .formatted(Report, Cause.getClass().getSimpleName(), MessageOf(Cause));
    }
}
