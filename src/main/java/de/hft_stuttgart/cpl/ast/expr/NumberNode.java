package de.hft_stuttgart.cpl.ast.expr;

import de.hft_stuttgart.cpl.ast.ExpressionNode;

public class NumberNode
        extends ExpressionNode {

    private final int value;

    public NumberNode(int value) {

        this.value = value;
    }

    public int getValue() {

        return value;
    }
}