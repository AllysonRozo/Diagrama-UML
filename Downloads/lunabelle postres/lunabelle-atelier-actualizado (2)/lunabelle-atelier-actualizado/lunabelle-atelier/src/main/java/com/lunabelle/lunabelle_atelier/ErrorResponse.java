
package com.lunabelle.lunabelle_atelier;

public record ErrorResponse(
        int status,
        String error,
        String message
) {
}
