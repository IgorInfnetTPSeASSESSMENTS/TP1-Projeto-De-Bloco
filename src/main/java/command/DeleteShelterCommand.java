package command;

import application.DeleteShelterCommandHandler;
import cli.ConsoleIO;
import exception.EntityNotFoundException;
import exception.InvalidUserInputException;

public class DeleteShelterCommand implements Command {

    private final ConsoleIO io;
    private final DeleteShelterCommandHandler handler;

    public DeleteShelterCommand(ConsoleIO io, DeleteShelterCommandHandler handler) {
        this.io = io;
        this.handler = handler;
    }

    @Override
    public void execute() {
        try {
            io.println("Digite o id do abrigo:");
            Long id = Long.parseLong(io.readLine().trim());

            handler.execute(id);

            io.println("Abrigo removido com sucesso!");

        } catch (InvalidUserInputException | EntityNotFoundException e) {
            io.println("Erro: " + e.getMessage());
        } catch (Exception e) {
            io.println("Erro inesperado: " + e.getMessage());
        }
    }
}