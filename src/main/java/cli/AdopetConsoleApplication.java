package cli;

import application.*;
import command.*;
import command.DeletePetCommand;
import command.DeleteShelterCommand;
import command.RegisterPetCommand;
import command.UpdatePetCommand;
import command.UpdateShelterCommand;
import exception.InvalidUserInputException;
import gateway.PetGateway;
import gateway.ShelterGateway;
import infrastructure.memory.InMemoryPetGateway;
import infrastructure.memory.InMemoryShelterGateway;

import java.util.Scanner;

/*
 * Console application wiring.
 * - Uses in-memory gateways for demonstration and local runs.
 * - Builds one instance of each query/command handler and passes them to CLI commands.
 * - Simple CQS approach: queries are separate from command handlers; CommandExecutor
 *   is a minimal invoker that triggers `Command.execute()`.
 */
public class AdopetConsoleApplication {

    public static void main(String[] args) {
        CommandExecutor executor = new CommandExecutor();

        ConsoleIO io = new SystemConsoleIO(new Scanner(System.in));

        // Infra: in-memory (sem HTTP)
        ShelterGateway shelterGateway = new InMemoryShelterGateway();
        PetGateway petGateway = new InMemoryPetGateway(shelterGateway);

        // CQS: Query/Command handlers
        ListSheltersQuery listSheltersQuery = new ListSheltersQuery(shelterGateway);
        RegisterShelterCommandHandler registerShelterHandler = new RegisterShelterCommandHandler(shelterGateway);
        UpdateShelterCommandHandler updateShelterHandler = new UpdateShelterCommandHandler(shelterGateway);
        DeleteShelterCommandHandler deleteShelterHandler = new DeleteShelterCommandHandler(shelterGateway);

        ListShelterPetsQuery listShelterPetsQuery = new ListShelterPetsQuery(petGateway);
        ImportShelterPetsCommandHandler importShelterPetsHandler = new ImportShelterPetsCommandHandler(petGateway);
        RegisterPetCommandHandler registerPetHandler = new RegisterPetCommandHandler(petGateway);
        UpdatePetCommandHandler updatePetHandler = new UpdatePetCommandHandler(petGateway);
        DeletePetCommandHandler deletePetHandler = new DeletePetCommandHandler(petGateway);
        ExportShelterPetsCommandHandler exportShelterPetsHandler = new ExportShelterPetsCommandHandler(petGateway);

        io.println("##### BOAS VINDAS AO SISTEMA ADOPET CONSOLE #####");

        MenuOption selectedOption = null;
        while (selectedOption != MenuOption.SAIR) {
            printMenu(io);

            try {
                selectedOption = MenuOption.fromUserInput(io.readLine());

                switch (selectedOption) {
                    case LISTAR_ABRIGOS ->
                            executor.executeCommand(new ListSheltersCommand(io, listSheltersQuery));

                    case CADASTRAR_ABRIGO ->
                            executor.executeCommand(new RegisterShelterCommand(io, registerShelterHandler));

                    case LISTAR_PETS_DO_ABRIGO ->
                            executor.executeCommand(new ListShelterPetsCommand(io, listShelterPetsQuery));

                    case IMPORTAR_PETS_PARA_O_ABRIGO ->
                            executor.executeCommand(new ImportShelterPetsCommand(io, importShelterPetsHandler));

                    case ATUALIZAR_ABRIGO ->
                            executor.executeCommand(new UpdateShelterCommand(io, updateShelterHandler) );

                    case REMOVER_ABRIGO ->
                            executor.executeCommand(new DeleteShelterCommand(io, deleteShelterHandler));

                    case CADASTRAR_PET ->
                            executor.executeCommand(new RegisterPetCommand(io, registerPetHandler));

                    case ATUALIZAR_PET ->
                            executor.executeCommand(new UpdatePetCommand(io, updatePetHandler));

                    case REMOVER_PET ->
                            executor.executeCommand(new DeletePetCommand(io, deletePetHandler));

                    case EXPORTAR_PETS_DO_ABRIGO ->
                            executor.executeCommand(new ExportShelterPetsCommand(io, exportShelterPetsHandler));

                    case SAIR ->
                            io.println("Saindo...");
                }

            } catch (InvalidUserInputException e) {
                io.println(e.getMessage());
            } catch (Exception e) {
                io.println("Erro inesperado: " + e.getMessage());
            }
        }
    }

    private static void printMenu(ConsoleIO io) {
        io.println("\nDIGITE O NÚMERO DA OPERAÇÃO DESEJADA:");
        io.println(MenuOption.LISTAR_ABRIGOS.code() + " -> Listar abrigos cadastrados");
        io.println(MenuOption.CADASTRAR_ABRIGO.code() + " -> Cadastrar novo abrigo");
        io.println(MenuOption.LISTAR_PETS_DO_ABRIGO.code() + " -> Listar pets do abrigo");
        io.println(MenuOption.IMPORTAR_PETS_PARA_O_ABRIGO.code() + " -> Importar pets para o abrigo");

        io.println(MenuOption.ATUALIZAR_ABRIGO.code() + " -> Atualizar abrigo");
        io.println(MenuOption.REMOVER_ABRIGO.code() + " -> Remover abrigo");

        io.println(MenuOption.CADASTRAR_PET.code() + " -> Cadastrar pet");
        io.println(MenuOption.ATUALIZAR_PET.code() + " -> Atualizar pet");
        io.println(MenuOption.REMOVER_PET.code() + " -> Remover pet");
        io.println(MenuOption.EXPORTAR_PETS_DO_ABRIGO.code() + " -> Exportar pets do abrigo para CSV");

        io.println(MenuOption.SAIR.code() + " -> Sair");
    }
}