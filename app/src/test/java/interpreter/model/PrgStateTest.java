package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {
    @Test
    void idsAreDistinct() {
        assertNotEquals(PrgState.of(new NopStmt()).getId(), PrgState.of(new NopStmt()).getId());
    }

    @Test
    void isNotCompletedUntilTheStackIsEmpty() throws MyException {
        var s = PrgState.of(new NopStmt());
        assertTrue(s.isNotCompleted());
        s.oneStep();
        assertFalse(s.isNotCompleted());
    }

    @Test
    void oneStepOnAnEmptyStackThrows() throws MyException {
        var s = PrgState.of(new NopStmt());
        s.getExeStack().pop();
        assertThrows(StatementException.class, () -> s.oneStep());
    }

    @Test
    void statementsOfEarlierAssignmentsCreateNoThread() throws MyException {
        var s = PrgState.of(new NopStmt());
        assertTrue(new NopStmt().execute(s).isEmpty());
        assertTrue(new VarDeclStmt("v", new IntType()).execute(s).isEmpty());
    }
}
