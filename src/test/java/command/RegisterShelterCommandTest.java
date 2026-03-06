package command;

import application.RegisterShelterCommandHandler;
import exception.RemoteServiceException;
import fakes.FakeConsoleIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegisterShelterCommandTest {

    @Test
    void shouldPrintSuccessFlow() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("Abrigo X");
        io.addInput("31999999999");
        io.addInput("a@b.com");

        RegisterShelterCommandHandler handler = new RegisterShelterCommandHandler(null) {
            @Override
            public String execute(String name, String phoneNumber, String email) {
                assertEquals("Abrigo X", name);
                assertEquals("31999999999", phoneNumber);
                assertEquals("a@b.com", email);
                return "{\"id\":1}";
            }
        };

        new RegisterShelterCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Abrigo cadastrado com sucesso!"));
        assertTrue(io.outputs().contains("{\"id\":1}"));
    }

    @Test
    void shouldCatchRemoteServiceException() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("Abrigo X");
        io.addInput("31999999999");
        io.addInput("a@b.com");

        RegisterShelterCommandHandler handler = new RegisterShelterCommandHandler(null) {
            @Override
            public String execute(String name, String phoneNumber, String email) {
                throw new RemoteServiceException("fail", 500, "server error");
            }
        };

        new RegisterShelterCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Erro ao cadastrar abrigo. Status: 500")));
        assertTrue(io.outputs().contains("server error"));
    }

    @Test
    void shouldCatchGenericException() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("Abrigo X");
        io.addInput("31999999999");
        io.addInput("a@b.com");

        RegisterShelterCommandHandler handler = new RegisterShelterCommandHandler(null) {
            @Override
            public String execute(String name, String phoneNumber, String email) {
                throw new RuntimeException("boom");
            }
        };

        new RegisterShelterCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Erro: boom")));
    }
}