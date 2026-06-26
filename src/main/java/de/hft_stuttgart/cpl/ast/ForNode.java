package de.hft_stuttgart.cpl.ast;

import java.util.List;

public class ForNode extends StatementNode {

    private final String variableName;

    private final ExpressionNode start;

    private final ExpressionNode end;

    private final ExpressionNode step;

    private final List<LineNode> body;

    public ForNode(
            String variableName,
            ExpressionNode start,
            ExpressionNode end,
            ExpressionNode step,
            List<LineNode> body) {

        this.variableName = variableName;
        this.start = start;
        this.end = end;
        this.step = step;
        this.body = body;
    }

    public String getVariableName() {
        return variableName;
    }

    public ExpressionNode getStart() {
        return start;
    }

    public ExpressionNode getEnd() {
        return end;
    }

    public ExpressionNode getStep() {
        return step;
    }

    public List<LineNode> getBody() {
        return body;
    }
}
