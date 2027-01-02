package com.xtm26;

import module java.base;

import com.xtm26.string.naming.KeyName;
import com.xtm26.system.exception.ConfigException;
import com.xtm26.system.loader.LibrarySettings;

public final class ConfigLoader {
    private enum Resource {
        System,
        Config,
        Loader,
        ConfigLoader
    }

    private enum Setting {
        ListSeparator
    }

    @FunctionalInterface
    private interface Source {
        InputStream Open() throws IOException;
    }

    public record Config(String Location, Properties Values) {
        public Optional<String> Find(Object Key) {
            return Optional.ofNullable(Values.getProperty(KeyName.Of(Key)));
        }

        public String Text(Object Key) {
            return Find(Key).orElseThrow(() -> Invalid(KeyName.Of(Key), null));
        }

        public int Number(Object Key) {
            return Decode(Key, Text(Key));
        }

        public List<Integer> Numbers(Object Key) {
            return Items(Key).stream().map(Item -> Decode(Key, Item)).toList();
        }

        public boolean Flag(Object Key) {
            var Value = Text(Key).strip();
            if (!Value.equalsIgnoreCase(Boolean.TRUE.toString())
                && !Value.equalsIgnoreCase(Boolean.FALSE.toString())) {
                    throw Invalid(KeyName.Of(Key), null);
                }
            return Boolean.parseBoolean(Value);
        }

        public List<String> Items(Object Key) {
            var Separator = LibrarySettings.Load(Resource.System, Resource.Config, Resource.Loader, Resource.ConfigLoader)
                .Text(Setting.ListSeparator);
            return Arrays.stream(Text(Key).split(Pattern.quote(Separator)))
                .map(String::strip)
                .filter(Item -> !Item.isEmpty())
                .toList();
        }

        public <T extends Enum<T>> T Choice(Object Key, Class<T> Type) {
            return KeyName.Match(Text(Key).strip(), Type).orElseThrow(() -> Invalid(KeyName.Of(Key), null));
        }

        public ConfigException Invalid(String Name, Throwable Cause) {
            return new ConfigException(List.of(Location, Name).toString(), Cause);
        }

        private int Decode(Object Key, String Value) {
            var Plain = Value.strip();
            try {
                return Integer.parseInt(Plain);
            } catch (NumberFormatException _) {
                return Prefixed(Key, Plain);
            }
        }

        private int Prefixed(Object Key, String Value) {
            try {
                return Integer.decode(Value);
            } catch (NumberFormatException Failure) {
                throw Invalid(KeyName.Of(Key), Failure);
            }
        }
    }

    private static final Map<String, Config> Bundles = new ConcurrentHashMap<>();

    private ConfigLoader() {
    }

    public static String Load(String Location, Object Key) {
        return Open(Location).Text(Key);
    }

    public static String Load(String Location, Object Key, String Fallback) {
        return Open(Location).Find(Key).orElse(Fallback);
    }

    public static int Number(String Location, Object Key) {
        return Open(Location).Number(Key);
    }

    public static boolean Flag(String Location, Object Key) {
        return Open(Location).Flag(Key);
    }

    public static List<String> Items(String Location, Object Key) {
        return Open(Location).Items(Key);
    }

    public static List<Integer> Numbers(String Location, Object Key) {
        return Open(Location).Numbers(Key);
    }

    public static <T extends Enum<T>> T Choice(String Location, Object Key, Class<T> Type) {
        return Open(Location).Choice(Key, Type);
    }

    public static Config Open(String Location) {
        var Local = new File(Location);
        return Local.isFile()
            ? new Config(Location, Read(Location, () -> new FileInputStream(Local)))
            : Bundled(Location);
    }

    public static Config Bundled(String Location) {
        return Bundles.computeIfAbsent(Location, Name -> new Config(Name, Read(Name, () -> Resource(Name))));
    }

    private static InputStream Resource(String Location) {
        var Name = KeyName.Relative(Location);
        var Context = Thread.currentThread().getContextClassLoader();
        var Found = Context == null ? null : Context.getResourceAsStream(Name);
        return Found != null ? Found : ConfigLoader.class.getClassLoader().getResourceAsStream(Name);
    }

    private static Properties Read(String Location, Source Input) {
        try (var Data = Input.Open()) {
            if (Data == null) {
                throw new ConfigException(Location);
            }
            var Values = new Properties();
            Values.load(new InputStreamReader(Data, StandardCharsets.UTF_8));
            return Values;
        } catch (IOException | IllegalArgumentException | SecurityException Failure) {
            throw new ConfigException(Location, Failure);
        }
    }
}
