package de.hft_stuttgart.cpl.codegen;

import java.util.HashSet;
import java.util.Set;

import de.hft_stuttgart.cpl.ast.*;
import de.hft_stuttgart.cpl.ast.expr.*;

public class CGenerator {

    private final Set<String> variables = new HashSet<>();

    public String generate(
            ProgramNode program) {

        CodeWriter out = new CodeWriter();

        out.writeln("#include <stdio.h>");
        out.writeln("");

        out.writeln("int main() {");
        out.indent();

        collectVariables(program);

        for (String variable : variables) {

            out.writeln(
                    "int " + variable + ";");
        }

        if (!variables.isEmpty()) {
            out.writeln("");
        }

        for (LineNode line : program.getLines()) {

            out.writeln(
                    "line"
                            + line.getLineNumber()
                            + ":");

            generateStatement(
                    line.getStatement(),
                    out);
        }

        out.writeln("");
        out.writeln("return 0;");

        out.unindent();
        out.writeln("}");

        return out.getCode();
    }

    private void collectVariables(
            ProgramNode program) {

        for (LineNode line : program.getLines()) {

            collectStatement(
                    line.getStatement());
        }
    }

    private void collectStatement(
            StatementNode stmt) {

        if (stmt instanceof LetNode letNode) {

            variables.add(
                    letNode.getVariableName());

            collectExpression(
                    letNode.getExpression());
        }

        else if (stmt instanceof PrintNode printNode) {

            collectExpression(
                    printNode.getExpression());
        }

        else if (stmt instanceof WhileNode whileNode) {

            collectExpression(
                    whileNode.getCondition());

            for (LineNode line : whileNode.getBody()) {

                collectStatement(
                        line.getStatement());
            }
        }

        else if (stmt instanceof IfNode ifNode) {

            collectExpression(
                    ifNode.getCondition());

            collectStatement(
                    ifNode.getStatement());
        }

        else if (stmt instanceof InputNode inputNode) {

            variables.add(
                    inputNode.getVariableName());
        }

        else if (stmt instanceof ForNode forNode) {

            variables.add(
                    forNode.getVariableName());

            collectExpression(forNode.getStart());
            collectExpression(forNode.getEnd());

            if (forNode.getStep() != null) {
                collectExpression(forNode.getStep());
            }

            for (LineNode line : forNode.getBody()) {

                collectStatement(
                        line.getStatement());
            }
        }
    }

    private void collectExpression(
            ExpressionNode expr) {

        if (expr instanceof BinaryExpressionNode binaryNode) {

            collectExpression(binaryNode.getLeft());
            collectExpression(binaryNode.getRight());
        }

        else if (expr instanceof ComparisonExpressionNode comparisonNode) {

            collectExpression(comparisonNode.getLeft());
            collectExpression(comparisonNode.getRight());
        }
    }

    private void generateStatement(
            StatementNode stmt,
            CodeWriter out) {

        if (stmt instanceof LetNode letNode) {

            out.writeln(
                    letNode.getVariableName()
                            + " = "
                            + generateExpression(
                                    letNode.getExpression())
                            + ";");
        }

        else if (stmt instanceof PrintNode printNode) {

            out.writeln(
                    "printf(\"%d\\n\", "
                            + generateExpression(
                                    printNode.getExpression())
                            + ");");
        }

        else if (stmt instanceof WhileNode whileNode) {

            out.writeln(
                    "while ("
                            + generateExpression(
                                    whileNode.getCondition())
                            + ") {");

            out.indent();

            for (LineNode line : whileNode.getBody()) {

                generateStatement(
                        line.getStatement(),
                        out);
            }

            out.unindent();

            out.writeln("}");
        }

        else if (stmt instanceof IfNode ifNode) {

            out.writeln(
                    "if ("
                            + generateExpression(
                                    ifNode.getCondition())
                            + ") {");

            out.indent();

            generateStatement(
                    ifNode.getStatement(),
                    out);

            out.unindent();

            out.writeln("}");
        }

        else if (stmt instanceof InputNode inputNode) {

            out.writeln(
                    "scanf(\"%d\", &"
                            + inputNode.getVariableName()
                            + ");");
        }

        else if (stmt instanceof EndNode) {

            out.writeln("return 0;");
        }

        else if (stmt instanceof GotoNode gotoNode) {

            out.writeln(
                    "goto line"
                            + gotoNode.getLineNumber()
                            + ";");
        }

        else if (stmt instanceof ForNode forNode) {

            String variable = forNode.getVariableName();

            String start = generateExpression(
                    forNode.getStart());

            String end = generateExpression(
                    forNode.getEnd());

            String step = forNode.getStep() == null
                    ? "1"
                    : generateExpression(
                            forNode.getStep());

            String condition = usesDescendingStep(forNode.getStep())
                    ? variable + " >= " + end
                    : variable + " <= " + end;

            out.writeln(
                    "for ("
                            + variable
                            + " = "
                            + start
                            + "; "
                            + condition
                            + "; "
                            + variable
                            + " += "
                            + step
                            + ") {");

            out.indent();

            for (LineNode line : forNode.getBody()) {

                generateStatement(
                        line.getStatement(),
                        out);
            }

            out.unindent();

            out.writeln("}");
        }
    }

    private String generateExpression(
            ExpressionNode expr) {

        if (expr instanceof NumberNode n) {

            return Integer.toString(
                    n.getValue());
        }

        if (expr instanceof VariableNode v) {

            return v.getName();
        }

        if (expr instanceof BinaryExpressionNode b) {

            return "("
                    + generateExpression(
                            b.getLeft())
                    + " "
                    + b.getOperator()
                    + " "
                    + generateExpression(
                            b.getRight())
                    + ")";
        }

        if (expr instanceof ComparisonExpressionNode c) {

            return "("
                    + generateExpression(
                            c.getLeft())
                    + " "
                    + mapComparisonOperator(
                            c.getOperator())
                    + " "
                    + generateExpression(
                            c.getRight())
                    + ")";
        }

        throw new RuntimeException(
                "Unknown expression type");
    }

    private boolean usesDescendingStep(
            ExpressionNode step) {

        if (step == null) {
            return false;
        }

        if (step instanceof NumberNode numberNode) {
            return numberNode.getValue() < 0;
        }

        return false;
    }

    private String mapComparisonOperator(
            String operator) {

        return switch (operator) {

            case "=" -> "==";

            case "<>" -> "!=";

            case "<" -> "<";

            case ">" -> ">";

            case "<=" -> "<=";

            case ">=" -> ">=";

            default -> throw new RuntimeException(
                    "Unknown comparison operator");
        };
    }
}
