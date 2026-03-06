package command;

import application.UpdateShelterCommandHandler;
import domain.Email;
import domain.PhoneNumber;
import domain.Shelter;
import exception.DuplicateEntityException;
import exception.EntityNotFoundException;
import fakes.FakeConsoleIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UpdateShelterCommandTest {

    @Test
    void shouldPrintSuccessFlow() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("Abrigo Novo");
        io.addInput("31999999999");
        io.addInput("a@b.com");

        UpdateShelterCommandHandler handler = new UpdateShelterCommandHandler(null) {
            @Override
            public Shelter execute(Long id, String name, String phone, String email) {
                assertEquals(1L, id);
                assertEquals("Abrigo Novo", name);
                assertEquals("31999999999", phone);
                assertEquals("a@b.com", email);

                return new Shelter(
                        1L,
                        "Abrigo Novo",
                        new PhoneNumber("31999999999"),
                        new Email("a@b.com")
                );
            }
        };

        new UpdateShelterCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Abrigo atualizado com sucesso!"));
    }

    @Test
    void shouldCatchDomainExceptionWithErroPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("Abrigo Novo");
        io.addInput("31999999999");
        io.addInput("a@b.com");

        UpdateShelterCommandHandler handler = new UpdateShelterCommandHandler(null) {
            @Override
            public Shelter execute(Long id, String name, String phone, String email) {
                throw new DuplicateEntityException("Nome já existe.");
            }
        };

        new UpdateShelterCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro: Nome já existe."));
    }

    @Test
    void shouldCatchNotFoundWithErroPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("Abrigo Novo");
        io.addInput("31999999999");
        io.addInput("a@b.com");

        UpdateShelterCommandHandler handler = new UpdateShelterCommandHandler(null) {
            @Override
            public Shelter execute(Long id, String name, String phone, String email) {
                throw new EntityNotFoundException("Abrigo não encontrado.");
            }
        };

        new UpdateShelterCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro: Abrigo não encontrado."));
    }

    @Test
    void shouldCatchGenericExceptionWithErroInesperadoPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("Abrigo Novo");
        io.addInput("31999999999");
        io.addInput("a@b.com");

        UpdateShelterCommandHandler handler = new UpdateShelterCommandHandler(null) {
            @Override
            public Shelter execute(Long id, String name, String phone, String email) {
                throw new RuntimeException("boom");
            }
        };

        new UpdateShelterCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro inesperado: boom"));
    }

    @Test
    void shouldTreatParseErrorAsErroInesperado() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("id_invalido"); // parse Long
        io.addInput("Abrigo Novo");
        io.addInput("31999999999");
        io.addInput("a@b.com");

        UpdateShelterCommandHandler handler = new UpdateShelterCommandHandler(null) {
            @Override
            public Shelter execute(Long id, String name, String phone, String email) {
                fail("handler não deveria ser chamado quando parse falha");
                return null;
            }
        };

        new UpdateShelterCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.startsWith("Erro inesperado:")));
    }
}