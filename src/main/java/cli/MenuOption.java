package cli;

import exception.InvalidUserInputException;

import java.util.Map;

public enum MenuOption {

    LISTAR_ABRIGOS("1"),
    CADASTRAR_ABRIGO("2"),
    LISTAR_PETS_DO_ABRIGO("3"),
    IMPORTAR_PETS_PARA_O_ABRIGO("4"),

    ATUALIZAR_ABRIGO("5"),
    REMOVER_ABRIGO("6"),

    CADASTRAR_PET("7"),
    ATUALIZAR_PET("8"),
    REMOVER_PET("9"),
    EXPORTAR_PETS_DO_ABRIGO("10"),

    SAIR("0");

    private static final Map<String, MenuOption> BY_CODE =
            java.util.Arrays.stream(values()).collect(java.util.stream.Collectors.toMap(MenuOption::code, v -> v));

    private final String code;

    MenuOption(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public static MenuOption fromUserInput(String input) {
        if (input == null || input.isBlank()) {
            throw new InvalidUserInputException("Opção inválida.");
        }
        MenuOption option = BY_CODE.get(input.trim());
        if (option == null) throw new InvalidUserInputException("Opção inválida.");
        return option;
    }
}