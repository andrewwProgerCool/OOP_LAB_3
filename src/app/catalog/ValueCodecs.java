package app.catalog;

import java.util.Locale;
import java.util.Map;

import app.serialization.bson.BsonDocument;

/**
 * Stores reusable codecs for primitive property types.
 */
final class ValueCodecs {
    private static final Map<String, Boolean> BOOLEAN_TOKENS = Map.ofEntries(
            Map.entry("true", true),
            Map.entry("false", false),
            Map.entry("yes", true),
            Map.entry("no", false),
            Map.entry("y", true),
            Map.entry("n", false),
            Map.entry("1", true),
            Map.entry("0", false)
    );

    static final ValueCodec<String> STRING = new SimpleValueCodec<>(
            BsonDocument::putString,
            BsonDocument::getString,
            ValueCodecs::parseText,
            value -> value,
            "text"
    );

    static final ValueCodec<Integer> INTEGER = new SimpleValueCodec<>(
            BsonDocument::putInt,
            BsonDocument::getInt,
            ValueCodecs::parseInteger,
            String::valueOf,
            "integer"
    );

    static final ValueCodec<Double> DOUBLE = new SimpleValueCodec<>(
            BsonDocument::putDouble,
            BsonDocument::getDouble,
            ValueCodecs::parseDouble,
            value -> String.format(Locale.US, "%.2f", value),
            "decimal number"
    );

    static final ValueCodec<Boolean> BOOLEAN = new SimpleValueCodec<>(
            BsonDocument::putBoolean,
            BsonDocument::getBoolean,
            ValueCodecs::parseBoolean,
            String::valueOf,
            "true/false"
    );

    /**
     * Prevents manual instantiation.
     */
    private ValueCodecs() {
    }

    /**
     * Parses a non-empty text value.
     *
     * @param rawText raw console text
     * @return validated text
     */
    private static String parseText(String rawText) {
        String normalized = rawText == null ? "" : rawText.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("The value must not be empty.");
        }
        return normalized;
    }

    /**
     * Parses an integer value.
     *
     * @param rawText raw console text
     * @return parsed integer
     */
    private static Integer parseInteger(String rawText) {
        try {
            return Integer.parseInt(parseText(rawText));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a valid integer.", exception);
        }
    }

    /**
     * Parses a decimal number.
     *
     * @param rawText raw console text
     * @return parsed decimal number
     */
    private static Double parseDouble(String rawText) {
        try {
            return Double.parseDouble(parseText(rawText));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a valid decimal number.", exception);
        }
    }

    /**
     * Parses a boolean value from several common text tokens.
     *
     * @param rawText raw console text
     * @return parsed boolean
     */
    private static Boolean parseBoolean(String rawText) {
        String normalized = parseText(rawText).toLowerCase(Locale.ROOT);
        Boolean value = BOOLEAN_TOKENS.get(normalized);
        if (value == null) {
            throw new IllegalArgumentException("Enter true/false, yes/no, y/n, or 1/0.");
        }
        return value;
    }
}
