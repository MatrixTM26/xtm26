package com.xtm26.system.terminal.window;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.system.exception.ExceptionHandler;
import com.xtm26.system.foreign.NativeFunction;
import com.xtm26.system.loader.LibrarySettings;
import com.xtm26.system.platform.PlatformDetector;
import com.xtm26.system.process.ProcessRunner;
import com.xtm26.system.terminal.console.WindowsConsole;

public final class WindowSizeDetector {
    public enum Source {
        Native,
        Command,
        Environment,
        Default
    }

    public record WindowSize(int Columns, int Rows, Source Origin) {
        public boolean IsValid() {
            return Columns > 0 && Rows > 0;
        }
    }

    private enum Resource {
        System,
        Config,
        Terminal,
        Window,
        WindowSizeDetector
    }

    private enum Setting {
        NativeEnable,
        DefaultColumns,
        DefaultRows,
        ColumnsVariable,
        RowsVariable,
        UnixCommand,
        WindowsCommand,
        NumberPattern,
        LinuxRequest,
        MacRequest,
        IoctlFunction,
        BufferInfoFunction
    }

    private enum Descriptor {
        Input,
        Output,
        Error
    }

    private enum UnixField {
        Rows,
        Columns,
        PixelWidth,
        PixelHeight
    }

    private enum WindowsField {
        SizeColumns,
        SizeRows,
        CursorColumn,
        CursorRow,
        Attributes,
        Left,
        Top,
        Right,
        Bottom,
        MaximumColumns,
        MaximumRows
    }

    private static final ConfigLoader.Config Settings = LibrarySettings.Load(Resource.System, Resource.Config, Resource.Terminal, Resource.Window, Resource.WindowSizeDetector);

    private WindowSizeDetector() {
    }

    public static WindowSize Detect() {
        return DetectNative()
            .or(WindowSizeDetector::DetectCommand)
            .or(WindowSizeDetector::DetectEnvironment)
            .orElseGet(() -> new WindowSize(Settings.Number(Setting.DefaultColumns), Settings.Number(Setting.DefaultRows), Source.Default));
    }

    private static Optional<WindowSize> DetectNative() {
        if (!Settings.Flag(Setting.NativeEnable)) {
            return Optional.empty();
        }
        try {
            return PlatformDetector.IsWindows() ? DetectWindows() : DetectUnix();
        } catch (RuntimeException Failure) {
            ExceptionHandler.Trace(Failure);
            return Optional.empty();
        }
    }

    private static Optional<WindowSize> DetectUnix() {
        if (!WindowSizeDetector.class.getModule().isNativeAccessEnabled()) {
            return Optional.empty();
        }
        var Request = Settings.Number(PlatformDetector.Current() == PlatformDetector.Platform.Mac
            ? Setting.MacRequest
            : Setting.LinuxRequest);
        var RequestLayout = ValueLayout.ADDRESS.byteSize() == Long.BYTES ? ValueLayout.JAVA_LONG : ValueLayout.JAVA_INT;
        var Function = NativeFunction.Find(Symbol.Empty, Settings.Text(Setting.IoctlFunction), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, RequestLayout, ValueLayout.ADDRESS), Linker.Option.firstVariadicArg(2));
        if (Function.isEmpty()) {
            return Optional.empty();
        }
        try (var Memory = Arena.ofConfined()) {
            var Structure = Memory.allocate(
                MemoryLayout.sequenceLayout(UnixField.values().length, ValueLayout.JAVA_SHORT));
            for (var Handle : List.of(Descriptor.Output, Descriptor.Error, Descriptor.Input)) {
                if ((int) NativeFunction.Call(Function.get(), Handle.ordinal(), Request, Structure) != 0) {
                    continue;
                }
                var Size = new WindowSize(Short.toUnsignedInt(Structure.getAtIndex(ValueLayout.JAVA_SHORT, UnixField.Columns.ordinal())), Short.toUnsignedInt(Structure.getAtIndex(ValueLayout.JAVA_SHORT, UnixField.Rows.ordinal())), Source.Native);
                if (Size.IsValid()) {
                    return Optional.of(Size);
                }
            }
            return Optional.empty();
        }
    }

    private static Optional<WindowSize> DetectWindows() {
        var Device = WindowsConsole.Output();
        var Reader = WindowsConsole.Function(Settings.Text(Setting.BufferInfoFunction), FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS));
        if (Device.isEmpty() || Reader.isEmpty()) {
            return Optional.empty();
        }
        try (var Memory = Arena.ofConfined()) {
            var Structure = Memory.allocate(
                MemoryLayout.sequenceLayout(WindowsField.values().length, ValueLayout.JAVA_SHORT));
            if ((int) NativeFunction.Call(Reader.get(), Device.get(), Structure) == 0) {
                return Optional.empty();
            }
            var Columns = Field(Structure, WindowsField.Right) - Field(Structure, WindowsField.Left) + 1;
            var Rows = Field(Structure, WindowsField.Bottom) - Field(Structure, WindowsField.Top) + 1;
            return Optional.of(new WindowSize(Columns, Rows, Source.Native)).filter(WindowSize::IsValid);
        }
    }

    private static int Field(MemorySegment Structure, WindowsField Item) {
        return Structure.getAtIndex(ValueLayout.JAVA_SHORT, Item.ordinal());
    }

    private static Optional<WindowSize> DetectCommand() {
        var Windows = PlatformDetector.IsWindows();
        if (!Windows && !PlatformDetector.HasTerminalDevice()) {
            return Optional.empty();
        }
        var Command = Settings.Items(Windows ? Setting.WindowsCommand : Setting.UnixCommand);
        var Digits = Pattern.compile(Settings.Text(Setting.NumberPattern));
        var Numbers = ProcessRunner.Capture(Command, Windows ? null : PlatformDetector.TerminalDevice())
            .filter(ProcessRunner.Outcome::IsSuccess)
            .map(Result -> Digits.matcher(Result.Output()).results().map(MatchResult::group).limit(2).toList())
            .orElse(List.of());
        return Numbers.size() < 2
            ? Optional.empty()
            : Parse(Numbers.getLast(), Numbers.getFirst(), Source.Command);
    }

    private static Optional<WindowSize> DetectEnvironment() {
        var Columns = System.getenv(Settings.Text(Setting.ColumnsVariable));
        var Rows = System.getenv(Settings.Text(Setting.RowsVariable));
        if (Columns == null && Rows == null) {
            return Optional.empty();
        }
        return Parse(Objects.requireNonNullElseGet(Columns, () -> Settings.Text(Setting.DefaultColumns)), Objects.requireNonNullElseGet(Rows, () -> Settings.Text(Setting.DefaultRows)), Source.Environment);
    }

    private static Optional<WindowSize> Parse(String Columns, String Rows, Source Origin) {
        try {
            var Size = new WindowSize(Integer.parseInt(Columns.strip()), Integer.parseInt(Rows.strip()), Origin);
            return Optional.of(Size).filter(WindowSize::IsValid);
        } catch (NumberFormatException Failure) {
            ExceptionHandler.Trace(Failure);
            return Optional.empty();
        }
    }
}
