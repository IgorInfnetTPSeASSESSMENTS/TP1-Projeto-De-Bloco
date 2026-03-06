package command;

import application.UpdateShelterCommandHandler;
import cli.ConsoleIO;
import exception.EntityNotFoundException;
import exception.DuplicateEntityException;
import exception.InvalidUserInputException;

public class UpdateShelterCommand implements Command {

    private final ConsoleIO io;
    private final UpdateShelterCommandHandler handler;

    public UpdateShelterCommand(ConsoleIO io, UpdateShelterCommandHandler handler) {
        this.io = io;
        this.handler = handler;
    }

    @Override
    public void execute() {
        try {
            io.println("Digite o id do abrigo:");
            Long id = Long.parseLong(io.readLine().trim());

            io.println("Digite o novo nome do abrigo:");
            String name = io.readLine();

            io.println("Digite o novo telefone do abrigo:");
            String phone = io.readLine();

            io.println("Digite o novo email do abrigo:");
            String email = io.readLine();

            handler.execute(id, name, phone, email);

            io.println("Abrigo atualizado com sucesso!");

        } catch (InvalidUserInputException | EntityNotFoundException | DuplicateEntityException e) {
            io.println("Erro: " + e.getMessage());
        } catch (Exception e) {
            io.println("Erro inesperado: " + e.getMessage());
        }
    }
}