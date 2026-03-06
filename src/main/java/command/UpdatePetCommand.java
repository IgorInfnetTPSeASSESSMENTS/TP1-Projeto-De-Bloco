package command;

import application.UpdatePetCommandHandler;
import cli.ConsoleIO;
import exception.EntityNotFoundException;
import exception.InvalidUserInputException;

public class UpdatePetCommand implements Command {

    private final ConsoleIO io;
    private final UpdatePetCommandHandler handler;

    public UpdatePetCommand(ConsoleIO io, UpdatePetCommandHandler handler) {
        this.io = io;
        this.handler = handler;
    }

    @Override
    public void execute() {
        try {
            io.println("Digite o id do pet:");
            Long petId = Long.parseLong(io.readLine().trim());

            io.println("Digite o tipo (ex: GATO, CACHORRO):");
            String type = io.readLine();

            io.println("Digite o nome do pet:");
            String name = io.readLine();

            io.println("Digite a raça do pet:");
            String breed = io.readLine();

            io.println("Digite a idade do pet:");
            int age = Integer.parseInt(io.readLine().trim());

            io.println("Digite a cor do pet:");
            String color = io.readLine();

            io.println("Digite o peso do pet:");
            double weight = Double.parseDouble(io.readLine().trim());

            handler.execute(petId, type, name, breed, age, color, weight);

            io.println("Pet atualizado com sucesso!");

        } catch (InvalidUserInputException | EntityNotFoundException e) {
            io.println("Erro: " + e.getMessage());
        } catch (Exception e) {
            io.println("Erro inesperado: " + e.getMessage());
        }
    }
}