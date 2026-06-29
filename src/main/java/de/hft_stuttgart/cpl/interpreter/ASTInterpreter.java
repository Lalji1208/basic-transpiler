package de.hft_stuttgart.cpl.interpreter;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import de.hft_stuttgart.cpl.ast.*;
import de.hft_stuttgart.cpl.ast.expr.*;
import de.hft_stuttgart.cpl.errors.RuntimeErrorException;

public class ASTInterpreter {

    private static final int TERMINATE = -1;

    private final HashMap<String, Integer> variables = new HashMap<>();

    private final Set<String> definedVariables = new HashSet<>();

    private final Scanner inputScanner = new Scanner(System.in);

    private Map<Integer, Integer> lineIndex;

    private List<LineNode> lines;

    public void execute(
            ProgramNode program) {

        lines = program.getLines();

        lineIndex = new HashMap<>();

        for (int i = 0; i < lines.size(); i++) {

            lineIndex.put(
                    lines.get(i).getLineNumber(),
                    i);
        }

        int pc = 0;

        while (pc < lines.size()) {

            LineNode currentLine = lines.get(pc);

            Integer control = executeStatement(
                    currentLine.getStatement(),
                    currentLine.getLineNumber());

            if (control != null && control == TERMINATE) {
                break;
            }

            if (control != null) {

                Integer targetIndex = lineIndex.get(control);

                if (targetIndex == null) {

                    throw new RuntimeErrorException(
                            currentLine.getLineNumber(),
                            "GOTO target line "
                                    + control
                                    + " does not exist");
                }

                pc = targetIndex;
            } else {
                pc++;
            }
        }
    }

    private Integer executeStatement(
            StatementNode stmt,
            int lineNumber) {

        if (stmt instanceof LetNode letNode) {

            int value = evaluate(
                    letNode.getExpression(),
                    lineNumber);

            variables.put(
                    letNode.getVariableName(),
                    value);

            definedVariables.add(
                    letNode.getVariableName());
        }

        else if (stmt instanceof PrintNode printNode) {

            int value = evaluate(
                    printNode.getExpression(),
                    lineNumber);

            System.out.println(value);
        }

        else if (stmt instanceof WhileNode whileNode) {

            while (evaluate(
                    whileNode.getCondition(),
                    lineNumber) != 0) {

                for (LineNode bodyLine : whileNode.getBody()) {

                    Integer control = executeStatement(
                            bodyLine.getStatement(),
                            bodyLine.getLineNumber());

                    if (control != null) {
                        return control;
                    }
                }
            }
        }

        else if (stmt instanceof IfNode ifNode) {

            if (evaluate(
                    ifNode.getCondition(),
                    lineNumber) != 0) {

                return executeStatement(
                        ifNode.getStatement(),
                        lineNumber);
            }
        }

        else if (stmt instanceof InputNode inputNode) {

            if (!inputScanner.hasNextInt()) {

                throw new RuntimeErrorException(
                        lineNumber,
                        "INPUT expects an integer value");
            }

            variables.put(
                    inputNode.getVariableName(),
                    inputScanner.nextInt());

            definedVariables.add(
                    inputNode.getVariableName());
        }

        else if (stmt instanceof EndNode) {

            return TERMINATE;
        }

        else if (stmt instanceof GotoNode gotoNode) {

            return gotoNode.getLineNumber();
        }

        else if (stmt instanceof ForNode forNode) {

            int step = forNode.getStep() == null
                    ? 1
                    : evaluate(
                            forNode.getStep(),
                            lineNumber);

            if (step == 0) {

                throw new RuntimeErrorException(
                        lineNumber,
                        "FOR step cannot be zero");
            }

            int end = evaluate(
                    forNode.getEnd(),
                    lineNumber);

            for (int i = evaluate(
                    forNode.getStart(),
                    lineNumber);
                    step > 0 ? i <= end : i >= end;
                    i += step) {

                variables.put(
                        forNode.getVariableName(),
                        i);

                definedVariables.add(
                        forNode.getVariableName());

                for (LineNode bodyLine : forNode.getBody()) {

                    Integer control = executeStatement(
                            bodyLine.getStatement(),
                            bodyLine.getLineNumber());

                    if (control != null) {
                        return control;
                    }
                }
            }
        }

        return null;
    }

    private int evaluate(
            ExpressionNode expr,
            int lineNumber) {

        if (expr instanceof NumberNode numberNode) {

            return numberNode.getValue();
        }

        if (expr instanceof VariableNode variableNode) {

            String name = variableNode.getName();

            if (!definedVariables.contains(name)) {

                throw new RuntimeErrorException(
                        lineNumber,
                        "Undefined variable '"
                                + name
                                + "'");
            }

            return variables.get(name);
        }

        if (expr instanceof BinaryExpressionNode binaryNode) {

            int left = evaluate(
                    binaryNode.getLeft(),
                    lineNumber);

            int right = evaluate(
                    binaryNode.getRight(),
                    lineNumber);

            switch (binaryNode.getOperator()) {

                case "+":
                    return left + right;

                case "-":
                    return left - right;

                case "*":
                    return left * right;

                case "/":
                    if (right == 0) {

                        throw new RuntimeErrorException(
                                lineNumber,
                                "Division by zero");
                    }

                    return left / right;
            }
        }

        if (expr instanceof ComparisonExpressionNode comparisonNode) {

            int left = evaluate(
                    comparisonNode.getLeft(),
                    lineNumber);

            int right = evaluate(
                    comparisonNode.getRight(),
                    lineNumber);

            return switch (comparisonNode.getOperator()) {

                case "=" -> left == right ? 1 : 0;

                case "<>" -> left != right ? 1 : 0;

                case "<" -> left < right ? 1 : 0;

                case ">" -> left > right ? 1 : 0;

                case "<=" -> left <= right ? 1 : 0;

                case ">=" -> left >= right ? 1 : 0;

                default -> throw new RuntimeErrorException(
                        lineNumber,
                        "Unknown comparison operator '"
                                + comparisonNode.getOperator()
                                + "'");
            };
        }

        throw new RuntimeErrorException(
                lineNumber,
                "Unknown expression type");
    }
}
