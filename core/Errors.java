package core;

public final class Errors {
    private Errors() {
    }

    public static IllegalArgumentException argument(String message) {
        return new IllegalArgumentException("Error: " + message);
    }

    public static IllegalStateException state(String message) {
        return new IllegalStateException("Error: " + message);
    }
}
