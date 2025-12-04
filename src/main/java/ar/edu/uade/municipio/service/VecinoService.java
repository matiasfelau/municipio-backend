package ar.edu.uade.municipio.service;

import ar.edu.uade.municipio.dto.CredencialVecinoDTO;
import ar.edu.uade.municipio.dto.TokenDTO;
import ar.edu.uade.municipio.entity.Vecino;
import ar.edu.uade.municipio.repository.VecinoRepository;
import ar.edu.uade.municipio.security.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VecinoService {

    @Autowired
    private VecinoRepository vecinoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Transactional
    public Boolean registrarVecino(CredencialVecinoDTO credencial) {
        if (vecinoRepository.existsByDocumento(credencial.getDocumento())) {
            return false;
        }
        
        if (vecinoRepository.existsByEmail(credencial.getEmail())) {
            return false;
        }

        Vecino vecino = new Vecino();
        vecino.setDocumento(credencial.getDocumento());
        vecino.setEmail(credencial.getEmail());
        vecino.setPassword(passwordEncoder.encode(credencial.getPassword()));
        vecino.setNombre("");
        vecino.setApellido("");
        
        vecinoRepository.save(vecino);
        return true;
    }

    public TokenDTO login(CredencialVecinoDTO credencial) {
        Vecino vecino = vecinoRepository.findByDocumento(credencial.getDocumento())
            .orElseThrow(() -> new RuntimeException("Vecino no encontrado"));

        if (!passwordEncoder.matches(credencial.getPassword(), vecino.getPassword())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        String token = jwtTokenUtil.generateToken(vecino.getDocumento(), "VECINO");
        return new TokenDTO(token);
    }

    public Boolean confirmarPrimerIngreso(String documento) {
        return vecinoRepository.existsByDocumento(documento);
    }

    @Transactional
    public Boolean modificarPassword(CredencialVecinoDTO credencial) {
        Vecino vecino = vecinoRepository.findByDocumento(credencial.getDocumento())
            .orElseThrow(() -> new RuntimeException("Vecino no encontrado"));
        
        vecino.setPassword(passwordEncoder.encode(credencial.getPassword()));
        vecinoRepository.save(vecino);
        return true;
    }

    @Transactional
    public Boolean recuperarPassword(CredencialVecinoDTO credencial) {
        Vecino vecino = vecinoRepository.findByEmail(credencial.getEmail())
            .orElseThrow(() -> new RuntimeException("Email no encontrado"));
        
        if (!vecino.getDocumento().equals(credencial.getDocumento())) {
            throw new RuntimeException("Documento no coincide");
        }
        
        vecino.setPassword(passwordEncoder.encode(credencial.getPassword()));
        vecinoRepository.save(vecino);
        return true;
    }

    public Vecino obtenerPerfil(String documento) {
        return vecinoRepository.findByDocumento(documento)
            .orElseThrow(() -> new RuntimeException("Vecino no encontrado"));
    }
}
