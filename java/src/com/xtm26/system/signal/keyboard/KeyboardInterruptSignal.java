package com.xtm26.system.signal.keyboard;

import module java.base;

import com.xtm26.system.loader.ConfigLoader;
import com.xtm26.system.signal.SignalBinding;

public final class KeyboardInterruptSignal {

    private enum Resource { System, Config, Signal, Keyboard, KeyboardInterruptSignal }

    private enum Setting { SignalName }

    public record Watcher(CountDownLatch Pressed, SignalBinding.Registration Binding) implements AutoCloseable {

        public boolean IsPressed() {
            return Pressed.getCount() == 0;
        }

        public boolean Await(Duration Limit) {
            try {
                return Pressed.await(Limit.toMillis(), TimeUnit.MILLISECONDS);
            } catch (InterruptedException _) {
                Thread.currentThread().interrupt();
                return false;
            }
        }

        @Override
        public void close() {
            Binding.close();
        }
    }

    private KeyboardInterruptSignal() {}

    public static SignalBinding.Registration Register(Runnable Action) {
        var Settings = ConfigLoader.Load(Resource.System, Resource.Config, Resource.Signal, Resource.Keyboard, Resource.KeyboardInterruptSignal);
        return SignalBinding.Bind(Settings.Text(Setting.SignalName), Action);
    }

    public static Watcher Watch() {
        var Latch = new CountDownLatch(1);
        return new Watcher(Latch, Register(Latch::countDown));
    }
}
