package de.hft_stuttgart.cpl.ast;

public class PrintNode
        extends StatementNode {

    private final ExpressionNode expression;

    public PrintNode(
            ExpressionNode expression) {

        this.expression = expression;
    }

    public ExpressionNode getExpression() {

        return expression;
    }
}