package command;

import application.RegisterShelterCommandHandler;
import cli.ConsoleIO;
import exception.RemoteServiceException;

public class RegisterShelterCommand implements Command {

    private final ConsoleIO io;
    private final RegisterShelterCommandHandler handler;

    public RegisterShelterCommand(ConsoleIO io, RegisterShelterCommandHandler handler) {
        this.io = io;
        this.handler = handler;
    }

    @Override
    public void execute() {
        try {
            io.println("Digite o nome do abrigo:");
            String name = io.readLine();

            io.println("Digite o telefone do abrigo:");
            String phoneNumber = io.readLine();

            io.println("Digite o email do abrigo:");
            String email = io.readLine();

            String response = handler.execute(name, phoneNumber, email);

            io.println("Abrigo cadastrado com sucesso!");
            io.println(response);

        } catch (RemoteServiceException e) {
            io.println("Erro ao cadastrar abrigo. Status: " + e.getStatusCode());
            io.println(e.getResponseBody());
        } catch (Exception e) {
            io.println("Erro: " + e.getMessage());
        }
    }
}