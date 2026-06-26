package de.hft_stuttgart.cpl.interpreter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import de.hft_stuttgart.cpl.ast.*;
import de.hft_stuttgart.cpl.ast.expr.*;

public class ASTInterpreter {

    private static final int TERMINATE = -1;

    private final HashMap<String, Integer> variables = new HashMap<>();

    private final Scanner inputScanner = new Scanner(System.in);

    public void execute(
            ProgramNode program) {

        List<LineNode> lines = program.getLines();

        Map<Integer, Integer> lineIndex = new HashMap<>();

        for (int i = 0; i < lines.size(); i++) {

            lineIndex.put(
                    lines.get(i).getLineNumber(),
                    i);
        }

        int pc = 0;

        while (pc < lines.size()) {

            Integer control = executeStatement(
                    lines.get(pc).getStatement());

            if (control != null && control == TERMINATE) {
                break;
            }

            if (control != null) {
                pc = lineIndex.get(control);
            } else {
                pc++;
            }
        }
    }

    private Integer executeStatement(
            StatementNode stmt) {

        if (stmt instanceof LetNode letNode) {

            int value = evaluate(
                    letNode.getExpression());

            variables.put(
                    letNode.getVariableName(),
                    value);
        }

        else if (stmt instanceof PrintNode printNode) {

            int value = evaluate(
                    printNode.getExpression());

            System.out.println(value);
        }

        else if (stmt instanceof WhileNode whileNode) {

            while (evaluate(
                    whileNode.getCondition()) != 0) {

                for (LineNode bodyLine : whileNode.getBody()) {

                    Integer control = executeStatement(
                            bodyLine.getStatement());

                    if (control != null) {
                        return control;
                    }
                }
            }
        }

        else if (stmt instanceof IfNode ifNode) {

            if (evaluate(ifNode.getCondition()) != 0) {

                return executeStatement(
                        ifNode.getStatement());
            }
        }

        else if (stmt instanceof InputNode inputNode) {

            variables.put(
                    inputNode.getVariableName(),
                    inputScanner.nextInt());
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
                    : evaluate(forNode.getStep());

            int end = evaluate(forNode.getEnd());

            for (int i = evaluate(forNode.getStart());
                    step > 0 ? i <= end : i >= end;
                    i += step) {

                variables.put(
                        forNode.getVariableName(),
                        i);

                for (LineNode bodyLine : forNode.getBody()) {

                    Integer control = executeStatement(
                            bodyLine.getStatement());

                    if (control != null) {
                        return control;
                    }
                }
            }
        }

        return null;
    }

    private int evaluate(
            ExpressionNode expr) {

        if (expr instanceof NumberNode numberNode) {

            return numberNode.getValue();
        }

        if (expr instanceof VariableNode variableNode) {

            return variables.get(
                    variableNode.getName());
        }

        if (expr instanceof BinaryExpressionNode binaryNode) {

            int left = evaluate(
                    binaryNode.getLeft());

            int right = evaluate(
                    binaryNode.getRight());

            switch (binaryNode.getOperator()) {

                case "+":
                    return left + right;

                case "-":
                    return left - right;

                case "*":
                    return left * right;

                case "/":
                    return left / right;
            }
        }

        if (expr instanceof ComparisonExpressionNode comparisonNode) {

            int left = evaluate(
                    comparisonNode.getLeft());

            int right = evaluate(
                    comparisonNode.getRight());

            return switch (comparisonNode.getOperator()) {

                case "=" -> left == right ? 1 : 0;

                case "<>" -> left != right ? 1 : 0;

                case "<" -> left < right ? 1 : 0;

                case ">" -> left > right ? 1 : 0;

                case "<=" -> left <= right ? 1 : 0;

                case ">=" -> left >= right ? 1 : 0;

                default -> throw new RuntimeException(
                        "Unknown comparison operator");
            };
        }

        throw new RuntimeException(
                "Unknown expression");
    }
}
