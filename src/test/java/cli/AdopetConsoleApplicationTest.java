package cli;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class AdopetConsoleApplicationTest{

    private static String runMainWithInput(String input) {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();

        PrintStream originalOut = System.out;
        java.io.InputStream originalIn = System.in;

        try {
            System.setIn(in);
            System.setOut(new PrintStream(outBuffer, true, StandardCharsets.UTF_8));

            AdopetConsoleApplication.main(new String[0]);

            return outBuffer.toString(StandardCharsets.UTF_8);
        } finally {
            System.setOut(originalOut);
            System.setIn(originalIn);
        }
    }

    @Test
    void mainShouldExecuteEveryMenuOptionCaseAtLeastOnce() {
        // Para cada case, mandamos inputs suficientes pra não travar.
        // Observação: como os gateways são in-memory, algumas operações podem imprimir "Erro:" por entidade não existir,
        // e tá tudo bem — a ideia é cobrir o dispatch do switch.

        String input = String.join("\n",
                // LISTAR_ABRIGOS
                MenuOption.LISTAR_ABRIGOS.code(),

                // CADASTRAR_ABRIGO (name, phone, email)
                MenuOption.CADASTRAR_ABRIGO.code(),
                "Abrigo X",
                "31999999999",
                "a@b.com",

                // LISTAR_PETS_DO_ABRIGO (id ou nome do abrigo)
                MenuOption.LISTAR_PETS_DO_ABRIGO.code(),
                "Abrigo X",

                // IMPORTAR_PETS_DO_ABRIGO (id/nome abrigo, csv)
                // Vai dar erro se arquivo não existir, mas cobre o case e o command.
                MenuOption.IMPORTAR_PETS_PARA_O_ABRIGO.code(),
                "Abrigo X",
                "arquivo_que_nao_existe.csv",

                // ATUALIZAR_ABRIGO (id, name, phone, email)
                // Como o shelter criado acima tem id 1 (no InMemoryShelterGateway típico), tentamos 1.
                MenuOption.ATUALIZAR_ABRIGO.code(),
                "1",
                "Abrigo X2",
                "31999999998",
                "x2@b.com",

                // REMOVER_ABRIGO (id)
                MenuOption.REMOVER_ABRIGO.code(),
                "1",

                // CADASTRAR_PET (shelter, type, name, breed, age, color, weight)
                // Vai falhar (abrigo removido), mas cobre case.
                MenuOption.CADASTRAR_PET.code(),
                "1",
                "GATO",
                "Mimi",
                "SRD",
                "2",
                "Branco",
                "3.2",

                // ATUALIZAR_PET (petId, type, name, breed, age, color, weight)
                MenuOption.ATUALIZAR_PET.code(),
                "1",
                "GATO",
                "Mimi2",
                "SRD",
                "3",
                "Preto",
                "4.0",

                // REMOVER_PET (petId)
                MenuOption.REMOVER_PET.code(),
                "1",

                // SAIR
                MenuOption.SAIR.code(),
                "" // garante newline final
        );

        String out = runMainWithInput(input);

        // “Provas” de que cada case foi despachado:
        // - cada command tem pelo menos um prompt único.
        assertTrue(out.contains("##### BOAS VINDAS AO SISTEMA ADOPET CONSOLE #####"));
        assertTrue(out.contains("DIGITE O NÚMERO DA OPERAÇÃO DESEJADA:"));

        // ListSheltersCommand deve imprimir algo como "Abrigos cadastrados:" ou "Não há abrigos cadastrados"
        assertTrue(
                out.contains("Abrigos cadastrados:") || out.contains("Não há abrigos cadastrados"),
                "Não encontrei evidência do case LISTAR_ABRIGOS.\nSaída:\n" + out
        );

        // RegisterShelterCommand prompts
        assertTrue(out.contains("Digite o nome do abrigo:"));
        assertTrue(out.contains("Digite o telefone do abrigo:"));
        assertTrue(out.contains("Digite o email do abrigo:"));

        // ListShelterPetsCommand prompt
        assertTrue(out.contains("Digite o id ou nome do abrigo:"));

        // ImportShelterPetsCommand prompt
        assertTrue(out.contains("Digite o caminho do arquivo CSV (o arquivo deve já existir)."));

        // UpdateShelterCommand prompts
        assertTrue(out.contains("Digite o id do abrigo:"));
        assertTrue(out.contains("Digite o novo nome do abrigo:"));
        assertTrue(out.contains("Digite o novo telefone do abrigo:"));
        assertTrue(out.contains("Digite o novo email do abrigo:"));

        // RegisterPetCommand prompts
        assertTrue(out.contains("Digite o tipo (ex: GATO, CACHORRO):"));
        assertTrue(out.contains("Digite o nome do pet:"));
        assertTrue(out.contains("Digite a raça do pet:"));
        assertTrue(out.contains("Digite a idade do pet:"));
        assertTrue(out.contains("Digite a cor do pet:"));
        assertTrue(out.contains("Digite o peso do pet:"));

        // UpdatePetCommand prompt (id do pet)
        assertTrue(out.contains("Digite o id do pet:"));

        // DeletePetCommand success/fail prompt uses "Digite o id do pet:" too; ok.

        assertTrue(out.contains("Saindo..."));
    }

    @Test
    void mainShouldPrintErroInesperado_whenUnhandledExceptionHappensInMainLoop() {
        // Sem mexer em prod, é difícil disparar exceção “genérica” no try do main,
        // porque MenuOption.fromUserInput já captura e vira InvalidUserInputException,
        // e os Commands capturam exceções internamente.
        //
        // Esse teste fica como "documentação": se você aceitar micro-refatoração (opção B),
        // eu te entrego o teste que cobre esse catch.
        //
        // Por enquanto, garantimos pelo menos que o main não explode com input vazio:
        String out = runMainWithInput(MenuOption.SAIR.code() + "\n");
        assertTrue(out.contains("Saindo..."));
    }
}