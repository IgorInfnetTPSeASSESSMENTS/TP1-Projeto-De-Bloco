package command;

import application.*;
import application.DeletePetCommandHandler;
import cli.ConsoleIO;
import exception.DuplicateEntityException;
import exception.EntityNotFoundException;
import fakes.FakeConsoleIO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShelterPetCommandsTest {

    @Test
    void updateShelterCommandShouldPrintSuccess() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1"); // id
        io.addInput("Abrigo Novo");
        io.addInput("31999999999");
        io.addInput("a@b.com");

        UpdateShelterCommandHandler handler = new UpdateShelterCommandHandler(null) {
            @Override
            public domain.Shelter execute(Long id, String name, String phoneNumber, String email) {
                assertEquals(1L, id);
                assertEquals("Abrigo Novo", name);
                return new domain.Shelter(1L, "Abrigo Novo", new domain.PhoneNumber("31999999999"), new domain.Email("a@b.com"));
            }
        };

        new UpdateShelterCommand(io, handler).execute();

        assertTrue(io.outputs().contains("Abrigo atualizado com sucesso!"));
    }

    @Test
    void updateShelterCommandShouldHandleDomainErrors() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");
        io.addInput("A1");
        io.addInput("31999999999");
        io.addInput("a@b.com");

        UpdateShelterCommandHandler handler = new UpdateShelterCommandHandler(null) {
            @Override
            public domain.Shelter execute(Long id, String name, String phoneNumber, String email) {
                throw new DuplicateEntityException("Já existe um abrigo com esse nome.");
            }
        };

        new UpdateShelterCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Erro: Já existe um abrigo com esse nome.")));
    }

    @Test
    void deleteShelterCommandShouldPrintSuccess() {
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
    void deleteShelterCommandShouldHandleNotFound() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1");

        DeleteShelterCommandHandler handler = new DeleteShelterCommandHandler(null) {
            @Override
            public void execute(Long id) {
                throw new EntityNotFoundException("Abrigo não encontrado (id=1).");
            }
        };

        new DeleteShelterCommand(io, handler).execute();

        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Erro: Abrigo não encontrado")));
    }

    @Test
    void registerPetCommandShouldPrintSuccess() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("1"); // shelter
        io.addInput("GATO");
        io.addInput("Mimi");
        io.addInput("SRD");
        io.addInput("2");
        io.addInput("Branco");
        io.addInput("3.2");

        RegisterPetCommandHandler handler = new RegisterPetCommandHandler(null) {
            @Override
            public domain.Pet execute(String shelterIdOrName, String type, String name, String breed, int age, String color, double weight) {
                assertEquals("1", shelterIdOrName);
                return new domain.Pet(
                        10L,
                        domain.PetType.GATO,
                        new domain.PetName("Mimi"),
                        "SRD",
                        new domain.AgeYears(2),
                        "Branco",
                        new domain.WeightKg(3.2)
                );
            }
        };

        new RegisterPetCommand(io, handler).execute();
        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Pet cadastrado com sucesso! Id: 10")));
    }

    @Test
    void deletePetCommandShouldHandleNotFound() {
        FakeConsoleIO io = new FakeConsoleIO();
        io.addInput("99");

        DeletePetCommandHandler handler = new DeletePetCommandHandler(null) {
            @Override
            public void execute(Long petId) {
                throw new EntityNotFoundException("Pet não encontrado (id=99).");
            }
        };

        new DeletePetCommand(io, handler).execute();
        assertTrue(io.outputs().stream().anyMatch(s -> s.contains("Erro: Pet não encontrado")));
    }
}