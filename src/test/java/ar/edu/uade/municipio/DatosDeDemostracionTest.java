package ar.edu.uade.municipio;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
        "JWT_SECRET=" + ApiTest.SECRETO,
        "municipio.archivos=target/archivos-de-prueba",
        "spring.flyway.locations=classpath:db/migration,classpath:db/demo"
})
@Import(BaseDeDatos.class)
class DatosDeDemostracionTest {

    @Autowired
    JdbcTemplate base;

    @Autowired
    PasswordEncoder codificador;

    @MockitoBean
    JavaMailSender correo;

    @Test
    void cargaLoQueHaceFaltaParaRecorrerLaApp() {
        assertThat(contar("rubro")).isEqualTo(5);
        assertThat(contar("sitio")).isEqualTo(8);
        assertThat(contar("vecino")).isEqualTo(15);
        assertThat(contar("vecino where password_hash is not null")).isEqualTo(1);
        assertThat(contar("empleado")).isEqualTo(2);
        assertThat(contar("(select distinct rubro_id from empleado) sectores")).isEqualTo(2);
        assertThat(contar("reclamo")).isEqualTo(25);
        assertThat(contar("comercio")).isEqualTo(12);
        assertThat(contar("profesional")).isEqualTo(12);
        assertThat(contar("publicacion")).isEqualTo(12);
        assertThat(contar("denuncia")).isEqualTo(3);
        assertThat(contar("rubro r where (select count(*) from desperfecto d where d.rubro_id = r.id) < 2"))
                .isZero();
        assertThat(contar("reclamo r where not exists (select 1 from movimiento_reclamo m where m.reclamo_id = r.id)"))
                .isZero();
    }

    @Test
    void lasCuentasDeDemostracionUsanLaPasswordDelReadme() {
        assertThat(base.queryForList("""
                select password_hash from vecino where password_hash is not null
                union all select password_hash from empleado""", String.class))
                .hasSize(3)
                .allMatch(hash -> codificador.matches("demo1234", hash));
    }

    private int contar(String desde) {
        return base.queryForObject("select count(*) from " + desde, Integer.class);
    }
}
