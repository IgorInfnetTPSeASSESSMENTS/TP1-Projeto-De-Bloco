package command;

import application.DeletePetCommandHandler;
import exception.EntityNotFoundException;
import fakes.FakeConsoleIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeletePetCommandTest {

    @Test
    void shouldPrintSuccessFlow() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("10");

        DeletePetCommandHandler handler = new DeletePetCommandHandler(null) {
            @Override
            public void execute(Long petId) {
                assertEquals(10L, petId);
            }
        };

        new DeletePetCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Pet removido com sucesso!"));
    }

    @Test
    void shouldCatchDomainExceptionWithErroPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("10");

        DeletePetCommandHandler handler = new DeletePetCommandHandler(null) {
            @Override
            public void execute(Long petId) {
                throw new EntityNotFoundException("Pet não encontrado.");
            }
        };

        new DeletePetCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro: Pet não encontrado."));
    }

    @Test
    void shouldCatchGenericExceptionWithErroInesperadoPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("10");

        DeletePetCommandHandler handler = new DeletePetCommandHandler(null) {
            @Override
            public void execute(Long petId) {
                throw new RuntimeException("boom");
            }
        };

        new DeletePetCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro inesperado: boom"));
    }

    @Test
    void shouldTreatParseErrorAsErroInesperado() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("pet_invalido");

        DeletePetCommandHandler handler = new DeletePetCommandHandler(null) {
            @Override
            public void execute(Long petId) {
                fail("handler não deveria ser chamado quando parse falha");
            }
        };

        new DeletePetCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.startsWith("Erro inesperado:")));
    }
}