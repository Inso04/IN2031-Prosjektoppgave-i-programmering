package no.uio.aeroscript.runtime;

import no.uio.aeroscript.antlr.AeroScriptLexer;
import no.uio.aeroscript.antlr.AeroScriptParser;
import no.uio.aeroscript.ast.stmt.Execution;
import no.uio.aeroscript.ast.stmt.Statement;
import no.uio.aeroscript.type.Memory;
import no.uio.aeroscript.type.Point;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class InterpreterTest {
    private HashMap<Memory, Object> heap;
    //private Stack<Statement> stack;
    private ArrayList<Statement> statements;

    private void initInterpreter() {
        this.heap = new HashMap<>();
        //this.stack = new Stack<>();
        this.statements = new ArrayList<>();
        HashMap<Memory, HashMap<String, Object>> variables = new HashMap<>();
        variables.put(Memory.VARIABLES, new HashMap<>());
        HashMap<String, Object> vars = variables.get(Memory.VARIABLES);

        float batteryLevel = 100;
        int initialZ = 0;
        Point initialPosition = new Point(0, 0);

        vars.put("initial position", initialPosition);
        vars.put("current position", initialPosition);
        vars.put("altitude", initialZ);
        vars.put("initial battery level", batteryLevel);
        vars.put("battery level", batteryLevel);
        vars.put("battery low", false);
        vars.put("distance travelled", 0.0f);
        vars.put("initial execution", null);

        heap.put(Memory.VARIABLES, vars);
    }

    private AeroScriptParser.ExpressionContext parseExpression(String expression) {
        AeroScriptLexer lexer = new AeroScriptLexer(CharStreams.fromString(expression));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        AeroScriptParser parser = new AeroScriptParser(tokens);
        return parser.expression();
    }

    @Test
    void getFirstExecution() {
        initInterpreter();
        Interpreter interpreter = new Interpreter(this.heap, this.statements);

        // Implement the test, ensure I have a first execution
        // Also, if you create a new execution and set if as first in the interpreter you should get that

        String program = "-> start {}";
        AeroScriptLexer lexer = new AeroScriptLexer(CharStreams.fromString(program));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        AeroScriptParser parser = new AeroScriptParser(tokens);

        ArrayList<Execution> executions = interpreter.visitProgram(parser.program());
        assertNotNull(interpreter.getStartExecution(), "Start execution should not be null");
        assertEquals("start", interpreter.getStartExecution().getName(), "Start execution name should match");
        assertEquals(1, executions.size(), "Program should have one execution");        
    }

    @Test
    void getPosition() {
        initInterpreter();
        Interpreter interpreter = new Interpreter(this.heap, this.statements);

        @SuppressWarnings("unchecked")
        HashMap<String, Object> vars = (HashMap<String, Object>) heap.get(Memory.VARIABLES);
        Point pos = (Point) vars.get("current position");
        
        assertEquals(0.0f, pos.getX(), "Initial X position should be 0");
        assertEquals(0.0f, pos.getY(), "Initial Y position should be 0");
    }

    @Test
    void getDistanceTravelled() {
        initInterpreter();
        Interpreter interpreter = new Interpreter(this.heap, this.statements);

        @SuppressWarnings("unchecked")
        HashMap<String, Object> vars = (HashMap<String, Object>) heap.get(Memory.VARIABLES);
        float distance = (float) vars.get("distance travelled");

        assertEquals(0.0f, distance, "Inital distance travelled should be 0");

    }

    @Test
    void getBatteryLevel() {
        initInterpreter();
        Interpreter interpreter = new Interpreter(this.heap, this.statements);

        @SuppressWarnings("unchecked")
        HashMap<String, Object> vars = (HashMap<String, Object>) heap.get(Memory.VARIABLES);
        float battery = (float) vars.get("battery level");

        assertEquals(100.0f, battery, "Initial battery level should be 100");
    }

    @Test
    void visitProgram() {
        initInterpreter();
        Interpreter interpreter = new Interpreter(this.heap, this.statements);

        // Implement the test, read a file and parse it, then ensure you have the first execution, and that the number
        // of exeuctions is correct (in the program.aero file there are 9 executions)
        // DET ER IKKE 9 EXECUTIONS WDYM?!??!?
        try {
            // leser innholdet i programmet
            String path = "src/test/resources/program.aero";
            String content = new String(Files.readAllBytes(Paths.get(path)));

            // parser programmer
            AeroScriptLexer lexer = new AeroScriptLexer(CharStreams.fromString(content));
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            AeroScriptParser parser = new AeroScriptParser(tokens);
            AeroScriptParser.ProgramContext programContext = parser.program();

            // lar interpreter besøle programmet
            ArrayList<Execution> executions = interpreter.visitProgram(programContext);

            // sjekker at det er en start execution
            assertNotNull(interpreter.getStartExecution(), "Start execution should not be null");

            // sjekker at antall executions matcher hva som er i program.aero
            assertEquals(5, executions.size(), "Program should have 5 executions"); // DET ER IKKE 9 I PROGRAM.AERO

        } catch (Exception e) {
            fail("Failed to read or parse program.aero: " + e.getMessage());
        }
    }

    @Test
    void visitExpression() {
        initInterpreter();
        Interpreter interpreter = new Interpreter(this.heap, this.statements);

        assertEquals(5.0f, Float.parseFloat(interpreter.visitExpression(parseExpression("2 + 3")).evaluate().toString()));
        assertEquals(-1.0f, Float.parseFloat(interpreter.visitExpression(parseExpression("2 - 3")).evaluate().toString()));
        assertEquals(6.0f, Float.parseFloat(interpreter.visitExpression(parseExpression("2 * 3")).evaluate().toString()));
        assertEquals(-1, Float.parseFloat(interpreter.visitExpression(parseExpression("-- 1")).evaluate().toString()));
    }
}
