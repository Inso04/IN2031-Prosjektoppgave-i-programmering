package no.uio.aeroscript;

import no.uio.aeroscript.antlr.AeroScriptLexer;
import no.uio.aeroscript.antlr.AeroScriptParser;
import no.uio.aeroscript.ast.stmt.Execution;
import no.uio.aeroscript.runtime.Interpreter;
import no.uio.aeroscript.runtime.RuntimeState; // new import
import no.uio.aeroscript.type.Memory;
import no.uio.aeroscript.type.Point;
import no.uio.aeroscript.ast.stmt.Statement;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.misc.ParseCancellationException;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;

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

                Interpreter interpreter = new Interpreter(heap, statements);
                // Continue implementation for the interpreter
                // Build executions from program
                RuntimeState runtimeState = new RuntimeState(initialPosition, batteryLevel);
                ArrayList<Execution> executions = interpreter.visitProgram(programContext);
                // Find start execution
                Execution currentExecution = interpreter.getStartExecution();
                if (currentExecution == null) {
                    System.err.println("No start mode found (must begin with '->').");
                    System.exit(1);
                }

                // Execute all modes sequentially
                while (currentExecution != null) {
                    System.out.println("\n== Executing mode: " + currentExecution.getName() + " ==");
                    String nextMode = currentExecution.execute(runtimeState);
                    if (nextMode == null) break;
                    currentExecution = interpreter.getExecution(nextMode);
                }

                // Print the initial position, initial battery capacity, final position, final battery level and distance travelled here
                System.out.println("\nExecution complete!");
                System.out.println("------------------------------");
                System.out.println("Initial position: " + initialPosition);
                System.out.println("Final position:   " + runtimeState.getPosition());
                System.out.println("Altitude:         " + runtimeState.getAltitude());
                System.out.println("Battery level:    " + runtimeState.getBattery());
                System.out.println("Distance travelled: " + runtimeState.getDistanceTravelled());
                System.out.println("------------------------------");

                System.out.println("Execution complete!");
            } catch (ParseCancellationException e) {
                System.err.println("Parser error: " + e.getMessage());
            }
        }  catch (/*IOException e*/Exception e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }
}