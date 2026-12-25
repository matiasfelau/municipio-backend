package ar.edu.uade.municipio.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Páginas desde 1, de 10 elementos, lo más nuevo primero. */
final class Paginas {

    private static final int TAMANO = 10;
    private static final int ULTIMA_POSIBLE = Integer.MAX_VALUE / TAMANO;

    private Paginas() {
    }

    static Pageable pedir(int pagina) {
        if (pagina < 1 || pagina > ULTIMA_POSIBLE) {
            throw Errores.invalido("La primera página es la 1");
        }
        return PageRequest.of(pagina - 1, TAMANO, Sort.by(Sort.Direction.DESC, "id"));
    }

    static int cantidad(long total) {
        return (int) ((total + TAMANO - 1) / TAMANO);
    }
}
