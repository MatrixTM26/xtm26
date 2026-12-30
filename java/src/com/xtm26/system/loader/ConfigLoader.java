package com.xtm26.system.loader;

import module java.base;

import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.string.naming.KeyName;
import com.xtm26.system.exception.ConfigException;

public final class ConfigLoader {

    private enum Root { Com, Xtm26 }

    private enum Local { Config }

    private enum Extension { Properties }

    public record Config(String Location, Properties Values) {

        public Optional<String> Find(Enum<?> Key) {
            return Optional.ofNullable(Values.getProperty(KeyName.Of(Key)));
        }

        public String Text(Enum<?> Key) {
            return Find(Key).orElseThrow(() -> Invalid(Key, null));
        }

        public int Number(Enum<?> Key) {
            try {
                return Integer.decode(Text(Key).strip());
            } catch (NumberFormatException Failure) {
                throw Invalid(Key, Failure);
            }
        }

        public boolean Flag(Enum<?> Key) {
            return Boolean.parseBoolean(Text(Key).strip());
        }

        public List<String> Items(Enum<?> Key) {
            return Arrays.stream(Text(Key).split(Symbol.Comma)).map(String::strip).filter(Item -> !Item.isEmpty()).toList();
        }

        public <T extends Enum<T>> T Choice(Enum<?> Key, Class<T> Type) {
            var Value = Text(Key).strip();
            return Arrays.stream(Type.getEnumConstants()).filter(Item -> Item.name().equalsIgnoreCase(Value)).findFirst().orElseThrow(() -> Invalid(Key, null));
        }

        private ConfigException Invalid(Enum<?> Key, Throwable Cause) {
            var Message = Location + Symbol.Space + Symbol.LeftSquareBracket + KeyName.Of(Key) + Symbol.RightSquareBracket;
            return new ConfigException(Message, Cause);
        }
    }

    private static final Map<String, Config> Cache = new ConcurrentHashMap<>();

    private ConfigLoader() {}

    public static Config Load(Enum<?>... Segments) {
        var Location = Stream.concat(Arrays.stream(Root.values()), Arrays.stream(Segments)).map(KeyName::Of).collect(Collectors.joining(Symbol.Slash, Symbol.Slash, Suffix()));
        var Override = LocalPath(Segments[Segments.length - 1]);
        return Cache.computeIfAbsent(Location, Key -> Read(Key, Override));
    }

    public static Config LoadLocal(Enum<?> Name) {
        var Location = LocalPath(Name);
        return Cache.computeIfAbsent(Location, Key -> Read(Key, Key));
    }

    private static String LocalPath(Enum<?> Name) {
        return Symbol.Slash + KeyName.Of(Local.Config) + Symbol.Slash + KeyName.Of(Name) + Suffix();
    }

    private static String Suffix() {
        return Symbol.Dot + KeyName.Of(Extension.Properties);
    }

    private static Config Read(String Location, String Override) {
        var Values = new Properties();
        var Found = Merge(Values, Location);
        var Replaced = !Location.equals(Override) && Merge(Values, Override);
        if (!Found && !Replaced) {
            throw new ConfigException(Location);
        }
        return new Config(Location, Values);
    }

    private static boolean Merge(Properties Target, String Location) {
        try (var Stream = ConfigLoader.class.getResourceAsStream(Location)) {
            if (Stream == null) {
                return false;
            }
            Target.load(new InputStreamReader(Stream, StandardCharsets.UTF_8));
            return true;
        } catch (IOException | IllegalArgumentException Failure) {
            throw new ConfigException(Location, Failure);
        }
    }
}
