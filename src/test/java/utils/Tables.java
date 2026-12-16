package utils;

import io.cucumber.datatable.DataTable;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class Tables {

    private Tables() {
    }

    /** Cucumber reads a blank cell as null, whereas in these features it means an empty value. */
    public static List<Map<String, String>> rows(DataTable table) {
        return table.asMaps().stream()
                .map(row -> row.entrySet().stream().collect(Collectors.toMap(
                        Map.Entry::getKey,
                        cell -> cell.getValue() == null ? "" : cell.getValue())))
                .toList();
    }
}
