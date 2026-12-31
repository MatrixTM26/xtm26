package com.xtm26.system.terminal;

public final class TerminalWriter {
    private TerminalWriter() {
    }

    public static void Write(String Text) {
        System.out.print(Text);
        System.out.flush();
    }
}
