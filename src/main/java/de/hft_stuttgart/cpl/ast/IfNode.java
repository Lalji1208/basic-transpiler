package de.hft_stuttgart.cpl.ast;

public class IfNode extends StatementNode {

    private final ExpressionNode condition;

    private final StatementNode statement;

    public IfNode(
            ExpressionNode condition,
            StatementNode statement) {

        this.condition = condition;
        this.statement = statement;
    }

    public ExpressionNode getCondition() {
        return condition;
    }

    public StatementNode getStatement() {
        return statement;
    }
}
