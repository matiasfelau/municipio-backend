package ar.edu.uade.municipio.security;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerExceptionResolver;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

/**
 * La app manda la credencial en el cuerpo, así que hay que leerlo para autenticar y volver a ofrecerlo después al
 * controlador. También limita su tamaño.
 */
class CuerpoRepetibleFilter extends OncePerRequestFilter {

    static final String CUERPO = CuerpoRepetibleFilter.class.getName() + ".cuerpo";

    private static final int MAXIMO_PUBLICO = 64 * 1024;
    /** 50 MB de archivos en base64, más el resto del JSON. */
    private static final int MAXIMO = 70 * 1024 * 1024;

    private final RequestMatcher publicos;
    private final HandlerExceptionResolver errores;

    CuerpoRepetibleFilter(RequestMatcher publicos, HandlerExceptionResolver errores) {
        this.publicos = publicos;
        this.errores = errores;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest pedido, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        if (!esJson(pedido)) {
            cadena.doFilter(pedido, respuesta);
            return;
        }
        int maximo = publicos.matches(pedido) ? MAXIMO_PUBLICO : MAXIMO;
        byte[] cuerpo = pedido.getContentLengthLong() > maximo ? null : pedido.getInputStream().readNBytes(maximo + 1);
        if (cuerpo == null || cuerpo.length > maximo) {
            errores.resolveException(pedido, respuesta, null,
                    new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE, "El pedido es demasiado grande"));
            return;
        }
        pedido.setAttribute(CUERPO, cuerpo);
        cadena.doFilter(new Repetible(pedido, cuerpo), respuesta);
    }

    private static boolean esJson(HttpServletRequest pedido) {
        String tipo = pedido.getHeader(HttpHeaders.CONTENT_TYPE);
        if (tipo == null) {
            return false;
        }
        try {
            return MediaType.APPLICATION_JSON.includes(MediaType.parseMediaType(tipo));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static final class Repetible extends HttpServletRequestWrapper {

        private final byte[] cuerpo;

        private Repetible(HttpServletRequest pedido, byte[] cuerpo) {
            super(pedido);
            this.cuerpo = cuerpo;
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream bytes = new ByteArrayInputStream(cuerpo);
            return new ServletInputStream() {
                @Override
                public int read() {
                    return bytes.read();
                }

                @Override
                public int read(byte[] destino, int desde, int cantidad) {
                    return bytes.read(destino, desde, cantidad);
                }

                @Override
                public boolean isFinished() {
                    return bytes.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener lector) {
                    throw new UnsupportedOperationException();
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
        }
    }
}
