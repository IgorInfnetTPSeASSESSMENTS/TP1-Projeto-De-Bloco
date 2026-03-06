package application;

import domain.*;
import exception.InvalidUserInputException;
import gateway.PetGateway;

/*
 * Command handler responsável por validar a entrada do usuário e criar um Pet.
 * O handler realiza validações simples, faz trim dos valores, cria os value objects
 * do domínio e delega a persistência para o PetGateway configurado.
 */
public class RegisterPetCommandHandler {

    private final PetGateway petGateway;

    public RegisterPetCommandHandler(PetGateway petGateway) {
        this.petGateway = petGateway;
    }

    public Pet execute(String shelterIdOrName, String type, String name, String breed, int age, String color, double weight) {
        if (shelterIdOrName == null || shelterIdOrName.isBlank()) throw new InvalidUserInputException("Id ou nome do abrigo não pode ser vazio.");
        if (type == null || type.isBlank()) throw new InvalidUserInputException("Tipo não pode ser vazio.");
        if (name == null || name.isBlank()) throw new InvalidUserInputException("Nome do pet não pode ser vazio.");
        if (breed == null || breed.isBlank()) throw new InvalidUserInputException("Raça não pode ser vazia.");
        if (color == null || color.isBlank()) throw new InvalidUserInputException("Cor não pode ser vazia.");

        Pet pet = new Pet(
                null,
                PetType.from(type.trim()),
                new PetName(name.trim()),
                breed.trim(),
                new AgeYears(age),
                color.trim(),
                new WeightKg(weight)
        );

        return petGateway.registerPet(shelterIdOrName.trim(), pet);
    }
}