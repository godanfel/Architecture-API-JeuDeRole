package api;

import java.util.Arrays;
import java.util.Locale;

/** Lecture des valeurs textuelles des requêtes, avec un message clair si la valeur est inconnue. */
final class RequestValues {

    static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidRequestException("Le champ « " + field + " » est obligatoire.");
        }
        return value;
    }

    static <E extends Enum<E>> E enumValue(Class<E> type, String value, String field) {
        String text = required(value, field).trim().toUpperCase(Locale.ROOT);
        return Arrays.stream(type.getEnumConstants())
                .filter(constant -> constant.name().equals(text))
                .findFirst()
                .orElseThrow(() -> new InvalidRequestException(
                        "Valeur inconnue pour « " + field + " » : " + value
                                + ". Valeurs possibles : " + Arrays.toString(type.getEnumConstants())));
    }

    private RequestValues() {
    }
}
