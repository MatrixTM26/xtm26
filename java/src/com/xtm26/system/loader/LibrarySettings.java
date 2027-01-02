package com.xtm26.system.loader;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.string.naming.KeyName;

public final class LibrarySettings {
    private enum Root {
        Com,
        Xtm26
    }

    private enum Extension {
        Properties
    }

    private LibrarySettings() {
    }

    public static ConfigLoader.Config Load(Enum<?>... Segments) {
        return ConfigLoader.Bundled(KeyName.ResourcePath(Stream.<Enum<?>>concat(Arrays.stream(Root.values()), Arrays.stream(Segments)), Extension.Properties));
    }
}
