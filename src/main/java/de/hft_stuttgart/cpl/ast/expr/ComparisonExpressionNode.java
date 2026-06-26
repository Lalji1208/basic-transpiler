package de.hft_stuttgart.cpl.ast.expr;

import de.hft_stuttgart.cpl.ast.ExpressionNode;

public class ComparisonExpressionNode
        extends ExpressionNode {

    private final ExpressionNode left;

    private final ExpressionNode right;

    private final String operator;

    public ComparisonExpressionNode(
            ExpressionNode left,
            String operator,
            ExpressionNode right) {

        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    public ExpressionNode getLeft() {
        return left;
    }

    public ExpressionNode getRight() {
        return right;
    }

    public String getOperator() {
        return operator;
    }
}
