package utils;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/** Shared test data, loaded once from testdata/test-data.json. */
public record TestData(String password, TestData.Customer customer) {

    public record Customer(String firstName, String lastName, String postalCode) {
    }

    private static final String FILE = "/testdata/test-data.json";
    private static final TestData INSTANCE = load();

    public static TestData get() {
        return INSTANCE;
    }

    private static TestData load() {
        try (InputStream in = TestData.class.getResourceAsStream(FILE)) {
            return new ObjectMapper().readValue(Objects.requireNonNull(in, FILE + " not found"), TestData.class);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + FILE, e);
        }
    }
}
