package command;

import application.UpdatePetCommandHandler;
import domain.*;
import exception.EntityNotFoundException;
import fakes.FakeConsoleIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UpdatePetCommandTest {

    @Test
    void shouldPrintSuccessFlow() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("10");
        io.addInput("GATO");
        io.addInput("Mimi");
        io.addInput("SRD");
        io.addInput("2");
        io.addInput("Branco");
        io.addInput("3.2");

        UpdatePetCommandHandler handler = new UpdatePetCommandHandler(null) {
            @Override
            public Pet execute(Long petId, String type, String name, String breed, int age, String color, double weight) {
                assertEquals(10L, petId);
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

        new UpdatePetCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Pet atualizado com sucesso!"));
    }

    @Test
    void shouldCatchDomainExceptionWithErroPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("10");
        io.addInput("GATO");
        io.addInput("Mimi");
        io.addInput("SRD");
        io.addInput("2");
        io.addInput("Branco");
        io.addInput("3.2");

        UpdatePetCommandHandler handler = new UpdatePetCommandHandler(null) {
            @Override
            public Pet execute(Long petId, String type, String name, String breed, int age, String color, double weight) {
                throw new EntityNotFoundException("Pet não encontrado.");
            }
        };

        new UpdatePetCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro: Pet não encontrado."));
    }

    @Test
    void shouldCatchGenericExceptionWithErroInesperadoPrefix() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("10");
        io.addInput("GATO");
        io.addInput("Mimi");
        io.addInput("SRD");
        io.addInput("2");
        io.addInput("Branco");
        io.addInput("3.2");

        UpdatePetCommandHandler handler = new UpdatePetCommandHandler(null) {
            @Override
            public Pet execute(Long petId, String type, String name, String breed, int age, String color, double weight) {
                throw new RuntimeException("boom");
            }
        };

        new UpdatePetCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Erro inesperado: boom"));
    }

    @Test
    void shouldTreatParseErrorsAsErroInesperado() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("pet_invalido"); // parse Long
        io.addInput("GATO");
        io.addInput("Mimi");
        io.addInput("SRD");
        io.addInput("2");
        io.addInput("Branco");
        io.addInput("3.2");

        UpdatePetCommandHandler handler = new UpdatePetCommandHandler(null) {
            @Override
            public Pet execute(Long petId, String type, String name, String breed, int age, String color, double weight) {
                fail("handler não deveria ser chamado quando parse falha");
                return null;
            }
        };

        new UpdatePetCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.startsWith("Erro inesperado:")));
    }
}