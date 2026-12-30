package com.xtm26.string.naming;

import module java.base;

import com.xtm26.string.character.symbol.Symbol;

public final class KeyName {

    private KeyName() {}

    public static String Of(Enum<?> Item) {
        var Result = new StringBuilder();
        for (var Letter : Item.name().toCharArray()) {
            if (Character.isUpperCase(Letter) && !Result.isEmpty()) {
                Result.append(Symbol.Dash);
            }
            Result.append(Character.toLowerCase(Letter));
        }
        return Result.toString();
    }

    public static <T extends Enum<T>> Optional<T> Match(String Value, Class<T> Type) {
        return Arrays.stream(Type.getEnumConstants()).filter(Item -> Item.name().equalsIgnoreCase(Value) || Of(Item).equalsIgnoreCase(Value)).findFirst();
    }
}
