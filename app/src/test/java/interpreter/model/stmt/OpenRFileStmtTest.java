package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import interpreter.view.Examples;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class OpenRFileStmtTest
{
    private PrgState state;

    @TempDir
    private Path dir;
    private ValueExp file;

    @BeforeEach
    void setUp() throws Exception
    {
        this.state = PrgState.of(new NopStmt());

        Path f = this.dir.resolve("numbers.in");
        Files.writeString(f, "7\n");

        this.file = new ValueExp(new StringValue(f.toString()));

        new VarDeclStmt("a", new IntType()).execute(this.state);
    }

    @Test
    void expNotStringThrows()
    {
        var ex = assertThrows(StatementException.class, () -> new OpenRFileStmt(new ValueExp(new IntValue(1))).execute(this.state));
        assertEquals("openRFile: 1 is not a string", ex.getMessage());
    }

    @Test
    void fileAlreadyOpenThrows() throws MyException
    {
        new OpenRFileStmt(this.file).execute(this.state);
        var ex = assertThrows(StatementException.class, () -> new OpenRFileStmt(this.file).execute(this.state));
        assertEquals("openRFile: " + this.file + " is already open", ex.getMessage());
    }

    @Test
    void cannotOpenThrows()
    {
        var ex = assertThrows(StatementException.class, () -> new OpenRFileStmt(new ValueExp(new StringValue("ok"))).execute(this.state));
        assertEquals("openRFile: cannot open ok: ok (No such file or directory)", ex.getMessage());
    }

    @Test
    void addFileToFileTable() throws MyException
    {
        var res = new OpenRFileStmt(this.file).execute(this.state);

        assertEquals(Optional.empty(), res);
        assertTrue(this.state.getFileTable().isDefined(new StringValue(this.file.toString())));
    }

    @Test
    void typecheckThrows() throws MyException
    {
        var ex = assertThrows(TypeCheckException.class, () -> new OpenRFileStmt(new ValueExp(new IntValue(1))).typecheck(new MyDictionary<>()));
        assertEquals("openRFile: the expression 1 is not of type string", ex.getMessage());
    }

    @Test
    void typecheckCorrect() throws MyException
    {
        IDictionary<String, IType> dict = new MyDictionary<>();
        assertEquals(dict.toMap(), new OpenRFileStmt(new ValueExp(new StringValue("a"))).typecheck(dict.copy()).toMap());
    }

    @Test
    void toStringCorrect()
    {
        assertEquals("openRFile(alo.txt)", new OpenRFileStmt(new ValueExp(new StringValue("alo.txt"))).toString());
    }
}
