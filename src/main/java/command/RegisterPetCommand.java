package command;

import application.RegisterPetCommandHandler;
import cli.ConsoleIO;
import exception.EntityNotFoundException;
import exception.InvalidUserInputException;

public class RegisterPetCommand implements Command {

    private final ConsoleIO io;
    private final RegisterPetCommandHandler handler;

    public RegisterPetCommand(ConsoleIO io, RegisterPetCommandHandler handler) {
        this.io = io;
        this.handler = handler;
    }

    @Override
    public void execute() {
        try {
            io.println("Digite o id ou nome do abrigo:");
            String shelter = io.readLine();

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

            var pet = handler.execute(shelter, type, name, breed, age, color, weight);

            io.println("Pet cadastrado com sucesso! Id: " + pet.id());

        } catch (InvalidUserInputException | EntityNotFoundException e) {
            io.println("Erro: " + e.getMessage());
        } catch (Exception e) {
            io.println("Erro inesperado: " + e.getMessage());
        }
    }
}