package com.xtm26.stdio.input;

import module java.base;

import com.xtm26.string.character.symbol.Symbol;
import com.xtm26.string.naming.KeyName;
import com.xtm26.system.exception.InputException;
import com.xtm26.system.loader.ConfigLoader;

public final class ArgumentParser {

    private enum Resource { Stdio, Config, Input, ArgumentParser }

    private enum Setting { OptionPrefix, ValueSeparator, Terminator, FlagValue, Aliases }

    public record Parsed(Map<String, String> Options, List<String> Values) {

        public boolean Has(Enum<?> Key) {
            return Options.containsKey(KeyName.Of(Key));
        }

        public Optional<String> Find(Enum<?> Key) {
            return Optional.ofNullable(Options.get(KeyName.Of(Key)));
        }

        public String Text(Enum<?> Key, String Fallback) {
            return Find(Key).orElse(Fallback);
        }

        public int Number(Enum<?> Key, int Fallback) {
            try {
                return Find(Key).map(Integer::parseInt).orElse(Fallback);
            } catch (NumberFormatException Failure) {
                throw new InputException(KeyName.Of(Key), Failure);
            }
        }

        public boolean Flag(Enum<?> Key) {
            return Find(Key).map(Boolean::parseBoolean).orElse(false);
        }
    }

    private ArgumentParser() {}

    public static Parsed Parse(String[] Tokens, Enum<?>... Flags) {
        var Settings = ConfigLoader.Load(Resource.Stdio, Resource.Config, Resource.Input, Resource.ArgumentParser);
        var Prefix = Settings.Text(Setting.OptionPrefix);
        var Separator = Pattern.quote(Settings.Text(Setting.ValueSeparator));
        var Switches = Arrays.stream(Flags).map(KeyName::Of).collect(Collectors.toSet());
        var Aliases = Settings.Items(Setting.Aliases).stream().map(Pair -> Pair.split(Symbol.Colon, 2)).collect(Collectors.toMap(Pair -> Pair[0], Pair -> Pair[1]));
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
            } else if (!Switches.contains(Name) && !Queue.isEmpty() && !Queue.peekFirst().startsWith(Prefix) && !Aliases.containsKey(Queue.peekFirst())) {
                Options.put(Name, Queue.removeFirst());
            } else {
                Options.put(Name, Settings.Text(Setting.FlagValue));
            }
        }
        return new Parsed(Collections.unmodifiableMap(Options), List.copyOf(Values));
    }
}
