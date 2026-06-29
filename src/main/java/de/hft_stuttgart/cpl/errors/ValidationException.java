package de.hft_stuttgart.cpl.errors;

public class ValidationException extends Exception {

    private final int lineNumber;

    public ValidationException(
            int lineNumber,
            String message) {

        super(formatMessage(lineNumber, message));
        this.lineNumber = lineNumber;
    }

    public ValidationException(String message) {

        super(message);
        this.lineNumber = -1;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    private static String formatMessage(
            int lineNumber,
            String message) {

        if (lineNumber > 0) {
            return "Validation error at line "
                    + lineNumber
                    + ": "
                    + message;
        }

        return "Validation error: " + message;
    }
}
