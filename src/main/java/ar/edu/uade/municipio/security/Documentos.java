package ar.edu.uade.municipio.security;

import java.util.Locale;

/** Documentos con prefijo: DNI12345678 o PASAAA123456. */
public final class Documentos {

    private Documentos() {
    }

    public static String normalizar(String documento) {
        return documento == null ? "" : documento.trim().toUpperCase(Locale.ROOT);
    }

    /** Para los logs: nunca se escribe un documento completo. */
    public static String ocultar(String documento) {
        String normalizado = normalizar(documento);
        return normalizado.length() > 6
                ? normalizado.substring(0, 3) + "***" + normalizado.substring(normalizado.length() - 3)
                : "***";
    }
}
