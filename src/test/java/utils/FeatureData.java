package utils;

import io.cucumber.datatable.DataTable;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Turns values written in feature files into the values the tests use. */
public final class FeatureData {

    private FeatureData() {
    }

    /** Cucumber reads a blank cell as null, whereas in these features it means an empty value. */
    public static List<Map<String, String>> rows(DataTable table) {
        return table.asMaps().stream()
                .map(row -> row.entrySet().stream().collect(Collectors.toMap(
                        Map.Entry::getKey,
                        cell -> cell.getValue() == null ? "" : cell.getValue())))
                .toList();
    }

    /** Gherkin trims table cells, so feature files write a significant space as [space]. */
    public static String decode(String value) {
        return value.replace("[space]", " ");
    }
}
