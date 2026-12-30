package com.xtm26.string.character.width;

public enum TextAlign {
    Left,
    Center,
    Right;

    public int Before(int Free) {
        return switch (this) {
            case Left -> 0;
            case Center -> Free / 2;
            case Right -> Free;
        };
    }
}
