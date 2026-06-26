package de.hft_stuttgart.cpl.ast;

public class InputNode extends StatementNode {

    private final String variableName;

    public InputNode(String variableName) {

        this.variableName = variableName;
    }

    public String getVariableName() {
        return variableName;
    }
}
