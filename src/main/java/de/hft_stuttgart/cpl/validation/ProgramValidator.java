package de.hft_stuttgart.cpl.validation;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import de.hft_stuttgart.cpl.ast.*;
import de.hft_stuttgart.cpl.ast.expr.*;
import de.hft_stuttgart.cpl.errors.ValidationException;

public class ProgramValidator {

    public void validate(ProgramNode program)
            throws ValidationException {

        List<LineNode> lines = program.getLines();

        Set<Integer> lineNumbers = new HashSet<>();

        for (LineNode line : lines) {

            int number = line.getLineNumber();

            if (!lineNumbers.add(number)) {

                throw new ValidationException(
                        number,
                        "Duplicate line number "
                                + number);
            }
        }

        for (LineNode line : lines) {

            validateStatement(
                    line.getStatement(),
                    line.getLineNumber(),
                    lineNumbers);
        }

        validateVariables(program);
    }

    private void validateStatement(
            StatementNode stmt,
            int lineNumber,
            Set<Integer> lineNumbers)
            throws ValidationException {

        if (stmt instanceof GotoNode gotoNode) {

            int target = gotoNode.getLineNumber();

            if (!lineNumbers.contains(target)) {

                throw new ValidationException(
                        lineNumber,
                        "GOTO target line "
                                + target
                                + " does not exist");
            }
        }

        else if (stmt instanceof WhileNode whileNode) {

            for (LineNode bodyLine : whileNode.getBody()) {

                validateStatement(
                        bodyLine.getStatement(),
                        bodyLine.getLineNumber(),
                        lineNumbers);
            }
        }

        else if (stmt instanceof IfNode ifNode) {

            validateStatement(
                    ifNode.getStatement(),
                    lineNumber,
                    lineNumbers);
        }

        else if (stmt instanceof ForNode forNode) {

            if (forNode.getStep() instanceof NumberNode stepNode
                    && stepNode.getValue() == 0) {

                throw new ValidationException(
                        lineNumber,
                        "FOR step cannot be zero");
            }

            for (LineNode bodyLine : forNode.getBody()) {

                validateStatement(
                        bodyLine.getStatement(),
                        bodyLine.getLineNumber(),
                        lineNumbers);
            }
        }
    }

    private void validateVariables(
            ProgramNode program)
            throws ValidationException {

        Set<String> assigned = new HashSet<>();
        Set<String> used = new HashSet<>();

        for (LineNode line : program.getLines()) {

            collectAssigned(
                    line.getStatement(),
                    assigned);

            collectUsed(
                    line.getStatement(),
                    used);
        }

        for (String variable : used) {

            if (!assigned.contains(variable)) {

                throw new ValidationException(
                        "Undefined variable '"
                                + variable
                                + "' (used but never assigned via LET, INPUT, or FOR)");
            }
        }
    }

    private void collectAssigned(
            StatementNode stmt,
            Set<String> assigned) {

        if (stmt instanceof LetNode letNode) {

            assigned.add(
                    letNode.getVariableName());
        }

        else if (stmt instanceof InputNode inputNode) {

            assigned.add(
                    inputNode.getVariableName());
        }

        else if (stmt instanceof ForNode forNode) {

            assigned.add(
                    forNode.getVariableName());

            for (LineNode line : forNode.getBody()) {

                collectAssigned(
                        line.getStatement(),
                        assigned);
            }
        }

        else if (stmt instanceof WhileNode whileNode) {

            for (LineNode line : whileNode.getBody()) {

                collectAssigned(
                        line.getStatement(),
                        assigned);
            }
        }

        else if (stmt instanceof IfNode ifNode) {

            collectAssigned(
                    ifNode.getStatement(),
                    assigned);
        }
    }

    private void collectUsed(
            StatementNode stmt,
            Set<String> used) {

        if (stmt instanceof LetNode letNode) {

            collectExpression(
                    letNode.getExpression(),
                    used);
        }

        else if (stmt instanceof PrintNode printNode) {

            collectExpression(
                    printNode.getExpression(),
                    used);
        }

        else if (stmt instanceof WhileNode whileNode) {

            collectExpression(
                    whileNode.getCondition(),
                    used);

            for (LineNode line : whileNode.getBody()) {

                collectUsed(
                        line.getStatement(),
                        used);
            }
        }

        else if (stmt instanceof IfNode ifNode) {

            collectExpression(
                    ifNode.getCondition(),
                    used);

            collectUsed(
                    ifNode.getStatement(),
                    used);
        }

        else if (stmt instanceof ForNode forNode) {

            collectExpression(forNode.getStart(), used);
            collectExpression(forNode.getEnd(), used);

            if (forNode.getStep() != null) {
                collectExpression(forNode.getStep(), used);
            }

            for (LineNode line : forNode.getBody()) {

                collectUsed(
                        line.getStatement(),
                        used);
            }
        }
    }

    private void collectExpression(
            ExpressionNode expr,
            Set<String> used) {

        if (expr instanceof VariableNode variableNode) {

            used.add(variableNode.getName());
        }

        else if (expr instanceof BinaryExpressionNode binaryNode) {

            collectExpression(binaryNode.getLeft(), used);
            collectExpression(binaryNode.getRight(), used);
        }

        else if (expr instanceof ComparisonExpressionNode comparisonNode) {

            collectExpression(comparisonNode.getLeft(), used);
            collectExpression(comparisonNode.getRight(), used);
        }
    }
}
