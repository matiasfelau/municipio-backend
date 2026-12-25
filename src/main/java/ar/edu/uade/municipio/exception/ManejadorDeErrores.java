package ar.edu.uade.municipio.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import ar.edu.uade.municipio.config.CorrelacionFilter;
import jakarta.servlet.http.HttpServletRequest;

/** Todos los errores salen como {@code application/problem+json} y sin detalles internos. */
@RestControllerAdvice
public class ManejadorDeErrores extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ManejadorDeErrores.class);

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ProblemDetail> sinSesion() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                .body(problema(HttpStatus.UNAUTHORIZED, "Falta el token o ya no sirve"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail sinPermiso(HttpServletRequest pedido) {
        log.atWarn()
                .addKeyValue("metodo", pedido.getMethod())
                .addKeyValue("ruta", pedido.getRequestURI().replaceAll("(DNI|PAS)[A-Za-z0-9]+", "***"))
                .log("acceso.denegado");
        return problema(HttpStatus.FORBIDDEN, "No tenés permiso para hacer esto");
    }

    /** Dos pedidos simultáneos que rompen una restricción de la base, por ejemplo un correo repetido. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail datosEnConflicto() {
        return problema(HttpStatus.BAD_REQUEST, "Los datos no son válidos");
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail inesperado(Exception error) {
        log.error("error.inesperado", error);
        ProblemDetail problema = problema(HttpStatus.INTERNAL_SERVER_ERROR, "Algo salió mal");
        problema.setProperty("id", MDC.get(CorrelacionFilter.ID));
        return problema;
    }

    private static ProblemDetail problema(HttpStatus estado, String detalle) {
        return ProblemDetail.forStatusAndDetail(estado, detalle);
    }
}
