package command;

import application.ListSheltersQuery;
import cli.ConsoleIO;
import domain.Shelter;
import exception.RemoteServiceException;

import java.util.List;

public class ListSheltersCommand implements Command {

    private final ConsoleIO io;
    private final ListSheltersQuery query;

    public ListSheltersCommand(ConsoleIO io, ListSheltersQuery query) {
        this.io = io;
        this.query = query;
    }

    @Override
    public void execute() {
        try {
            List<Shelter> shelters = query.execute();

            if (shelters.isEmpty()) {
                io.println("Não há abrigos cadastrados");
                return;
            }

            io.println("Abrigos cadastrados:");
            for (Shelter shelter : shelters) {
                String idText = (shelter.id() == null) ? "(sem id)" : shelter.id().toString();
                io.println(idText + " - " + shelter.name());
            }

        } catch (RemoteServiceException e) {
            io.println("Erro ao listar abrigos. Status: " + e.getStatusCode());
            io.println(e.getResponseBody());
        } catch (Exception e) {
            io.println("Erro inesperado: " + e.getMessage());
        }
    }
}