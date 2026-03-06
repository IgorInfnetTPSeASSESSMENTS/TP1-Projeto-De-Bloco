package command;

import application.ListShelterPetsQuery;
import domain.*;
import exception.RemoteServiceException;
import fakes.FakeConsoleIO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListShelterPetsCommandTest {

    @Test
    void shouldPrintNoPetsWhenEmpty() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");

        Command cmd = new ListShelterPetsCommand(io, new ListShelterPetsQueryStub(List.of()));
        cmd.execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Não há pets cadastrados para este abrigo.")));
    }

    @Test
    void shouldPrintPetsWhenPresent() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");

        Pet p = new Pet(1L, PetType.GATO, new PetName("Mimi"), "SRD", new AgeYears(2), "Branco", new WeightKg(3.2));
        Command cmd = new ListShelterPetsCommand(io, new ListShelterPetsQueryStub(List.of(p)));
        cmd.execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Pets cadastrados:")));
        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("1 - GATO - Mimi - SRD - 2 ano(s)")));
    }

    @Test
    void shouldHandleNullIdBranch() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");

        Pet p = new Pet(null, PetType.GATO, new PetName("Mimi"), "SRD", new AgeYears(2), "Branco", new WeightKg(3.2));
        Command cmd = new ListShelterPetsCommand(io, new ListShelterPetsQueryStub(List.of(p)));
        cmd.execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("(sem id) - GATO - Mimi")));
    }

    @Test
    void shouldCatchRemoteServiceException() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");

        Command cmd = new ListShelterPetsCommand(io, new ListShelterPetsQueryStub(new RemoteServiceException("x", 404, "notfound")));
        cmd.execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Erro ao listar pets. Status: 404")));
        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("notfound")));
    }

    @Test
    void shouldCatchGenericException() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");

        Command cmd = new ListShelterPetsCommand(io, new ListShelterPetsQueryStub(new RuntimeException("boom")));
        cmd.execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Erro: boom")));
    }

    // --- Stub ---
    private static class ListShelterPetsQueryStub extends ListShelterPetsQuery {
        private final List<Pet> result;
        private final RuntimeException toThrow;

        ListShelterPetsQueryStub(List<Pet> result) {
            super(null);
            this.result = result;
            this.toThrow = null;
        }

        ListShelterPetsQueryStub(RuntimeException ex) {
            super(null);
            this.result = null;
            this.toThrow = ex;
        }

        @Override
        public List<Pet> execute(String shelterIdOrName) {
            if (toThrow != null) throw toThrow;
            return result;
        }
    }
}