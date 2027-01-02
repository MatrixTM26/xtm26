package com.xtm26.system.signal.keyboard;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.system.exception.ExceptionHandler;
import com.xtm26.system.exception.TerminalException;
import com.xtm26.system.foreign.NativeFunction;
import com.xtm26.system.loader.LibrarySettings;
import com.xtm26.system.platform.PlatformDetector;
import com.xtm26.system.process.ProcessRunner;

public final class KeyPressReader implements AutoCloseable {
    public enum Key {
        Text,
        Enter,
        Escape,
        Backspace,
        Tab,
        Delete,
        Up,
        Down,
        Left,
        Right,
        Home,
        End,
        Interrupt,
        EndOfInput,
        Unknown
    }

    public record KeyPress(Key Type, String Value) {
        static KeyPress Of(Key Type) {
            return new KeyPress(Type, Symbol.Empty);
        }
    }

    private enum Resource {
        System,
        Config,
        Signal,
        Keyboard,
        KeyPressReader
    }

    private enum Setting {
        SaveCommand,
        RawCommand,
        RestoreCommand,
        EscapeDelayMilliseconds,
        WindowsLibrary,
        ReadFunction,
        WindowsPrefixes,
        WindowsUp,
        WindowsDown,
        WindowsLeft,
        WindowsRight,
        WindowsHome,
        WindowsEnd,
        WindowsDelete,
        SequenceUp,
        SequenceDown,
        SequenceLeft,
        SequenceRight,
        SequenceHome,
        SequenceEnd,
        SequenceDelete,
        EnterCodes,
        BackspaceCodes,
        TabCodes,
        EscapeCodes,
        InterruptCodes,
        EofCodes,
        HomeCodes,
        EndCodes,
        SequenceTerminator
    }

    private enum Navigation {
        Up(Setting.SequenceUp, Setting.WindowsUp, Key.Up),
        Down(Setting.SequenceDown, Setting.WindowsDown, Key.Down),
        Left(Setting.SequenceLeft, Setting.WindowsLeft, Key.Left),
        Right(Setting.SequenceRight, Setting.WindowsRight, Key.Right),
        Home(Setting.SequenceHome, Setting.WindowsHome, Key.Home),
        End(Setting.SequenceEnd, Setting.WindowsEnd, Key.End),
        Delete(Setting.SequenceDelete, Setting.WindowsDelete, Key.Delete);

        private final Setting Sequence;
        private final Setting Scan;
        private final Key Result;

        Navigation(Setting Sequence, Setting Scan, Key Result) {
            this.Sequence = Sequence;
            this.Scan = Scan;
            this.Result = Result;
        }

        private static Optional<Key> Find(Predicate<Navigation> Filter) {
            return Arrays.stream(values()).filter(Filter).map(Item -> Item.Result).findFirst();
        }
    }

    private static final ConfigLoader.Config Settings = LibrarySettings.Load(Resource.System, Resource.Config, Resource.Signal, Resource.Keyboard, Resource.KeyPressReader);

    private final InputStream Input;
    private final MethodHandle Native;
    private final Runnable Restore;

    private KeyPressReader(InputStream Input, MethodHandle Native, Runnable Restore) {
        this.Input = Input;
        this.Native = Native;
        this.Restore = Restore;
    }

    public static Optional<KeyPressReader> Open() {
        if (!PlatformDetector.IsTerminal()) {
            return Optional.empty();
        }
        return PlatformDetector.IsWindows() ? OpenWindows() : OpenUnix();
    }

    public KeyPress Read() {
        try {
            return Native != null ? ReadWindows() : ReadUnix();
        } catch (IOException Failure) {
            throw new TerminalException(Failure.getMessage(), Failure);
        }
    }

    @Override
    public void close() {
        Restore.run();
    }

    private static Optional<KeyPressReader> OpenWindows() {
        return NativeFunction.Find(Settings.Text(Setting.WindowsLibrary), Settings.Text(Setting.ReadFunction), FunctionDescriptor.of(ValueLayout.JAVA_CHAR))
            .map(Function -> new KeyPressReader(null, Function, () -> {}));
    }

    private static Optional<KeyPressReader> OpenUnix() {
        var State = Terminal(Settings.Items(Setting.SaveCommand)).map(String::strip);
        if (State.isEmpty()) {
            return Optional.empty();
        }
        var Previous = Stream.concat(Settings.Items(Setting.RestoreCommand).stream(), Stream.of(State.get()))
            .toList();
        Runnable Reset = () -> Terminal(Previous);
        var Hook = new Thread(Reset);
        Runtime.getRuntime().addShutdownHook(Hook);
        Runnable Release = () -> {
            Reset.run();
            Runtime.getRuntime().removeShutdownHook(Hook);
        };
        try {
            if (Terminal(Settings.Items(Setting.RawCommand)).isEmpty()) {
                Release.run();
                return Optional.empty();
            }
            var Source = new FileInputStream(PlatformDetector.TerminalDevice());
            return Optional.of(new KeyPressReader(Source, null, () -> {
                Release.run();
                Close(Source);
            }));
        } catch (FileNotFoundException Failure) {
            Release.run();
            ExceptionHandler.Trace(Failure);
            return Optional.empty();
        }
    }

    private static void Close(Closeable Source) {
        try {
            Source.close();
        } catch (IOException Failure) {
            ExceptionHandler.Trace(Failure);
        }
    }

    private static Optional<String> Terminal(List<String> Command) {
        return ProcessRunner.Capture(Command, PlatformDetector.TerminalDevice())
            .filter(ProcessRunner.Outcome::IsSuccess)
            .map(ProcessRunner.Outcome::Output);
    }

    private KeyPress ReadUnix() throws IOException {
        var First = Input.read();
        if (First < 0) {
            return KeyPress.Of(Key.EndOfInput);
        }
        if (Matches(Setting.EscapeCodes, First)) {
            return ReadSequence();
        }
        var Control = Control(First);
        if (Control.isPresent()) {
            return KeyPress.Of(Control.get());
        }
        if (Character.isISOControl(First)) {
            return KeyPress.Of(Key.Unknown);
        }
        var Length = First >= 0xF0 ? 4 : First >= 0xE0 ? 3 : First >= 0xC0 ? 2 : 1;
        var Bytes = new byte[Length];
        Bytes[0] = (byte) First;
        Input.readNBytes(Bytes, 1, Length - 1);
        return new KeyPress(Key.Text, new String(Bytes, StandardCharsets.UTF_8));
    }

    private KeyPress ReadSequence() throws IOException {
        var Sequence = new StringBuilder();
        while (Pending()) {
            var Letter = (char) Input.read();
            Sequence.append(Letter);
            var Typed = Sequence.toString();
            var Found = Navigation.Find(Item -> Settings.Items(Item.Sequence).contains(Typed));
            if (Found.isPresent()) {
                return KeyPress.Of(Found.get());
            }
            if (Sequence.length() > 1 && (Character.isLetter(Letter) || Letter == Settings.Text(Setting.SequenceTerminator).charAt(0))) {
                break;
            }
        }
        return KeyPress.Of(Sequence.isEmpty() ? Key.Escape : Key.Unknown);
    }

    private boolean Pending() throws IOException {
        if (Input.available() > 0) {
            return true;
        }
        try {
            Thread.sleep(Duration.ofMillis(Settings.Number(Setting.EscapeDelayMilliseconds)));
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
        }
        return Input.available() > 0;
    }

    private KeyPress ReadWindows() {
        var Code = (int) (char) NativeFunction.Call(Native);
        if (Matches(Setting.WindowsPrefixes, Code)) {
            var Scan = (int) (char) NativeFunction.Call(Native);
            return KeyPress.Of(Navigation.Find(Item -> Matches(Item.Scan, Scan)).orElse(Key.Unknown));
        }
        if (Matches(Setting.EscapeCodes, Code)) {
            return KeyPress.Of(Key.Escape);
        }
        var Control = Control(Code);
        if (Control.isPresent()) {
            return KeyPress.Of(Control.get());
        }
        if (Character.isISOControl(Code)) {
            return KeyPress.Of(Key.Unknown);
        }
        var Value = new StringBuilder().append((char) Code);
        if (Character.isHighSurrogate((char) Code)) {
            Value.append((char) NativeFunction.Call(Native));
        }
        return new KeyPress(Key.Text, Value.toString());
    }

    private Optional<Key> Control(int Code) {
        return Map.of(Setting.EnterCodes, Key.Enter, Setting.BackspaceCodes, Key.Backspace, Setting.TabCodes, Key.Tab, Setting.InterruptCodes, Key.Interrupt, Setting.EofCodes, Key.EndOfInput, Setting.HomeCodes, Key.Home, Setting.EndCodes, Key.End)
            .entrySet().stream()
            .filter(Entry -> Matches(Entry.getKey(), Code))
            .map(Map.Entry::getValue)
            .findFirst();
    }

    private static boolean Matches(Setting Name, int Code) {
        return Settings.Items(Name).contains(String.valueOf(Code));
    }
}
