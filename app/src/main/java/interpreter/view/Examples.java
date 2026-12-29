package interpreter.view;

import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.type.StringType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.util.List;

public class Examples
{
    public static List<IStmt> programs = List.of(ex1(), ex2(), ex3(), ex4("test.in"), ex5(), ex6(), ex7(), ex8(),
            ex9(), ex10(), ex11(), ex12(), ex13());

    // Ex1: int v; v = 2; print(v)
    public static IStmt ex1()
    {
        return new CompStmt(new VarDeclStmt("v", new IntType()),
                            new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(2))),
                                         new PrintStmt(new VarExp("v"))));
    }

    // Ex2: int a; int b; a = 2 + 3 * 5; b = a + 1; print(b)
    public static IStmt ex2()
    {
        return new CompStmt(new VarDeclStmt("a", new IntType()),
                            new CompStmt(new VarDeclStmt("b", new IntType()),
                                         new CompStmt(new AssignStmt("a", new ArithExp(ArithOp.ADD,
                                                                                          new ValueExp(new IntValue(2)),
                                                                                          new ArithExp(ArithOp.MUL,
                                                                                                       new ValueExp(new IntValue(3)),
                                                                                                       new ValueExp(new IntValue(5))))),
                                                      new CompStmt(new AssignStmt("b", new ArithExp(ArithOp.ADD,
                                                                                                       new VarExp("a"),
                                                                                                       new ValueExp(new IntValue(1)))),
                                                                   new PrintStmt(new VarExp("b"))))));
    }

    // Ex3: bool a; int v; a = true; (if a then v = 2 else v = 3); print(v)
    public static IStmt ex3()
    {
        return new CompStmt(new VarDeclStmt("a", new BoolType()),
                            new CompStmt(new VarDeclStmt("v", new IntType()),
                                         new CompStmt(new AssignStmt("a", new ValueExp(new BoolValue(true))),
                                                      new CompStmt(new IfStmt(new VarExp("a"),
                                                                              new AssignStmt("v", new ValueExp(new IntValue(2))),
                                                                              new AssignStmt("v", new ValueExp(new IntValue(3)))),
                                                                   new PrintStmt(new VarExp("v"))))));
    }

    // Ex4: string varf; varf = "test.in"; openRFile(varf); int varc; readFile(varf, varc); print(varc); readFile(varf, varc); print(varc); closeRFile(varf)
    public static IStmt ex4(String fileName)
    {
        return new CompStmt(new VarDeclStmt("varf", new StringType()),
                            new CompStmt(new AssignStmt("varf", new ValueExp(new StringValue(fileName))),
                                         new CompStmt(new OpenRFileStmt(new VarExp("varf")),
                                                      new CompStmt(new VarDeclStmt("varc", new IntType()),
                                                                   new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                                                                                new CompStmt(new PrintStmt(new VarExp("varc")),
                                                                                             new CompStmt(new ReadFileStmt(new VarExp("varf"), "varc"),
                                                                                                          new CompStmt(new PrintStmt(new VarExp("varc")),
                                                                                                                       new CloseRFileStmt(new VarExp("varf"))))))))));
    }

    // Ex5: int a; int b; a = 5; b = 7; (if a < b then print(a) else print(b))
    public static IStmt ex5()
    {
        return new CompStmt(new VarDeclStmt("a", new IntType()),
                            new CompStmt(new VarDeclStmt("b", new IntType()),
                                         new CompStmt(new AssignStmt("a", new ValueExp(new IntValue(5))),
                                                      new CompStmt(new AssignStmt("b", new ValueExp(new IntValue(7))),
                                                                   new IfStmt(new RelationalExp(RelOp.LT,
                                                                                                new VarExp("a"),
                                                                                                new VarExp("b")),
                                                                              new PrintStmt(new VarExp("a")),
                                                                              new PrintStmt(new VarExp("b")))))));
    }

    // Ex6: Ref int v; new(v, 20); Ref Ref int a; new(a, v); print(v); print(a)
    public static IStmt ex6()
    {
        return new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                            new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                                         new CompStmt(new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                                                      new CompStmt(new NewStmt("a", new VarExp("v")),
                                                                   new CompStmt(new PrintStmt(new VarExp("v")),
                                                                                new PrintStmt(new VarExp("a")))))));
    }

    // Ex7: Ref int v; new(v, 20); Ref Ref int a; new(a, v); print(rH(v)); print(rH(rH(a)) + 5)
    public static IStmt ex7()
    {
        return new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                            new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                                         new CompStmt(new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                                                      new CompStmt(new NewStmt("a", new VarExp("v")),
                                                                   new CompStmt(new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                                                                                new PrintStmt(new ArithExp(ArithOp.ADD,
                                                                                                           new ReadHeapExp(new ReadHeapExp(new VarExp("a"))),
                                                                                                           new ValueExp(new IntValue(5)))))))));
    }

    // Ex8: Ref int v; new(v, 20); print(rH(v)); wH(v, 30); print(rH(v) + 5)
    public static IStmt ex8()
    {
        return new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                            new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                                         new CompStmt(new PrintStmt(new ReadHeapExp(new VarExp("v"))),
                                                      new CompStmt(new WriteHeapStmt("v", new ValueExp(new IntValue(30))),
                                                                   new PrintStmt(new ArithExp(ArithOp.ADD,
                                                                                              new ReadHeapExp(new VarExp("v")),
                                                                                              new ValueExp(new IntValue(5))))))));
    }

    // Ex9: Ref int v; new(v, 20); Ref Ref int a; new(a, v); new(v, 30); print(rH(rH(a)))
    public static IStmt ex9()
    {
        return new CompStmt(new VarDeclStmt("v", new RefType(new IntType())),
                            new CompStmt(new NewStmt("v", new ValueExp(new IntValue(20))),
                                         new CompStmt(new VarDeclStmt("a", new RefType(new RefType(new IntType()))),
                                                      new CompStmt(new NewStmt("a", new VarExp("v")),
                                                                   new CompStmt(new NewStmt("v", new ValueExp(new IntValue(30))),
                                                                                new PrintStmt(new ReadHeapExp(new ReadHeapExp(new VarExp("a")))))))));
    }

    // Ex10: int v; v = 4; (while (v > 0) (print(v); v = v - 1)); print(v)
    public static IStmt ex10()
    {
        return new CompStmt(new VarDeclStmt("v", new IntType()),
                            new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(4))),
                                         new CompStmt(new WhileStmt(new RelationalExp(RelOp.GT,
                                                                                      new VarExp("v"),
                                                                                      new ValueExp(new IntValue(0))),
                                                                    new CompStmt(new PrintStmt(new VarExp("v")),
                                                                                 new AssignStmt("v", new ArithExp(ArithOp.SUB,
                                                                                                                     new VarExp("v"),
                                                                                                                     new ValueExp(new IntValue(1)))))),
                                                      new PrintStmt(new VarExp("v")))));
    }

    // Ex11: int v; Ref int a; v = 10; new(a, 22); fork(wH(a, 30); v = 32; print(v); print(rH(a))); print(v); print(rH(a))
    public static IStmt ex11()
    {
        return new CompStmt(new VarDeclStmt("v", new IntType()),
                            new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                                         new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(10))),
                                                      new CompStmt(new NewStmt("a", new ValueExp(new IntValue(22))),
                                                                   new CompStmt(new ForkStmt(new WriteHeapStmt("a", new ValueExp(new IntValue(30)))),
                                                                                new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(32))),
                                                                                             new CompStmt(new PrintStmt(new VarExp("v")),
                                                                                                          new CompStmt(new PrintStmt(new ReadHeapExp(new VarExp("a"))),
                                                                                                                       new CompStmt(new PrintStmt(new VarExp("v")),
                                                                                                                                    new PrintStmt(new ReadHeapExp(new VarExp("a"))))))))))));
    }

    // Ex12: int v; (if (v < 1) then print(v) else print(true + 1))
    public static IStmt ex12()
    {
        return new CompStmt(new VarDeclStmt("v", new IntType()),
                            new IfStmt(new RelationalExp(RelOp.LT,
                                                         new VarExp("v"),
                                                         new ValueExp(new IntValue(1))),
                                       new PrintStmt(new VarExp("v")),
                                       new PrintStmt(new ArithExp(ArithOp.ADD,
                                                                  new ValueExp(new BoolValue(true)),
                                                                  new ValueExp(new IntValue(1))))));
    }

    // Ex13: bool c; c = true; (if c then int x else int x); print(x)
    public static IStmt ex13()
    {
        return new CompStmt(new VarDeclStmt("c", new BoolType()),
                            new CompStmt(new AssignStmt("c", new ValueExp(new BoolValue(true))),
                                         new CompStmt(new IfStmt(new VarExp("c"),
                                                                 new VarDeclStmt("x", new IntType()),
                                                                 new VarDeclStmt("x", new IntType())),
                                                      new PrintStmt(new VarExp("x")))));
    }
}






















