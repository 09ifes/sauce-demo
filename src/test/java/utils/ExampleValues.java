package utils;

public final class ExampleValues {

    private ExampleValues() {
    }

    /** Gherkin trims table cells, so feature files write a significant space as [space]. */
    public static String decode(String value) {
        return value.replace("[space]", " ");
    }
}
