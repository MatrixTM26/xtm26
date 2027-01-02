package com.xtm26.system.process;

import module java.base;

import com.xtm26.system.exception.ExceptionHandler;
import com.xtm26.system.loader.LibrarySettings;

public final class ProcessRunner {
    private enum Resource {
        System,
        Config,
        Process,
        ProcessRunner
    }

    private enum Setting {
        TimeoutMilliseconds
    }

    public record Outcome(int ExitCode, String Output) {
        public boolean IsSuccess() {
            return ExitCode == 0;
        }
    }

    private ProcessRunner() {
    }

    public static Optional<Outcome> Capture(List<String> Command, File Input) {
        var Builder = new ProcessBuilder(Command).redirectErrorStream(true);
        if (Input != null) {
            Builder.redirectInput(Input);
        }
        return Execute(Builder);
    }

    public static boolean Interact(List<String> Command) {
        return Execute(new ProcessBuilder(Command).inheritIO()).filter(Outcome::IsSuccess).isPresent();
    }

    private static Optional<Outcome> Execute(ProcessBuilder Builder) {
        var Timeout = LibrarySettings.Load(Resource.System, Resource.Config, Resource.Process, Resource.ProcessRunner)
            .Number(Setting.TimeoutMilliseconds);
        try (var Workers = Executors.newVirtualThreadPerTaskExecutor()) {
            var Child = Builder.start();
            var Output = Workers.submit(
                () -> new String(Child.getInputStream().readAllBytes(), Charset.defaultCharset()));
            if (!Child.waitFor(Timeout, TimeUnit.MILLISECONDS)) {
                Child.destroyForcibly();
                return Optional.empty();
            }
            return Optional.of(new Outcome(Child.exitValue(), Output.get()));
        } catch (IOException | ExecutionException Failure) {
            ExceptionHandler.Trace(Failure);
            return Optional.empty();
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }
}
