package command;

import application.ListShelterPetsQuery;
import cli.ConsoleIO;
import domain.Pet;
import exception.RemoteServiceException;

import java.util.List;

public class ListShelterPetsCommand implements Command {

    private final ConsoleIO io;
    private final ListShelterPetsQuery query;

    public ListShelterPetsCommand(ConsoleIO io, ListShelterPetsQuery query) {
        this.io = io;
        this.query = query;
    }

    @Override
    public void execute() {
        try {
            io.println("Digite o id ou nome do abrigo:");
            String shelterIdOrName = io.readLine();

            List<Pet> pets = query.execute(shelterIdOrName);

            if (pets.isEmpty()) {
                io.println("Não há pets cadastrados para este abrigo.");
                return;
            }

            io.println("Pets cadastrados:");
            for (Pet pet : pets) {
                String idText = (pet.id() == null) ? "(sem id)" : pet.id().toString();

                io.println(
                        idText + " - " +
                                pet.type() + " - " +
                                pet.name().value() + " - " +
                                pet.breed() + " - " +
                                pet.age().value() + " ano(s)"
                );
            }

        } catch (RemoteServiceException e) {
            io.println("Erro ao listar pets. Status: " + e.getStatusCode());
            io.println(e.getResponseBody());
        } catch (Exception e) {
            io.println("Erro: " + e.getMessage());
        }
    }
}