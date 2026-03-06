package command;

import application.RegisterPetCommandHandler;
import domain.*;
import exception.EntityNotFoundException;
import fakes.FakeConsoleIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegisterPetCommandTest {

    @Test
    void shouldPrintSuccessFlow() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("GATO");
        io.addInput("Mimi");
        io.addInput("SRD");
        io.addInput("2");
        io.addInput("Branco");
        io.addInput("3.2");

        RegisterPetCommandHandler handler = new RegisterPetCommandHandler(null) {
            @Override
            public Pet execute(String shelter, String type, String name, String breed, int age, String color, double weight) {
                assertEquals("1", shelter);
                assertEquals("GATO", type);
                assertEquals("Mimi", name);
                assertEquals("SRD", breed);
                assertEquals(2, age);
                assertEquals("Branco", color);
                assertEquals(3.2, weight, 0.0001);

                return new Pet(
                        10L,
                        PetType.GATO,
                        new PetName("Mimi"),
                        "SRD",
                        new AgeYears(2),
                        "Branco",
                        new WeightKg(3.2)
                );
            }
        };

        new RegisterPetCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Pet cadastrado com sucesso! Id: 10"));
    }

    @Test
    void shouldCatchDomainExceptionWithErroPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("GATO");
        io.addInput("Mimi");
        io.addInput("SRD");
        io.addInput("2");
        io.addInput("Branco");
        io.addInput("3.2");

        RegisterPetCommandHandler handler = new RegisterPetCommandHandler(null) {
            @Override
            public Pet execute(String shelter, String type, String name, String breed, int age, String color, double weight) {
                throw new EntityNotFoundException("Abrigo não encontrado.");
            }
        };

        new RegisterPetCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro: Abrigo não encontrado."));
    }

    @Test
    void shouldCatchGenericExceptionWithErroInesperadoPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("GATO");
        io.addInput("Mimi");
        io.addInput("SRD");
        io.addInput("2");
        io.addInput("Branco");
        io.addInput("3.2");

        RegisterPetCommandHandler handler = new RegisterPetCommandHandler(null) {
            @Override
            public Pet execute(String shelter, String type, String name, String breed, int age, String color, double weight) {
                throw new RuntimeException("boom");
            }
        };

        new RegisterPetCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro inesperado: boom"));
    }

    @Test
    void shouldCatchNumberFormatExceptionAsErroInesperado() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("GATO");
        io.addInput("Mimi");
        io.addInput("SRD");
        io.addInput("idade_invalida"); // age
        io.addInput("Branco");
        io.addInput("3.2");

        RegisterPetCommandHandler handler = new RegisterPetCommandHandler(null) {
            @Override
            public Pet execute(String shelter, String type, String name, String breed, int age, String color, double weight) {
                fail("handler não deveria ser chamado quando parse do int falha");
                return null;
            }
        };

        new RegisterPetCommand(io, handler).execute();

        // JDK geralmente: For input string: "idade_invalida"
        assertTrue(io.outputs().stream().anyMatch(s -> s.startsWith("Erro inesperado:")));
    }
}