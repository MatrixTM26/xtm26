package com.xtm26.stdio.output.border;

import module java.base;

import com.xtm26.system.exception.InputException;

public record BorderSpacing(int Top, int Right, int Bottom, int Left) {
    private enum Side {
        Top,
        Right,
        Bottom,
        Left
    }

    public BorderSpacing {
        Top = Math.max(Top, 0);
        Right = Math.max(Right, 0);
        Bottom = Math.max(Bottom, 0);
        Left = Math.max(Left, 0);
    }

    public static BorderSpacing Of(List<Integer> Sides) {
        if (Sides.size() != Side.values().length) {
            throw new InputException(Sides.toString());
        }
        return new BorderSpacing(Sides.get(Side.Top.ordinal()), Sides.get(Side.Right.ordinal()), Sides.get(Side.Bottom.ordinal()), Sides.get(Side.Left.ordinal()));
    }
}
