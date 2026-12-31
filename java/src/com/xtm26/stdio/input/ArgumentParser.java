package com.xtm26.stdio.input;

import module java.base;

import com.xtm26.string.naming.KeyName;
import com.xtm26.system.loader.ConfigLoader;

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
        Aliases,
        AliasSeparator
    }

    public record Parsed(Map<String, String> Options, List<String> Values) {
        public boolean Has(Enum<?> Key) {
            return Options.containsKey(KeyName.Of(Key));
        }

        public Optional<String> Find(Enum<?> Key) {
            return Optional.ofNullable(Options.get(KeyName.Of(Key)));
        }
    }

    private static final ConfigLoader.Config Settings = ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Input, Resource.ArgumentParser);

    private ArgumentParser() {
    }

    public static String Prefix() {
        return Settings.Text(Setting.OptionPrefix);
    }

    public static Parsed Parse(String[] Tokens, Enum<?>... Flags) {
        var Prefix = Prefix();
        var Separator = Pattern.quote(Settings.Text(Setting.ValueSeparator));
        var Switches = Arrays.stream(Flags).map(KeyName::Of).collect(Collectors.toSet());
        var Divider = Pattern.quote(Settings.Text(Setting.AliasSeparator));
        var Aliases = Settings.Items(Setting.Aliases).stream()
            .map(Pair -> Pair.split(Divider, 2))
            .collect(Collectors.toMap(Pair -> Pair[0], Pair -> Pair[1]));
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
}
