package no.uio.aeroscript;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.misc.ParseCancellationException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;

import no.uio.aeroscript.antlr.AeroScriptLexer;
import no.uio.aeroscript.antlr.AeroScriptParser;
import no.uio.aeroscript.ast.stmt.Execution;
import no.uio.aeroscript.ast.stmt.Reaction;
import no.uio.aeroscript.ast.stmt.Statement;
import no.uio.aeroscript.runtime.Interpreter;
import no.uio.aeroscript.runtime.REPL;
import no.uio.aeroscript.runtime.RuntimeState;
import no.uio.aeroscript.type.Memory;
import no.uio.aeroscript.type.Point;

import no.uio.aeroscript.runtime.*;

public class Main {
    public static void main(String[] args) {
        System.setProperty("org.jline.terminal.dumb", "true");
        HashMap<Memory, Object> heap = new HashMap<>();
        ArrayList<Statement> statements = new ArrayList<>();
        float batteryLevel;
        Point initialPosition;

        if (args.length < 1) {
            System.err.println("Usage: java -jar aeroscript.jar <path to file> [-b <battery level>] [-p <x> <y>]");
            System.exit(1);
        }
        String path = args[0];
        // check if the user used the option -b to set the battery level
        if (args.length > 1 && args[1].equals("-b")) {
            batteryLevel = Float.parseFloat(args[2]);
        } else if (args.length > 3 && args[4].equals("-b")) {
            batteryLevel = Float.parseFloat(args[5]);
        } else {
            batteryLevel = 100.0f;
        }

        // check if the user used the option -p to set the initial position
        if (args.length > 1 && args[1].equals("-p")) {
            initialPosition = new Point(Float.parseFloat(args[2]), Float.parseFloat(args[3]));
        } else if (args.length > 3 && args[3].equals("-p")) {
            initialPosition = new Point(Float.parseFloat(args[4]), Float.parseFloat(args[5]));
        } else {
            initialPosition = new Point(0.0f, 0.0f);
        }

        // didn't use, but kept it, in case its needed for assignment 3
        float initialX = initialPosition.getX();
        float initialY = initialPosition.getY();
        float initialZ = 0.0f;

        HashMap<Memory, HashMap<String, Object>> variables = new HashMap<>();
        variables.put(Memory.VARIABLES, new HashMap<>());
        HashMap<String, Object> vars = variables.get(Memory.VARIABLES);

        vars.put("initial position", initialPosition);
        vars.put("current position", initialPosition);
        vars.put("battery level", batteryLevel);
        vars.put("initial battery level", batteryLevel);
        vars.put("distance travelled", 0.0f);
        vars.put("altitude", 0.0f);

        heap.put(Memory.VARIABLES, vars);
        try {
            String content = new String(Files.readAllBytes(Paths.get(path)));
            try {
                // Read all bytes of the file for parsing using the interpreter.
                AeroScriptLexer lexer = new AeroScriptLexer(CharStreams.fromString(content));
                CommonTokenStream tokens = new CommonTokenStream(lexer);
                AeroScriptParser parser = new AeroScriptParser(tokens);
                AeroScriptParser.ProgramContext programContext = parser.program();

                //Oblig 4

                TypeChecker typechecker = new TypeChecker(programContext);
                typechecker.check();

                Interpreter interpreter = new Interpreter(heap, statements);
                RuntimeState runtimeState = new RuntimeState(initialPosition, batteryLevel, heap);
                ArrayList<Execution> executions = interpreter.visitProgram(programContext);
                
                for (Execution exec : executions) {
                    runtimeState.addExecution(exec);
                }

                // TODO: test
                System.out.println("== Registering events before execution begins ==");
                for (Execution exec : executions) {
                    for (Statement stmt : exec.getStatements()) {
                        if (stmt instanceof Reaction reaction) {
                            reaction.register(runtimeState);
                        }
                    }
                }

                // HashMap<String, Runnable> listeners = new HashMap<>();
                // System.out.println("== Registering events before execution begins ==");
                // for (Execution exec : executions) {
                //     for (Statement stmt : exec.getStatements()) {
                //         if (stmt instanceof Reaction reaction) {
                //             reaction.register(runtimeState); // reaction registers itself in runtimeState
                //             // Also store in REPL listeners map
                //             String eventKey = (reaction.getEventType().equals("message") && reaction.getMessageId() != null)
                //                     ? "message[" + reaction.getMessageId() + "]"
                //                     : reaction.getEventType();
                //             listeners.put(eventKey, () -> runtimeState.enterMode(reaction.getTargetMode()));
                //         }
                //     }
                // }

                // Find start execution
                Execution currentExecution = interpreter.getStartExecution();
                if (currentExecution == null) {
                    System.err.println("No start mode found (must begin with '->').");
                    System.exit(1);
                }

                //TODO: test
                try {
                    runtimeState.enterMode(currentExecution.getName());
                } catch (RuntimeException e) {
                    System.err.println(e.getMessage());
                    System.err.println("[ABORTING EXECUTION]");
                }

                // Execute all modes sequentially
                // while (currentExecution != null) {
                //     System.out.println("\n== Executing mode: " + currentExecution.getName() + " ==");

                //     // Tells user what to write to start execution
                //     System.out.print("Write ");
                //     for (Statement stmt : currentExecution.getStatements()) {
                //         if (stmt instanceof Reaction reaction) {
                //             if ("message".equals(reaction.getEventType()) && reaction.getMessageId() != null) {
                //                 System.out.print("\"" + reaction.getMessageId() + "\" ");
                //             }
                //         }
                //     }
                //     System.out.println("to begin\n");

                //     String nextMode = currentExecution.execute(runtimeState, heap);
                //     if (nextMode != null) currentExecution = interpreter.getExecution(nextMode);
                //     else if (runtimeState.getCurrentExecution() != currentExecution) 
                //     currentExecution = interpreter.getExecution(nextMode);
                // }

                // Start REPL for message triggers
                //TODO:  runtimeState.getListeners() er runtimestat
                REPL repl = new REPL(heap, runtimeState.getListeners(), interpreter.getStartExecution());
                LineReader reader = LineReaderBuilder.builder().build();
                while (!repl.isTerminating()) {
                    String line = reader.readLine("aeroscript> ").trim();
                    if (!line.isEmpty()) {
                        String[] parts = line.split("\\s+", 2);
                        String cmd = parts[0];
                        String param = parts.length > 1 ? parts[1] : "";
                        repl.command(cmd, param);
                    }
                }

                //TODO: move to enterMode?
                // Print the initial position, initial battery capacity, final position, final battery level and distance travelled here
                System.out.println("\nExecution complete!");
                System.out.println("------------------------------");
                System.out.println("Initial position: " + initialPosition);
                System.out.println("Final position:   " + runtimeState.getPosition());
                System.out.println("Altitude:         " + runtimeState.getAltitude());
                System.out.println("Battery level:    " + runtimeState.getBattery());
                System.out.println("Distance travelled: " + runtimeState.getDistanceTravelled());
                System.out.println("------------------------------");

            } catch (ParseCancellationException e) {
                System.err.println("Parser error: " + e.getMessage());
            }
        }  catch (/*IOException e*/Exception e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }
}
