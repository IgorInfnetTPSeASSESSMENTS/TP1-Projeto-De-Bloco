package fakes;

import cli.ConsoleIO;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class FakeConsoleIO implements ConsoleIO {

    private final Deque<String> inputs = new ArrayDeque<>();
    private final List<String> outputs = new ArrayList<>();

    public void addInput(String input) {
        inputs.addLast(input);
    }

    public List<String> outputs() {
        return List.copyOf(outputs);
    }

    @Override
    public String readLine() {
        return inputs.isEmpty() ? "" : inputs.removeFirst();
    }

    @Override
    public void println(String message) {
        outputs.add(message);
    }
}