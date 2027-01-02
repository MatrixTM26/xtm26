package com.xtm26.stdio.input;

import module java.base;

import com.xtm26.ConfigLoader;
import com.xtm26.string.naming.KeyName;
import com.xtm26.system.exception.InputException;
import com.xtm26.system.loader.LibrarySettings;

public final class ArgumentParser {
    private enum Resource {
        Stdio,
        Config,
        Input,
        ArgumentParser
    }

    private enum Setting {
        OptionPrefix,
        ValueSeparator,
        Terminator,
        FlagValue,
        AliasSeparator
    }

    public record Parsed(Map<String, String> Options, List<String> Values) {
        public boolean Has(Object Key) {
            return Options.containsKey(KeyName.Of(Key));
        }

        public Optional<String> Find(Object Key) {
            return Optional.ofNullable(Options.get(KeyName.Of(Key)));
        }
    }

    private static final ConfigLoader.Config Settings = LibrarySettings.Load(Resource.Stdio, Resource.Config, Resource.Input, Resource.ArgumentParser);

    private ArgumentParser() {
    }

    public static String Prefix() {
        return Settings.Text(Setting.OptionPrefix);
    }

    public static Parsed Parse(String[] Tokens, Enum<?>... Flags) {
        return Parse(Tokens, List.of(), Flags);
    }

    public static Parsed Parse(String[] Tokens, List<String> Pairs, Enum<?>... Flags) {
        var Prefix = Prefix();
        var Separator = Pattern.quote(Settings.Text(Setting.ValueSeparator));
        var Switches = Arrays.stream(Flags).map(KeyName::Of).collect(Collectors.toSet());
        var Aliases = Aliases(Pairs);
        var Queue = new ArrayDeque<>(Arrays.asList(Tokens));
        var Options = new LinkedHashMap<String, String>();
        var Values = new ArrayList<String>();

        while (!Queue.isEmpty()) {
            var Token = Queue.removeFirst();
            if (Token.equals(Settings.Text(Setting.Terminator))) {
                Values.addAll(Queue);
                break;
            }
            Token = Aliases.getOrDefault(Token, Token);
            if (!Token.startsWith(Prefix) || Token.length() == Prefix.length()) {
                Values.add(Token);
                continue;
            }
            var Parts = Token.substring(Prefix.length()).split(Separator, 2);
            var Name = Parts[0].toLowerCase(Locale.ROOT);
            if (Parts.length == 2) {
                Options.put(Name, Parts[1]);
            } else if (!Switches.contains(Name) && !Queue.isEmpty()
                && !Queue.peekFirst().startsWith(Prefix) && !Aliases.containsKey(Queue.peekFirst())) {
                    Options.put(Name, Queue.removeFirst());
                } else {
                    Options.put(Name, Settings.Text(Setting.FlagValue));
                }
        }
        return new Parsed(Collections.unmodifiableMap(Options), List.copyOf(Values));
    }

    private static Map<String, String> Aliases(List<String> Pairs) {
        var Divider = Pattern.quote(Settings.Text(Setting.AliasSeparator));
        var Result = new HashMap<String, String>();
        for (var Pair : Pairs) {
            var Parts = Pair.split(Divider, 2);
            if (Parts.length < 2) {
                throw new InputException(Pair);
            }
            Result.put(Parts[0], Parts[1]);
        }
        return Result;
    }
}
