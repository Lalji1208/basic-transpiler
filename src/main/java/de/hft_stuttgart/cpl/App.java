package de.hft_stuttgart.cpl;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

import de.hft_stuttgart.cpl.ast.ProgramNode;
import de.hft_stuttgart.cpl.codegen.CGenerator;
import de.hft_stuttgart.cpl.errors.RuntimeErrorException;
import de.hft_stuttgart.cpl.errors.ValidationException;
import de.hft_stuttgart.cpl.interpreter.ASTInterpreter;
import de.hft_stuttgart.cpl.validation.ProgramValidator;

public class App {

        public static void main(String[] args) {

                String inputFile = args.length > 0
                                ? args[0]
                                : "examples/test.bas";

                boolean runInterpreter = args.length > 1
                                && "--interpret".equals(args[1]);

                try {

                        GWBasic parser = new GWBasic(
                                        new FileInputStream(inputFile));

                        parser.parse();

                        ProgramNode program = parser.getProgram();

                        ProgramValidator validator = new ProgramValidator();

                        validator.validate(program);

                        System.out.println("Validation passed.");

                        if (runInterpreter) {

                                System.out.println();
                                System.out.println("=== Interpreter output ===");

                                ASTInterpreter interpreter = new ASTInterpreter();

                                interpreter.execute(program);

                                return;
                        }

                        CGenerator generator = new CGenerator();

                        String cCode = generator.generate(program);

                        Path outputPath = Path.of(
                                        "generated",
                                        "output.c").toAbsolutePath();

                        Path exePath = Path.of(
                                        "generated",
                                        "output.exe").toAbsolutePath();

                        Files.createDirectories(outputPath.getParent());

                        Files.writeString(outputPath, cCode);

                        System.out.println("C code written to:");
                        System.out.println(outputPath);

                        String gccCommand = "gcc \""
                                        + outputPath.toString().replace("\\", "/")
                                        + "\" -o \""
                                        + exePath.toString().replace("\\", "/")
                                        + "\"";

                        ProcessBuilder pb = new ProcessBuilder(
                                        "C:\\msys64\\usr\\bin\\env.exe",
                                        "MSYSTEM=UCRT64",
                                        "PATH=/ucrt64/bin:/usr/bin",
                                        "C:\\msys64\\usr\\bin\\bash.exe",
                                        "-lc",
                                        gccCommand);

                        pb.redirectErrorStream(true);

                        System.out.println();
                        System.out.println("Running GCC...");

                        Process process = pb.start();

                        try (BufferedReader reader = new BufferedReader(
                                        new InputStreamReader(
                                                        process.getInputStream()))) {

                                String line;

                                while ((line = reader.readLine()) != null) {
                                        System.out.println("GCC> " + line);
                                }
                        }

                        int result = process.waitFor();

                        System.out.println("GCC exit code = " + result);

                        if (result != 0) {

                                System.err.println();
                                System.err.println("C compilation failed.");
                                System.exit(1);
                        }

                        if (Files.exists(exePath)) {

                                System.out.println();
                                System.out.println("SUCCESS!");
                                System.out.println("Executable generated:");
                                System.out.println(exePath.toAbsolutePath());

                        } else {

                                System.err.println();
                                System.err.println("FAILED: output.exe was not created");
                                System.exit(1);
                        }

                } catch (ValidationException e) {

                        System.err.println();
                        System.err.println(e.getMessage());
                        System.exit(1);

                } catch (RuntimeErrorException e) {

                        System.err.println();
                        System.err.println(e.getMessage());
                        System.exit(1);

                } catch (Exception e) {

                        System.err.println();
                        System.err.println("ERROR:");
                        e.printStackTrace();
                        System.exit(1);
                }
        }
}
