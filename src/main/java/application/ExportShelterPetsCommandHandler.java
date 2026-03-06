package application;

import exception.InvalidUserInputException;
import gateway.PetGateway;

public class ExportShelterPetsCommandHandler {

    private final PetGateway petGateway;

    public ExportShelterPetsCommandHandler(PetGateway petGateway) {
        this.petGateway = petGateway;
    }

    public int execute(String shelterIdOrName, String csvFileName) {
        if (shelterIdOrName == null || shelterIdOrName.isBlank()) {
            throw new InvalidUserInputException("Id ou nome do abrigo não pode ser vazio.");
        }
        if (csvFileName == null || csvFileName.isBlank()) {
            throw new InvalidUserInputException("Nome do arquivo CSV não pode ser vazio.");
        }

        return petGateway.exportPets(shelterIdOrName.trim(), csvFileName.trim());
    }
}