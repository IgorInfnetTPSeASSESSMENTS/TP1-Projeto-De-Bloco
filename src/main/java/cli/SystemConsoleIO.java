package cli;

import java.util.Scanner;

public class SystemConsoleIO implements ConsoleIO {
    private final Scanner scanner;

    public SystemConsoleIO(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public String readLine() {
        return scanner.nextLine();
    }

    @Override
    public void println(String message) {
        System.out.println(message);
    }
}
