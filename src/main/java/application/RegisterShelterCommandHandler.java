package application;

import domain.Email;
import domain.PhoneNumber;
import domain.Shelter;
import exception.InvalidUserInputException;
import gateway.ShelterGateway;

/*
 * Command handler que valida a entrada bruta e delega a criação do abrigo ao ShelterGateway.
 * Mapeia strings brutas para value objects do domínio (PhoneNumber, Email) e retorna
 * uma mensagem amigável contendo o id do novo abrigo.
 */
public class RegisterShelterCommandHandler {

    private final ShelterGateway shelterGateway;

    public RegisterShelterCommandHandler(ShelterGateway shelterGateway) {
        this.shelterGateway = shelterGateway;
    }

    public String execute(String name, String phoneNumber, String email) {
        if (name == null || name.isBlank()) {
            throw new InvalidUserInputException("Nome do abrigo não pode ser vazio.");
        }
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new InvalidUserInputException("Telefone do abrigo não pode ser vazio.");
        }
        if (email == null || email.isBlank()) {
            throw new InvalidUserInputException("Email do abrigo não pode ser vazio.");
        }

        Shelter created = shelterGateway.registerShelter(new Shelter(
                null,
                name.trim(),
                new PhoneNumber(phoneNumber.trim()),
                new Email(email.trim())
        ));

        return "Abrigo criado com id: " + created.id();
    }
}