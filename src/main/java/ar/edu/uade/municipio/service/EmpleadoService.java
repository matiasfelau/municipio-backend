package ar.edu.uade.municipio.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.uade.municipio.dto.EmpleadoDto;
import ar.edu.uade.municipio.dto.TokenDto;
import ar.edu.uade.municipio.entity.Empleado;
import ar.edu.uade.municipio.repository.EmpleadoRepository;
import ar.edu.uade.municipio.security.Rol;
import ar.edu.uade.municipio.security.Sesion;
import ar.edu.uade.municipio.security.Tokens;

@Service
public class EmpleadoService {

    private static final Logger log = LoggerFactory.getLogger(EmpleadoService.class);

    private final EmpleadoRepository empleados;
    private final Passwords passwords;
    private final Tokens tokens;

    public EmpleadoService(EmpleadoRepository empleados, Passwords passwords, Tokens tokens) {
        this.empleados = empleados;
        this.passwords = passwords;
        this.tokens = tokens;
    }

    @Transactional(readOnly = true)
    public TokenDto ingresar(EmpleadoDto.Credencial credencial) {
        Empleado empleado = empleados.findById(credencial.legajo()).orElse(null);
        if (!passwords.coincide(credencial.password(), empleado == null ? null : empleado.getPasswordHash())) {
            log.atWarn().addKeyValue("legajo", credencial.legajo()).log("ingreso.fallido");
            throw Errores.invalido("Legajo o contraseña incorrectos");
        }
        log.atInfo().addKeyValue("legajo", empleado.getLegajo()).log("ingreso.correcto");
        return new TokenDto(tokens.emitir(new Sesion(Rol.EMPLEADO, String.valueOf(empleado.getLegajo()),
                empleado.getDocumento(), empleado.getRubro().getId())));
    }

    @Transactional(readOnly = true)
    public EmpleadoDto.Perfil perfil(Sesion sesion, Integer legajo) {
        if (!sesion.sujeto().equals(String.valueOf(legajo))) {
            throw new AccessDeniedException("El legajo no es el de la sesión");
        }
        Empleado empleado = empleados.findById(legajo).orElseThrow(Errores::noExiste);
        return new EmpleadoDto.Perfil(empleado.getLegajo(), empleado.getNombre(), empleado.getApellido(),
                empleado.getDocumento(), empleado.getRubro().getDescripcion());
    }
}
