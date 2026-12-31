package com.xtm26.system.signal;

import com.xtm26.system.exception.ExceptionHandler;
import sun.misc.Signal;

public final class SignalBinding {
    public record Registration(boolean IsActive, Runnable Restore) implements AutoCloseable {
        @Override
        public void close() {
            Restore.run();
        }
    }

    private SignalBinding() {
    }

    public static Registration Bind(String Name, Runnable Action) {
        try {
            var Source = new Signal(Name);
            var Previous = Signal.handle(Source, _ -> ExceptionHandler.Guard(Action::run));
            return new Registration(true, () -> Signal.handle(Source, Previous));
        } catch (IllegalArgumentException Failure) {
            ExceptionHandler.Trace(Failure);
            return new Registration(false, () -> {});
        }
    }
}
