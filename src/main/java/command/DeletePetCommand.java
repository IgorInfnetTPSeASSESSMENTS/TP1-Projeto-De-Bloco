package command;

import application.DeletePetCommandHandler;
import cli.ConsoleIO;
import exception.EntityNotFoundException;
import exception.InvalidUserInputException;

public class DeletePetCommand implements Command {

    private final ConsoleIO io;
    private final DeletePetCommandHandler handler;

    public DeletePetCommand(ConsoleIO io, DeletePetCommandHandler handler) {
        this.io = io;
        this.handler = handler;
    }

    @Override
    public void execute() {
        try {
            io.println("Digite o id do pet:");
            Long petId = Long.parseLong(io.readLine().trim());

            handler.execute(petId);

            io.println("Pet removido com sucesso!");

        } catch (InvalidUserInputException | EntityNotFoundException e) {
            io.println("Erro: " + e.getMessage());
        } catch (Exception e) {
            io.println("Erro inesperado: " + e.getMessage());
        }
    }
}