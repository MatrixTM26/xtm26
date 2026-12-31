package com.xtm26.string.naming;

import module java.base;

public final class KeyName {
    private static final char Dash = '-';
    private static final char Slash = '/';
    private static final char Dot = '.';

    private KeyName() {
    }

    public static String Of(Enum<?> Item) {
        var Result = new StringBuilder();
        for (var Letter : Item.name().toCharArray()) {
            if (Character.isUpperCase(Letter) && !Result.isEmpty()) {
                Result.append(Dash);
            }
            Result.append(Character.toLowerCase(Letter));
        }
        return Result.toString();
    }

    public static String ResourcePath(Stream<? extends Enum<?>> Segments, Enum<?> Extension) {
        var Result = new StringBuilder();
        Segments.forEach(Segment -> Result.append(Slash).append(Of(Segment)));
        return Result.append(Dot).append(Of(Extension)).toString();
    }

    public static <T extends Enum<T>> Optional<T> Match(String Value, Class<T> Type) {
        return Arrays.stream(Type.getEnumConstants())
            .filter(Item -> Item.name().equalsIgnoreCase(Value) || Of(Item).equalsIgnoreCase(Value))
            .findFirst();
    }
}
