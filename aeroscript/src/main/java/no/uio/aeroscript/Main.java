package no.uio.aeroscript;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import no.uio.aeroscript.ast.expr.Node;
import no.uio.aeroscript.runtime.Interpreter;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.misc.ParseCancellationException;

import no.uio.aeroscript.antlr.AeroScriptLexer;
import no.uio.aeroscript.antlr.AeroScriptParser;

public class Main {
    public static void main(String[] args) {
        // Read the file, for each line parse the expressions
        if (args.length != 1) {
            System.out.println("Give just one filename.");
        }
        else {
            String path = args[0];

            try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    AeroScriptLexer lexer = new AeroScriptLexer(CharStreams.fromString(line));
                    CommonTokenStream tokens = new CommonTokenStream(lexer);
                    AeroScriptParser parser = new AeroScriptParser(tokens);
                    parser.removeErrorListeners();
                    //parser.addErrorListener(ThrowingErrorListener.INSTANCE);
                    AeroScriptParser.ProgramContext programContext = parser.program();
                    Interpreter interpreter = new Interpreter();

                    for (AeroScriptParser.ExpressionContext exprCtx : programContext.expression()) {
                        Node node = interpreter.visitExpression(exprCtx);
                        String result = node.evaluate().toString();
                        System.out.println(result);
                    }
                    // Node node = (Node) interpreter.visit(programContext);
                    // String result = node.evaluate().toString();
                    // System.out.println(result);
                }
            } catch (IOException e) {
                e.printStackTrace();
            } catch (ParseCancellationException e) {
                System.err.println("Parser error: " + e.getMessage());
            }
        }
    }
}