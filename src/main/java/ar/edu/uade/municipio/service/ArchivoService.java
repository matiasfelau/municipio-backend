package ar.edu.uade.municipio.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Guarda los adjuntos en disco con un nombre generado y arma sus URLs. */
@Service
public class ArchivoService {

    private static final Logger log = LoggerFactory.getLogger(ArchivoService.class);

    private static final long MAXIMO_POR_ARCHIVO = 10 * 1024 * 1024;
    private static final long MAXIMO_POR_PEDIDO = 50 * 1024 * 1024;
    private static final Pattern NOMBRE =
            Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|gif|pdf|bin)");

    private final Path directorio;

    public ArchivoService(@Value("${municipio.archivos}") Path directorio) throws IOException {
        this.directorio = Files.createDirectories(directorio.toAbsolutePath());
    }

    /**
     * Guarda los adjuntos que la app manda en base64. Los elementos nulos se ignoran: la app los agrega cuando no
     * pudo leer un archivo.
     *
     * @param aceptarCualquiera guarda como {@code .bin} lo que no sea imagen ni PDF, en vez de rechazarlo
     */
    List<String> guardarBase64(List<String> adjuntos, boolean aceptarCualquiera) {
        if (adjuntos == null) {
            return List.of();
        }
        List<byte[]> contenidos = adjuntos.stream().filter(Objects::nonNull).map(ArchivoService::decodificar).toList();
        return guardar(contenidos, aceptarCualquiera);
    }

    /** Valida todo antes de escribir. Si la transacción en curso no se confirma, borra lo escrito. */
    List<String> guardar(List<byte[]> contenidos, boolean aceptarCualquiera) {
        validar(contenidos, aceptarCualquiera);
        List<String> nombres = new ArrayList<>();
        borrarSiSeDeshace(nombres);
        for (byte[] contenido : contenidos) {
            String nombre = UUID.randomUUID() + "." + TipoArchivo.detectar(contenido).extension();
            try {
                Files.write(directorio.resolve(nombre), contenido);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            nombres.add(nombre);
        }
        return nombres;
    }

    /** URLs absolutas con el host del pedido: el emulador entra por {@code 10.0.2.2}. */
    List<String> urls(List<String> nombres) {
        String base = ServletUriComponentsBuilder.fromCurrentContextPath().path("/archivos/").toUriString();
        return nombres.stream().map(nombre -> base + nombre).toList();
    }

    public Resource cargar(String nombre) {
        if (!NOMBRE.matcher(nombre).matches()) {
            throw Errores.noExiste();
        }
        Resource archivo = new FileSystemResource(directorio.resolve(nombre));
        if (!archivo.exists()) {
            throw Errores.noExiste();
        }
        return archivo;
    }

    private static byte[] decodificar(String adjunto) {
        // Cota antes de decodificar: 4 caracteres de base64 son 3 bytes
        if (adjunto.length() / 4 * 3 > MAXIMO_POR_ARCHIVO + 2) {
            throw rechazarPorTamano();
        }
        try {
            return Base64.getDecoder().decode(adjunto);
        } catch (IllegalArgumentException e) {
            throw Errores.invalido("Un adjunto no es base64 válido");
        }
    }

    private static void validar(List<byte[]> contenidos, boolean aceptarCualquiera) {
        long total = 0;
        for (byte[] contenido : contenidos) {
            total += contenido.length;
            if (contenido.length > MAXIMO_POR_ARCHIVO || total > MAXIMO_POR_PEDIDO) {
                throw rechazarPorTamano();
            }
            if (!aceptarCualquiera && TipoArchivo.detectar(contenido) == TipoArchivo.OTRO) {
                log.atWarn().addKeyValue("motivo", "tipo").log("archivo.rechazado");
                throw Errores.invalido("Solo se aceptan JPG, PNG, GIF y PDF");
            }
        }
    }

    private static RuntimeException rechazarPorTamano() {
        log.atWarn().addKeyValue("motivo", "tamano").log("archivo.rechazado");
        return Errores.demasiadoGrande();
    }

    private void borrarSiSeDeshace(List<String> nombres) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int estado) {
                if (estado == STATUS_COMMITTED) {
                    return;
                }
                for (String nombre : nombres) {
                    try {
                        Files.deleteIfExists(directorio.resolve(nombre));
                    } catch (IOException e) {
                        log.atWarn().addKeyValue("archivo", nombre).setCause(e).log("archivo.sin_borrar");
                    }
                }
            }
        });
    }
}
