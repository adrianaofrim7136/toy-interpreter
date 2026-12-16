package interpreter;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TypeCheckerTest {
    private static IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    @Test
    void assignmentOfTheWrongTypeIsRejected() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()), new AssignStmt("v", new ValueExp(new BoolValue(true))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void aVariableDeclaredInABranchIsUnknownAfterTheIf() {
        IStmt program = new CompStmt(new VarDeclStmt("c", new BoolType()),
                new CompStmt(new IfStmt(new VarExp("c"), new VarDeclStmt("x", new IntType()),
                        new VarDeclStmt("x", new IntType())), new PrintStmt(new VarExp("x"))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void anErrorInABranchThatIsNeverExecutedIsFound() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new IfStmt(new RelationalExp(RelOp.LT, new VarExp("v"), new ValueExp(new IntValue(1))),
                        new PrintStmt(new VarExp("v")), new PrintStmt(new ArithExp(ArithOp.ADD,
                        new ValueExp(new BoolValue(true)), new ValueExp(new IntValue(1))))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void allExamplesAreWellTyped() throws MyException {
        for (IStmt p : List.of(Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4, Examples.EX5,
                Examples.EX6, Examples.EX7, Examples.EX8, Examples.EX9, Examples.EX10, Examples.EX11))
            p.typecheck(emptyEnv());
    }

    @Test
    void illTypedExamplesAreRejected() {
        assertThrows(TypeCheckException.class, () -> Examples.BAD1.typecheck(emptyEnv()));
        assertThrows(TypeCheckException.class, () -> Examples.BAD2.typecheck(emptyEnv()));
    }

    @Test
    void declaringTwiceIsRejected() {
        IStmt p = new CompStmt(new VarDeclStmt("v", new IntType()), new VarDeclStmt("v", new IntType()));
        assertThrows(TypeCheckException.class, () -> p.typecheck(emptyEnv()));
    }

    @Test
    void declarationAddsTheVariable() throws MyException {
        var env = new VarDeclStmt("v", new IntType()).typecheck(emptyEnv());
        assertEquals(new IntType(), env.lookup("v"));
    }

    @Test
    void whileCondition_mustBeBoolean() {
        IStmt p = new CompStmt(new VarDeclStmt("v", new IntType()),
                new WhileStmt(new VarExp("v"), new PrintStmt(new VarExp("v"))));
        assertThrows(TypeCheckException.class, () -> p.typecheck(emptyEnv()));
    }

    @Test
    void variableDeclaredInForkIsUnknownAfterIt() {
        IStmt p = new CompStmt(new ForkStmt(new VarDeclStmt("w", new IntType())),
                new PrintStmt(new VarExp("w")));
        assertThrows(TypeCheckException.class, () -> p.typecheck(emptyEnv()));
    }

    @Test
    void variableDeclaredInWhileBodyIsUnknownAfterIt() {
        IStmt p = new CompStmt(new VarDeclStmt("c", new BoolType()),
                new CompStmt(new WhileStmt(new VarExp("c"), new VarDeclStmt("x", new IntType())),
                        new PrintStmt(new VarExp("x"))));
        assertThrows(TypeCheckException.class, () -> p.typecheck(emptyEnv()));
    }

    @Test
    void rHOfANonReferenceIsRejected() {
        var e = new ReadHeapExp(new ValueExp(new IntValue(1)));
        assertThrows(TypeCheckException.class, () -> e.typecheck(emptyEnv()));
    }

    @Test
    void newWithTheWrongTypeIsRejected() {
        IStmt p = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                new NewStmt("a", new ValueExp(new BoolValue(true))));
        assertThrows(TypeCheckException.class, () -> p.typecheck(emptyEnv()));
    }

    @Test
    void openRFileOfANonStringIsRejected() {
        var s = new OpenRFileStmt(new ValueExp(new IntValue(1)));
        assertThrows(TypeCheckException.class, () -> s.typecheck(emptyEnv()));
    }

    @Test
    void readFileIntoANonIntVariableIsRejected() {
        IStmt p = new CompStmt(new VarDeclStmt("b", new BoolType()),
                new ReadFileStmt(new ValueExp(new StringValue("f")), "b"));
        assertThrows(TypeCheckException.class, () -> p.typecheck(emptyEnv()));
    }
}
