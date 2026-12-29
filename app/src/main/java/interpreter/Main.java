package interpreter;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;
import interpreter.view.*;

import java.util.List;

public class Main
{
    public static void main(String[] args)
    {
        List<IStmt> programs = Examples.programs;
        programs.add(Examples.ex12());
        programs.add(Examples.ex13());

        TextMenu menu = new TextMenu();
        menu.addCommand(new ExitCommand("0", "Exit"));

        for(int i = 0; i < programs.size(); i++)
        {
            IStmt program = programs.get(i);
            try
            {
                program.typecheck(new MyDictionary<>());
            }
            catch (MyException e)
            {
                System.out.println("Example " + (i + 1) + " rejected by the type checker: " + e.getMessage());
                continue;
            }
            var repo = new Repository(PrgState.of(program), "log" + (i + 1) + ".txt");
            var controller = new Controller(repo, true);
            menu.addCommand(new RunExampleCommand(String.valueOf(i + 1), program.toString(), controller));
        }
        menu.show();
    }
}
