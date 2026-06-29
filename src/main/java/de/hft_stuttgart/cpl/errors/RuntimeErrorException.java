package de.hft_stuttgart.cpl.errors;

public class RuntimeErrorException extends RuntimeException {

    private final int lineNumber;

    public RuntimeErrorException(
            int lineNumber,
            String message) {

        super(formatMessage(lineNumber, message));
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    private static String formatMessage(
            int lineNumber,
            String message) {

        return "Runtime error at line "
                + lineNumber
                + ": "
                + message;
    }
}
