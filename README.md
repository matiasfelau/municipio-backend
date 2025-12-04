# Municipio Backend - API REST

Backend desarrollado en Spring Boot para la aplicación móvil municipal Android.

## Tecnologías Utilizadas

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Security + JWT**
- **H2 Database** (desarrollo)
- **PostgreSQL** (producción)
- **Maven**
- **Lombok**

## Estructura del Proyecto

```
src/main/java/ar/edu/uade/municipio/
├── controller/          # Controladores REST
├── service/            # Lógica de negocio
├── repository/         # Repositorios JPA
├── entity/             # Entidades JPA
├── dto/                # Data Transfer Objects
├── security/           # Configuración de seguridad y JWT
├── exception/          # Manejo global de excepciones
└── MunicipioBackendApplication.java
```

## Endpoints Principales

### Autenticación

#### Vecino
- `POST /vecino/registro` - Registrar nuevo vecino
- `POST /vecino/ingreso` - Login vecino (retorna JWT)
- `GET /vecino/confirmar-primer-ingreso/{documento}` - Verificar primer ingreso
- `PUT /vecino/primer-ingreso` - Modificar password
- `PUT /vecino/recuperacion` - Recuperar password
- `GET /vecino/perfil/{documento}` - Obtener perfil

#### Empleado
- `POST /empleado/ingreso` - Login empleado (retorna JWT)
- `GET /empleado/perfil/{legajo}` - Obtener perfil

### Reclamos
- `PUT /reclamo/todos/{pagina}` - Listar reclamos con filtros
- `PUT /reclamo/particular/{id}` - Obtener reclamo específico
- `PUT /reclamo/cantidadPaginas` - Total de páginas
- `POST /reclamo/nuevo` - Crear reclamo
- `POST /reclamo/subirImagenes/{idReclamo}` - Subir imágenes
- `GET /reclamo/fotos/{idReclamo}` - Obtener fotos
- `GET /reclamo/movimientos/{idReclamo}` - Historial de movimientos

### Denuncias
- `PUT /denuncia/todos/{pagina}` - Listar denuncias
- `PUT /denuncia/particular/{id}` - Obtener denuncia específica
- `PUT /denuncia/cantidadPaginas` - Total de páginas
- `POST /denuncia/nueva-denuncia-vecino` - Denunciar vecino
- `POST /denuncia/nueva-denuncia-comercio` - Denunciar comercio
- `GET /denuncia/denunciado/{id}` - Datos del denunciado
- `GET /denuncia/fotos/{idDenuncia}` - Obtener fotos
- `GET /denuncia/movimientos/{idDenuncia}` - Historial

### Comercios
- `PUT /comercio/todos/{pagina}` - Listar comercios
- `PUT /comercio/particular/{id}` - Obtener comercio específico
- `PUT /comercio/cantidadPaginas` - Total de páginas
- `POST /comercio/nuevo` - Crear comercio
- `GET /comercio/fotos/{idComercio}` - Obtener fotos
- `PUT /comercio/propios/{documentoVecino}` - Comercios del vecino

### Profesionales
- `PUT /profesionales/todos/{pagina}` - Listar profesionales
- `PUT /profesionales/cantidad-paginas` - Total de páginas
- `POST /profesionales/nuevo` - Crear profesional

### Publicaciones
- `PUT /publicaciones/{pagina}` - Listar publicaciones
- `PUT /publicaciones/cantidadPaginas` - Total de páginas
- `POST /publicaciones/nuevaPublicacion` - Crear publicación

### Catálogos
- `PUT /rubro/todos` - Listar sectores/rubros
- `PUT /desperfecto/todos` - Listar desperfectos
- `PUT /sitio/todos` - Listar sitios
- `GET /sitio/particular/{idSitio}` - Obtener sitio específico
- `POST /sitio/nuevo` - Crear sitio

## Configuración

### Base de Datos

Por defecto usa H2 en memoria. Para cambiar a PostgreSQL:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/municipio
spring.datasource.username=tu_usuario
spring.datasource.password=tu_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

### JWT

La clave secreta y tiempo de expiración se configuran en `application.properties`:

```properties
jwt.secret=5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437
jwt.expiration=86400000
```

### Archivos

Directorio de upload:

```properties
file.upload-dir=./uploads
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=50MB
```

## Ejecución

### Con Maven

```bash
mvn clean install
mvn spring-boot:run
```

### Jar ejecutable

```bash
mvn clean package
java -jar target/municipio-backend-1.0.0.jar
```

La aplicación estará disponible en `http://localhost:8080`

## Seguridad

### Autenticación JWT

Todos los endpoints (excepto login, registro y publicaciones públicas) requieren token JWT:

```
Authorization: Bearer <token>
```

### Flujo de autenticación

1. Login con credenciales → retorna JWT
2. Incluir JWT en header `Authorization` para requests subsiguientes
3. Token válido por 24 horas (configurable)

## H2 Console

Acceso a la consola de H2 (solo desarrollo):

```
URL: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:municipiodb
Usuario: sa
Password: (vacío)
```

## Modelo de Datos

### Entidades Principales

- **Vecino**: Usuarios del sistema
- **Empleado**: Personal municipal
- **Comercio**: Locales comerciales
- **Profesional**: Profesionales registrados
- **Reclamo**: Reclamos de vecinos
- **Denuncia**: Denuncias
- **Publicacion**: Noticias/comunicados
- **Sitio**: Ubicaciones geográficas
- **Sector**: Categorías/rubros
- **Desperfecto**: Tipos de desperfectos
- **Imagen**: Almacenamiento de imágenes

## Desarrollo

### Principios aplicados

- **Bajo acoplamiento, alta cohesión**
- **Separación de responsabilidades** (Controller → Service → Repository)
- **DRY** (Don't Repeat Yourself)
- **KISS** (Keep It Simple, Stupid)
- **RESTful API** design

### Estructura de capas

1. **Controller**: Recibe requests HTTP, valida, delega a servicios
2. **Service**: Lógica de negocio, transacciones
3. **Repository**: Acceso a datos (JPA)
4. **Entity**: Modelo de dominio
5. **DTO**: Transferencia de datos

## Testing

```bash
mvn test
```

## Notas

- Passwords hasheados con BCrypt
- Paginación: 10 items por página
- CORS habilitado para todos los orígenes
- Logging habilitado en nivel DEBUG para desarrollo

---

**Autor**: Backend generado automáticamente  
**Versión**: 1.0.0  
**Fecha**: Diciembre 2025
