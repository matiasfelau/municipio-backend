package ar.edu.uade.municipio.service;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.uade.municipio.dto.TokenDto;
import ar.edu.uade.municipio.dto.VecinoDto;
import ar.edu.uade.municipio.entity.Vecino;
import ar.edu.uade.municipio.repository.VecinoRepository;
import ar.edu.uade.municipio.security.Documentos;
import ar.edu.uade.municipio.security.Rol;
import ar.edu.uade.municipio.security.Sesion;
import ar.edu.uade.municipio.security.Tokens;

@Service
public class VecinoService {

    private static final Logger log = LoggerFactory.getLogger(VecinoService.class);

    private final VecinoRepository vecinos;
    private final Passwords passwords;
    private final CorreoService correo;
    private final Tokens tokens;

    public VecinoService(VecinoRepository vecinos, Passwords passwords, CorreoService correo, Tokens tokens) {
        this.vecinos = vecinos;
        this.passwords = passwords;
        this.correo = correo;
        this.tokens = tokens;
    }

    /** Exige estar en el padrón, no tener cuenta y un correo que no use nadie. */
    public void registrar(VecinoDto.Credencial credencial) {
        String email = normalizar(credencial.email());
        Vecino vecino = vecinos.findById(Documentos.normalizar(credencial.documento()))
                .filter(encontrado -> encontrado.getPasswordHash() == null)
                .filter(encontrado -> !email.isEmpty() && !vecinos.existsByEmail(email))
                .orElseThrow(() -> Errores.invalido("No se puede registrar con esos datos"));
        enviarPasswordNueva(vecino, email);
        log("vecino.registrado", vecino.getDocumento());
    }

    public TokenDto ingresar(VecinoDto.Credencial credencial) {
        String documento = Documentos.normalizar(credencial.documento());
        Vecino vecino = vecinos.findById(documento).orElse(null);
        if (!passwords.coincide(credencial.password(), vecino == null ? null : vecino.getPasswordHash())) {
            log.atWarn().addKeyValue("vecino", Documentos.ocultar(documento)).log("ingreso.fallido");
            throw Errores.invalido("Documento o contraseña incorrectos");
        }
        log("ingreso.correcto", documento);
        return new TokenDto(tokens.emitir(new Sesion(Rol.VECINO, documento, documento, null)));
    }

    /**
     * No devuelve nada que dependa de los datos y corre aparte, para que ni la respuesta ni su tiempo digan si la
     * cuenta existe.
     */
    @Async
    public void recuperar(VecinoDto.Credencial credencial) {
        String email = normalizar(credencial.email());
        vecinos.findById(Documentos.normalizar(credencial.documento()))
                .filter(vecino -> vecino.getPasswordHash() != null && email.equals(vecino.getEmail()))
                .ifPresent(vecino -> {
                    enviarPasswordNueva(vecino, email);
                    log("password.recuperada", vecino.getDocumento());
                });
    }

    @Transactional(readOnly = true)
    public boolean usaPasswordGenerada(Sesion sesion, String documento) {
        if (!propio(sesion, documento).isPrimerIngresoPendiente()) {
            throw Errores.invalido("El primer ingreso ya está confirmado");
        }
        return true;
    }

    /** Con la contraseña vacía se mantiene la actual y solo se confirma el primer ingreso. */
    @Transactional
    public void confirmarPrimerIngreso(Sesion sesion, VecinoDto.Credencial credencial) {
        Vecino vecino = propio(sesion, credencial.documento());
        String nueva = credencial.password();
        vecino.confirmarPrimerIngreso(nueva == null || nueva.isEmpty() ? null : passwords.codificar(nueva));
        log("password.confirmada", vecino.getDocumento());
    }

    @Transactional(readOnly = true)
    public VecinoDto.Perfil perfil(Sesion sesion, String documento) {
        Vecino vecino = propio(sesion, documento);
        return new VecinoDto.Perfil(vecino.getNombre(), vecino.getApellido(), vecino.getDocumento(),
                vecino.getEmail());
    }

    private Vecino propio(Sesion sesion, String documento) {
        return vecinos.findById(sesion.documentoPropio(documento)).orElseThrow(Errores::noExiste);
    }

    /** El correo sale antes de guardar: si falla, la cuenta queda como estaba y se puede reintentar. */
    private void enviarPasswordNueva(Vecino vecino, String email) {
        String password = passwords.generar();
        correo.enviarPassword(email, vecino.getNombre(), password);
        vecino.asignarPasswordGenerada(email, passwords.codificar(password));
        vecinos.save(vecino);
    }

    private static String normalizar(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static void log(String evento, String documento) {
        log.atInfo().addKeyValue("vecino", Documentos.ocultar(documento)).log(evento);
    }
}
