package de.hft_stuttgart.cpl.ast;

public class LetNode
        extends StatementNode {

    private final String variableName;

    private final ExpressionNode expression;

    public LetNode(
            String variableName,
            ExpressionNode expression) {

        this.variableName = variableName;
        this.expression = expression;
    }

    public String getVariableName() {

        return variableName;
    }

    public ExpressionNode getExpression() {

        return expression;
    }
}