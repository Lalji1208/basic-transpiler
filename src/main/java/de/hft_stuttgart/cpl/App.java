package de.hft_stuttgart.cpl;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

import de.hft_stuttgart.cpl.ast.ProgramNode;
import de.hft_stuttgart.cpl.codegen.CGenerator;

public class App {

        public static void main(String[] args) {

                try {

                        // Parse BASIC file
                        GWBasic parser = new GWBasic(
                                        new FileInputStream("examples/test_goto.bas"));

                        parser.parse();

                        ProgramNode program = parser.getProgram();

                        // Generate C code
                        CGenerator generator = new CGenerator();

                        String cCode = generator.generate(program);

                        // Create output paths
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

                        System.out.println();
                        System.out.println("=== DEBUG INFO ===");
                        System.out.println("Working directory: "
                                        + System.getProperty("user.dir"));
                        System.out.println("output.c exists: "
                                        + Files.exists(outputPath));
                        System.out.println();

                        // Build GCC command using absolute paths
                        String gccCommand = "gcc \"" +
                                        outputPath.toString().replace("\\", "/") +
                                        "\" -o \"" +
                                        exePath.toString().replace("\\", "/") +
                                        "\"";

                        // Run GCC inside MSYS2 UCRT64 environment
                        ProcessBuilder pb = new ProcessBuilder(
                                        "C:\\msys64\\usr\\bin\\env.exe",
                                        "MSYSTEM=UCRT64",
                                        "PATH=/ucrt64/bin:/usr/bin",
                                        "C:\\msys64\\usr\\bin\\bash.exe",
                                        "-lc",
                                        gccCommand);

                        pb.redirectErrorStream(true);

                        System.out.println("Running GCC:");
                        System.out.println(pb.command());
                        System.out.println();

                        System.out.println("GCC command:");
                        System.out.println(gccCommand);
                        System.out.println();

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

                        System.out.println();
                        System.out.println("GCC exit code = " + result);

                        if (Files.exists(exePath)) {

                                System.out.println();
                                System.out.println("SUCCESS!");
                                System.out.println("Executable generated:");
                                System.out.println(exePath.toAbsolutePath());

                        } else {

                                System.out.println();
                                System.out.println("FAILED!");
                                System.out.println("output.exe was not created");

                                if (!Files.exists(outputPath)) {
                                        System.out.println("output.c does not exist!");
                                }

                                if (!Files.exists(exePath)) {
                                        System.out.println("output.exe does not exist!");
                                }
                        }

                } catch (Exception e) {

                        System.err.println();
                        System.err.println("ERROR:");
                        e.printStackTrace();
                }
        }
}