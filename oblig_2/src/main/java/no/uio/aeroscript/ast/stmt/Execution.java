package no.uio.aeroscript.ast.stmt;
import java.util.List;


import java.util.List;

public class Execution {
  private final String name;
  private final boolean isStart;
  private final String nextExecution;
  private final List<Statement> statements;

  public Execution(String name, boolean isStart, String nextExecution, List<Statement> statements) {
      this.name = name;
      this.isStart = isStart;
      this.nextExecution = nextExecution;
      this.statements = statements;
  }

  public String getName() { return name; }
  public boolean isStart() { return isStart; }
  public String getNextExecution() { return nextExecution; }
  public List<Statement> getStatements() { return statements; }


  public String execute() {
    for(int i = 0; i < statements.size(); i++) {
        statements.get(i).execute();
    }
    
    return nextExecution;
  }

}
