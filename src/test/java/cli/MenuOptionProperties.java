package cli;

import exception.InvalidUserInputException;
import net.jqwik.api.*;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class MenuOptionProperties {

    private static final Set<String> VALID_CODES =
            Stream.of(MenuOption.values())
                    .map(MenuOption::code)
                    .collect(Collectors.toSet());

    @Property
    void anyStringThatIsNotAValidCodeShouldThrow(@ForAll String input) {
        Assume.that(input != null);

        String trimmed = input.trim();
        Assume.that(!VALID_CODES.contains(trimmed));

        assertThrows(InvalidUserInputException.class, () -> MenuOption.fromUserInput(input));
    }

    @Property
    void validCodesShouldAlwaysParse(@ForAll("validCodeStrings") String input) {
        assertDoesNotThrow(() -> MenuOption.fromUserInput(input));
    }

    @Provide
    Arbitrary<String> validCodeStrings() {
        return Arbitraries.of(VALID_CODES)
                .map(code -> "  " + code + "  ");
    }
}