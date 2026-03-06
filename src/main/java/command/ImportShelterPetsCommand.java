package command;

import application.ImportShelterPetsCommandHandler;
import cli.ConsoleIO;
import exception.RemoteServiceException;

public class ImportShelterPetsCommand implements Command {

    private final ConsoleIO io;
    private final ImportShelterPetsCommandHandler handler;

    public ImportShelterPetsCommand(ConsoleIO io, ImportShelterPetsCommandHandler handler) {
        this.io = io;
        this.handler = handler;
    }

    @Override
    public void execute() {
        try {
            io.println("Digite o id ou nome do abrigo:");
            String shelterIdOrName = io.readLine();

            io.println("Digite o caminho do arquivo CSV (o arquivo deve já existir).");
            io.println("Exemplos: /home/(seu usuario)/Desktop/pets.csv");
            String csvFileName = io.readLine();

            int importedCount = handler.execute(shelterIdOrName, csvFileName);

            io.println("Importação concluída. Pets cadastrados: " + importedCount);

        } catch (RemoteServiceException e) {
            io.println("Erro na importação. Status: " + e.getStatusCode());
            io.println(e.getResponseBody());
        } catch (Exception e) {
            io.println("Erro: " + e.getMessage());
        }
    }
}