/** Validates fields shared by the model and its pipe-delimited backup format. */
final class TextFields {
    private TextFields() {
    }

    /** Returns trimmed text that is safe to store on one line in the backup. */
    static String required(String value, String field) {
        if (value == null || value.indexOf('|') >= 0
                || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0
                || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " requires non-blank text without pipes or line breaks.");
        }
        return value.trim();
    }
}
