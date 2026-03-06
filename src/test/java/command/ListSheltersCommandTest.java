package command;

import application.ListSheltersQuery;
import domain.Email;
import domain.PhoneNumber;
import domain.Shelter;
import exception.RemoteServiceException;
import fakes.FakeConsoleIO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListSheltersCommandTest {

    @Test
    void shouldPrintNoSheltersWhenEmpty() {
        FakeConsoleIO io = new FakeConsoleIO();

        Command cmd = new ListSheltersCommand(io, new ListSheltersQueryStub(List.of()));
        cmd.execute();

        assertTrue(io.outputs().contains("Não há abrigos cadastrados"));
    }

    @Test
    void shouldPrintSheltersWhenPresent() {
        FakeConsoleIO io = new FakeConsoleIO();

        Shelter s1 = new Shelter(1L, "A1", new PhoneNumber("31999999999"), new Email("a@b.com"));
        Command cmd = new ListSheltersCommand(io, new ListSheltersQueryStub(List.of(s1)));
        cmd.execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Abrigos cadastrados:")));
        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("1 - A1")));
    }

    @Test
    void shouldHandleNullIdBranch() {
        FakeConsoleIO io = new FakeConsoleIO();

        Shelter s1 = new Shelter(null, "A1", new PhoneNumber("31999999999"), new Email("a@b.com"));
        Command cmd = new ListSheltersCommand(io, new ListSheltersQueryStub(List.of(s1)));
        cmd.execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("(sem id) - A1")));
    }

    @Test
    void shouldCatchRemoteServiceException() {
        FakeConsoleIO io = new FakeConsoleIO();

        Command cmd = new ListSheltersCommand(io, new ListSheltersQueryStub(new RemoteServiceException("x", 500, "err")));
        cmd.execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Erro ao listar abrigos. Status: 500")));
        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("err")));
    }

    @Test
    void shouldCatchGenericException() {
        FakeConsoleIO io = new FakeConsoleIO();

        Command cmd = new ListSheltersCommand(io, new ListSheltersQueryStub(new RuntimeException("boom")));
        cmd.execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Erro inesperado: boom")));
    }

    // --- Stub ---
    private static class ListSheltersQueryStub extends ListSheltersQuery {
        private final List<Shelter> result;
        private final RuntimeException toThrow;

        ListSheltersQueryStub(List<Shelter> result) {
            super(null);
            this.result = result;
            this.toThrow = null;
        }

        ListSheltersQueryStub(RuntimeException ex) {
            super(null);
            this.result = null;
            this.toThrow = ex;
        }

        @Override
        public List<Shelter> execute() {
            if (toThrow != null) throw toThrow;
            return result;
        }
    }
}