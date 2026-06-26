package de.hft_stuttgart.cpl.ast;

public class GotoNode extends StatementNode {

    private final int lineNumber;

    public GotoNode(int lineNumber) {

        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
