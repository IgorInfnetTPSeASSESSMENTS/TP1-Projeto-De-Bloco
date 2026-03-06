package cli;

import exception.InvalidUserInputException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuOptionTest {

    @Test
    void shouldParseValidOptions() {
        assertEquals(MenuOption.LISTAR_ABRIGOS, MenuOption.fromUserInput("1"));
        assertEquals(MenuOption.SAIR, MenuOption.fromUserInput("0"));
    }

    @Test
    void shouldTrimSpaces() {
        assertEquals(MenuOption.CADASTRAR_ABRIGO, MenuOption.fromUserInput(" 2 "));
    }

    @Test
    void shouldRejectNull() {
        assertThrows(InvalidUserInputException.class, () -> MenuOption.fromUserInput(null));
    }

    @Test
    void shouldRejectNonNumber() {
        assertThrows(InvalidUserInputException.class, () -> MenuOption.fromUserInput("abc"));
    }

    @Test
    void shouldRejectOutOfRange() {
        assertThrows(InvalidUserInputException.class, () -> MenuOption.fromUserInput("-1"));
        assertThrows(InvalidUserInputException.class, () -> MenuOption.fromUserInput("1000"));
    }
}