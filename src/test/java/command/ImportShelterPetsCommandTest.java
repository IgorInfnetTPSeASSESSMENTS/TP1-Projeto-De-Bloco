package command;

import application.ImportShelterPetsCommandHandler;
import exception.RemoteServiceException;
import fakes.FakeConsoleIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ImportShelterPetsCommandTest {

    @Test
    void shouldPrintSuccessFlow() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("pets.csv");

        ImportShelterPetsCommandHandler handler = new ImportShelterPetsCommandHandler(null) {
            @Override
            public int execute(String shelterIdOrName, String csvFileName) {
                assertEquals("1", shelterIdOrName);
                assertEquals("pets.csv", csvFileName);
                return 3;
            }
        };

        new ImportShelterPetsCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Importação concluída. Pets cadastrados: 3")));
    }

    @Test
    void shouldCatchRemoteServiceException() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("pets.csv");

        ImportShelterPetsCommandHandler handler = new ImportShelterPetsCommandHandler(null) {
            @Override
            public int execute(String shelterIdOrName, String csvFileName) {
                throw new RemoteServiceException("fail", 400, "bad request");
            }
        };

        new ImportShelterPetsCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Erro na importação. Status: 400")));
        assertTrue(io.outputs().contains("bad request"));
    }

    @Test
    void shouldCatchGenericException() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("pets.csv");

        ImportShelterPetsCommandHandler handler = new ImportShelterPetsCommandHandler(null) {
            @Override
            public int execute(String shelterIdOrName, String csvFileName) {
                throw new RuntimeException("boom");
            }
        };

        new ImportShelterPetsCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Erro: boom")));
    }
}