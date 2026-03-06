package command;

import application.DeleteShelterCommandHandler;
import exception.EntityNotFoundException;
import fakes.FakeConsoleIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeleteShelterCommandTest {

    @Test
    void shouldPrintSuccessFlow() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");

        DeleteShelterCommandHandler handler = new DeleteShelterCommandHandler(null) {
            @Override
            public void execute(Long id) {
                assertEquals(1L, id);
            }
        };

        new DeleteShelterCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Abrigo removido com sucesso!"));
    }

    @Test
    void shouldCatchDomainExceptionWithErroPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");

        DeleteShelterCommandHandler handler = new DeleteShelterCommandHandler(null) {
            @Override
            public void execute(Long id) {
                throw new EntityNotFoundException("Abrigo não encontrado.");
            }
        };

        new DeleteShelterCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro: Abrigo não encontrado."));
    }

    @Test
    void shouldCatchGenericExceptionWithErroInesperadoPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");

        DeleteShelterCommandHandler handler = new DeleteShelterCommandHandler(null) {
            @Override
            public void execute(Long id) {
                throw new RuntimeException("boom");
            }
        };

        new DeleteShelterCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro inesperado: boom"));
    }

    @Test
    void shouldTreatParseErrorAsErroInesperado() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("id_invalido");

        DeleteShelterCommandHandler handler = new DeleteShelterCommandHandler(null) {
            @Override
            public void execute(Long id) {
                fail("handler não deveria ser chamado quando parse falha");
            }
        };

        new DeleteShelterCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.startsWith("Erro inesperado:")));
    }
}