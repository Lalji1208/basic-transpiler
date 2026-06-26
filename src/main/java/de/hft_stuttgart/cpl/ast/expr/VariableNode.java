package de.hft_stuttgart.cpl.ast.expr;

import de.hft_stuttgart.cpl.ast.ExpressionNode;

public class VariableNode
        extends ExpressionNode {

    private final String name;

    public VariableNode(String name) {

        this.name = name;
    }

    public String getName() {

        return name;
    }
}