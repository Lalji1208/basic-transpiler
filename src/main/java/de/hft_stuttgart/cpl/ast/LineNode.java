package de.hft_stuttgart.cpl.ast;

public class LineNode {

    private final int lineNumber;

    private final StatementNode statement;

    public LineNode(
            int lineNumber,
            StatementNode statement) {

        this.lineNumber = lineNumber;
        this.statement = statement;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public StatementNode getStatement() {
        return statement;
    }
}