package ar.edu.uade.municipio.service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class Passwords {

    /** Sin caracteres que se confundan al leerlos en el correo (0 y O, 1, l e I). */
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final int LARGO_GENERADA = 12;
    private static final int BYTES_MAXIMOS_DE_BCRYPT = 72;

    private final SecureRandom azar = new SecureRandom();
    private final PasswordEncoder codificador;
    private final String senuelo;

    Passwords(PasswordEncoder codificador) {
        this.codificador = codificador;
        this.senuelo = codificador.encode(generar());
    }

    String generar() {
        StringBuilder password = new StringBuilder(LARGO_GENERADA);
        for (int i = 0; i < LARGO_GENERADA; i++) {
            password.append(ALFABETO.charAt(azar.nextInt(ALFABETO.length())));
        }
        return password.toString();
    }

    String codificar(String password) {
        if (!entraEnBcrypt(password)) {
            throw Errores.invalido("La contraseña es demasiado larga");
        }
        return codificador.encode(password);
    }

    /** Cuesta lo mismo haya o no cuenta, para que el tiempo no revele si existe. */
    boolean coincide(String ingresada, String hash) {
        String password = ingresada != null && entraEnBcrypt(ingresada) ? ingresada : "";
        boolean coincide = codificador.matches(password, hash == null ? senuelo : hash);
        return coincide && hash != null && !password.isEmpty();
    }

    private static boolean entraEnBcrypt(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= BYTES_MAXIMOS_DE_BCRYPT;
    }
}
