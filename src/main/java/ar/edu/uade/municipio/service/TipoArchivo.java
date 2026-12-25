package ar.edu.uade.municipio.service;

import java.util.Arrays;

import org.springframework.http.MediaType;

/** El tipo sale del contenido, nunca del nombre que diga el cliente. */
public enum TipoArchivo {

    JPG("jpg", MediaType.IMAGE_JPEG, new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}),
    PNG("png", MediaType.IMAGE_PNG, new byte[] {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'}),
    GIF("gif", MediaType.IMAGE_GIF, "GIF8".getBytes()),
    PDF("pdf", MediaType.APPLICATION_PDF, "%PDF-".getBytes()),
    OTRO("bin", MediaType.APPLICATION_OCTET_STREAM, new byte[0]);

    private final String extension;
    private final MediaType contenido;
    private final byte[] firma;

    TipoArchivo(String extension, MediaType contenido, byte[] firma) {
        this.extension = extension;
        this.contenido = contenido;
        this.firma = firma;
    }

    static TipoArchivo detectar(byte[] bytes) {
        return Arrays.stream(values())
                .filter(tipo -> tipo.firma.length > 0 && bytes.length >= tipo.firma.length
                        && Arrays.equals(bytes, 0, tipo.firma.length, tipo.firma, 0, tipo.firma.length))
                .findFirst()
                .orElse(OTRO);
    }

    public static TipoArchivo deNombre(String nombre) {
        return Arrays.stream(values())
                .filter(tipo -> nombre.endsWith("." + tipo.extension))
                .findFirst()
                .orElse(OTRO);
    }

    String extension() {
        return extension;
    }

    public MediaType contenido() {
        return contenido;
    }
}
