package ar.edu.uade.municipio.service;

import ar.edu.uade.municipio.dto.TokenDTO;
import ar.edu.uade.municipio.entity.Empleado;
import ar.edu.uade.municipio.repository.EmpleadoRepository;
import ar.edu.uade.municipio.security.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class EmpleadoService {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    public TokenDTO login(Empleado empleado) {
        Empleado empleadoDb = empleadoRepository.findByDocumento(empleado.getDocumento())
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

        if (!passwordEncoder.matches(empleado.getPassword(), empleadoDb.getPassword())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        String token = jwtTokenUtil.generateToken(String.valueOf(empleadoDb.getLegajo()), "EMPLEADO");
        return new TokenDTO(token);
    }

    public Empleado obtenerPerfil(Integer legajo) {
        return empleadoRepository.findByLegajo(legajo)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
    }
}
