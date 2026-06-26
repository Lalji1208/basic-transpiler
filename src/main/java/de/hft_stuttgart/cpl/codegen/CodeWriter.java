package de.hft_stuttgart.cpl.codegen;

public class CodeWriter {

    private final StringBuilder builder = new StringBuilder();

    private int indent = 0;

    public void indent() {
        indent++;
    }

    public void unindent() {
        indent--;
    }

    public void writeln(String text) {

        for (int i = 0; i < indent; i++) {
            builder.append("    ");
        }

        builder.append(text);
        builder.append("\n");
    }

    public String getCode() {
        return builder.toString();
    }
}