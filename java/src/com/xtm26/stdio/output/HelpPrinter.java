package com.xtm26.stdio.output;

import module java.base;

import com.xtm26.stdio.input.ArgumentParser;
import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.string.naming.KeyName;
import com.xtm26.system.loader.ConfigLoader;

public final class HelpPrinter {
    private enum Resource {
        Stdio,
        Config,
        Output,
        Help,
        HelpPrinter
    }

    private enum Setting {
        OptionHeader,
        DescriptionHeader
    }

    private HelpPrinter() {
    }

    public static void Print(String Title, ConfigLoader.Config Source, Enum<?>... Keys) {
        var Settings = ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Output, Resource.Help, Resource.HelpPrinter);
        var Rows = Arrays.stream(Keys)
            .map(Key -> List.of(ArgumentParser.Prefix() + KeyName.Of(Key), Source.Find(Key).orElse(Symbol.Dash)))
            .toList();
        var Headers = List.of(Settings.Text(Setting.OptionHeader), Settings.Text(Setting.DescriptionHeader));
        TerminalOutputTable.Print(Headers, Rows, TerminalOutputTable.DefaultFrame().Titled(Title));
    }
}
