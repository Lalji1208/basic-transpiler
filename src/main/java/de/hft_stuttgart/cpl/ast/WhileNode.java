package de.hft_stuttgart.cpl.ast;

import java.util.List;
import de.hft_stuttgart.cpl.ast.ExpressionNode;

public class WhileNode extends StatementNode {

    private final ExpressionNode condition;

    private final List<LineNode> body;

    public WhileNode(
            ExpressionNode condition,
            List<LineNode> body) {

        this.condition = condition;
        this.body = body;
    }

    public ExpressionNode getCondition() {
        return condition;
    }

    public List<LineNode> getBody() {
        return body;
    }
}