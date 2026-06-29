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
        out.writeln("#include <stdlib.h>");
        out.writeln("");
        out.writeln("static void runtime_error(int line, const char *message) {");
        out.writeln("    fprintf(stderr, \"Runtime error at line %d: %s\\n\", line, message);");
        out.writeln("    exit(1);");
        out.writeln("}");
        out.writeln("");

        out.writeln("int main() {");
        out.indent();

        collectVariables(program);

        for (String variable : variables) {

            out.writeln("int " + variable + " = 0;");
            out.writeln("int " + variable + "_defined = 0;");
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
                    line.getLineNumber(),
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
            int lineNumber,
            CodeWriter out) {

        if (stmt instanceof LetNode letNode) {

            out.writeln(
                    letNode.getVariableName()
                            + " = "
                            + generateExpression(
                                    letNode.getExpression(),
                                    lineNumber)
                            + ";");

            out.writeln(
                    letNode.getVariableName()
                            + "_defined = 1;");
        }

        else if (stmt instanceof PrintNode printNode) {

            out.writeln(
                    "printf(\"%d\\n\", "
                            + generateExpression(
                                    printNode.getExpression(),
                                    lineNumber)
                            + ");");
        }

        else if (stmt instanceof WhileNode whileNode) {

            out.writeln(
                    "while ("
                            + generateExpression(
                                    whileNode.getCondition(),
                                    lineNumber)
                            + ") {");

            out.indent();

            for (LineNode line : whileNode.getBody()) {

                generateStatement(
                        line.getStatement(),
                        line.getLineNumber(),
                        out);
            }

            out.unindent();

            out.writeln("}");
        }

        else if (stmt instanceof IfNode ifNode) {

            out.writeln(
                    "if ("
                            + generateExpression(
                                    ifNode.getCondition(),
                                    lineNumber)
                            + ") {");

            out.indent();

            generateStatement(
                    ifNode.getStatement(),
                    lineNumber,
                    out);

            out.unindent();

            out.writeln("}");
        }

        else if (stmt instanceof InputNode inputNode) {

            String variable = inputNode.getVariableName();

            out.writeln(
                    "if (scanf(\"%d\", &"
                            + variable
                            + ") != 1) {");

            out.indent();

            out.writeln(
                    "runtime_error("
                            + lineNumber
                            + ", \"INPUT expects an integer value\");");

            out.unindent();

            out.writeln("}");

            out.writeln(variable + "_defined = 1;");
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
                    forNode.getStart(),
                    lineNumber);

            String end = generateExpression(
                    forNode.getEnd(),
                    lineNumber);

            String step = forNode.getStep() == null
                    ? "1"
                    : generateExpression(
                            forNode.getStep(),
                            lineNumber);

            if (forNode.getStep() instanceof NumberNode stepNode
                    && stepNode.getValue() == 0) {

                out.writeln(
                        "runtime_error("
                                + lineNumber
                                + ", \"FOR step cannot be zero\");");
            }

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

            out.writeln(variable + "_defined = 1;");

            for (LineNode line : forNode.getBody()) {

                generateStatement(
                        line.getStatement(),
                        line.getLineNumber(),
                        out);
            }

            out.unindent();

            out.writeln("}");
        }
    }

    private String generateExpression(
            ExpressionNode expr,
            int lineNumber) {

        if (expr instanceof NumberNode n) {

            return Integer.toString(
                    n.getValue());
        }

        if (expr instanceof VariableNode v) {

            String name = v.getName();

            return "((" + name + "_defined) ? " + name
                    + " : (runtime_error("
                    + lineNumber
                    + ", \"Undefined variable '"
                    + name
                    + "'\"), 0))";
        }

        if (expr instanceof BinaryExpressionNode b) {

            if ("/".equals(b.getOperator())) {

                String right = generateExpression(
                        b.getRight(),
                        lineNumber);

                return "(("
                        + right
                        + " == 0) ? (runtime_error("
                        + lineNumber
                        + ", \"Division by zero\"), 0) : ("
                        + generateExpression(
                                b.getLeft(),
                                lineNumber)
                        + " / "
                        + right
                        + "))";
            }

            return "("
                    + generateExpression(
                            b.getLeft(),
                            lineNumber)
                    + " "
                    + b.getOperator()
                    + " "
                    + generateExpression(
                            b.getRight(),
                            lineNumber)
                    + ")";
        }

        if (expr instanceof ComparisonExpressionNode c) {

            return "("
                    + generateExpression(
                            c.getLeft(),
                            lineNumber)
                    + " "
                    + mapComparisonOperator(
                            c.getOperator())
                    + " "
                    + generateExpression(
                            c.getRight(),
                            lineNumber)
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
