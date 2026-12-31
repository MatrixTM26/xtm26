package com.xtm26.system.loader;

import module java.base;

import com.xtm26.string.naming.KeyName;
import com.xtm26.system.exception.ConfigException;

public final class ConfigLoader {
    private enum Root {
        Com,
        Xtm26
    }

    private enum Local {
        Config
    }

    private enum Extension {
        Properties
    }

    private enum Resource {
        System,
        Config,
        Loader,
        ConfigLoader
    }

    private enum Setting {
        ListSeparator
    }

    public record Config(String Location, Properties Values) {
        public Optional<String> Find(Enum<?> Key) {
            return Optional.ofNullable(Values.getProperty(KeyName.Of(Key)));
        }

        public String Text(Enum<?> Key) {
            return Find(Key).orElseThrow(() -> Invalid(KeyName.Of(Key), null));
        }

        public int Number(Enum<?> Key) {
            return Decode(Key, Text(Key));
        }

        public List<Integer> Numbers(Enum<?> Key) {
            return Items(Key).stream().map(Item -> Decode(Key, Item)).toList();
        }

        public boolean Flag(Enum<?> Key) {
            return Boolean.parseBoolean(Text(Key).strip());
        }

        public List<String> Items(Enum<?> Key) {
            var Separator = Load(Resource.System, Resource.Config, Resource.Loader, Resource.ConfigLoader)
                .Text(Setting.ListSeparator);
            return Arrays.stream(Text(Key).split(Pattern.quote(Separator)))
                .map(String::strip)
                .filter(Item -> !Item.isEmpty())
                .toList();
        }

        public <T extends Enum<T>> T Choice(Enum<?> Key, Class<T> Type) {
            return KeyName.Match(Text(Key).strip(), Type).orElseThrow(() -> Invalid(KeyName.Of(Key), null));
        }

        public Config Over(Config Base) {
            var Merged = new Properties();
            Merged.putAll(Base.Values());
            Merged.putAll(Values);
            return new Config(Location, Merged);
        }

        public ConfigException Invalid(String Name, Throwable Cause) {
            return new ConfigException(List.of(Location, Name).toString(), Cause);
        }

        private int Decode(Enum<?> Key, String Value) {
            try {
                return Integer.decode(Value.strip());
            } catch (NumberFormatException Failure) {
                throw Invalid(KeyName.Of(Key), Failure);
            }
        }
    }

    private static final Map<String, Config> Cache = new ConcurrentHashMap<>();

    private ConfigLoader() {
    }

    public static Config Load(Enum<?>... Segments) {
        var Location = KeyName.ResourcePath(Stream.<Enum<?>>concat(Arrays.stream(Root.values()), Arrays.stream(Segments)), Extension.Properties);
        var Override = LocalPath(Segments[Segments.length - 1]);
        return Cache.computeIfAbsent(Location, Key -> Read(Key, Override));
    }

    public static Config LoadLocal(Enum<?> Name) {
        var Location = LocalPath(Name);
        return Cache.computeIfAbsent(Location, Key -> Read(Key, Key));
    }

    private static String LocalPath(Enum<?> Name) {
        return KeyName.ResourcePath(Stream.of(Local.Config, Name), Extension.Properties);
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
