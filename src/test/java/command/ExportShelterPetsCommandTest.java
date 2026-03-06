package command;

import application.ExportShelterPetsCommandHandler;
import exception.InvalidUserInputException;
import fakes.FakeConsoleIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExportShelterPetsCommandTest {

    @Test
    void shouldPrintSuccessFlow() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("/tmp/pets_export.csv");

        ExportShelterPetsCommandHandler handler = new ExportShelterPetsCommandHandler(null) {
            @Override
            public int execute(String shelterIdOrName, String csvFileName) {
                assertEquals("1", shelterIdOrName);
                assertEquals("/tmp/pets_export.csv", csvFileName);
                return 3;
            }
        };

        new ExportShelterPetsCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Exportação concluída. Pets exportados: 3")));
    }

    @Test
    void shouldCatchExceptionAndPrintErroPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("/tmp/pets_export.csv");

        ExportShelterPetsCommandHandler handler = new ExportShelterPetsCommandHandler(null) {
            @Override
            public int execute(String shelterIdOrName, String csvFileName) {
                throw new InvalidUserInputException("x");
            }
        };

        new ExportShelterPetsCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro: x"));
    }
}