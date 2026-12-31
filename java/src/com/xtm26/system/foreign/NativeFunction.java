package com.xtm26.system.foreign;

import module java.base;

import com.xtm26.system.exception.ExceptionHandler;
import com.xtm26.system.exception.TerminalException;

public final class NativeFunction {
    private NativeFunction() {
    }

    public static Optional<MethodHandle> Find(String Library, String Name, FunctionDescriptor Descriptor, Linker.Option... Options) {
        try {
            var Bridge = Linker.nativeLinker();
            var Lookup = Library.isEmpty()
                ? Bridge.defaultLookup()
                : SymbolLookup.libraryLookup(Library, Arena.global());
            return Lookup.find(Name).map(Address -> Bridge.downcallHandle(Address, Descriptor, Options));
        } catch (IllegalArgumentException | UnsupportedOperationException | IllegalCallerException Failure) {
            ExceptionHandler.Trace(Failure);
            return Optional.empty();
        }
    }

    public static Object Call(MethodHandle Function, Object... Values) {
        try {
            return Function.invokeWithArguments(Values);
        } catch (RuntimeException | Error Failure) {
            throw Failure;
        } catch (Throwable Failure) {
            throw new TerminalException(Function.toString(), Failure);
        }
    }
}
