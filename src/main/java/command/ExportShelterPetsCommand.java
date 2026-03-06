package command;

import application.ExportShelterPetsCommandHandler;
import cli.ConsoleIO;

public class ExportShelterPetsCommand implements Command {

    private final ConsoleIO io;
    private final ExportShelterPetsCommandHandler handler;

    public ExportShelterPetsCommand(ConsoleIO io, ExportShelterPetsCommandHandler handler) {
        this.io = io;
        this.handler = handler;
    }

    @Override
    public void execute() {
        try {
            io.println("Digite o id ou nome do abrigo:");
            String shelterIdOrName = io.readLine();

            io.println("Digite o caminho do arquivo CSV de saída (será criado/sobrescrito).");
            io.println("Exemplos: /home/(seu usuario)/Desktop/pets_export.csv");
            String csvFileName = io.readLine();

            int exported = handler.execute(shelterIdOrName, csvFileName);

            io.println("Exportação concluída. Pets exportados: " + exported);

        } catch (Exception e) {
            io.println("Erro: " + e.getMessage());
        }
    }
}