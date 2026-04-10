# ECI-SportLife

### Parte Teorica
1.  Matriz de trazabilidad

| ID   | Funcionalidad                        | Módulo   | Prioridad | Depende de               | Bloquea a                          |
|------|--------------------------------------|----------|-----------|--------------------------|-------------------------------------|
| F-01 | Registro de usuario                  | Usuarios | Crítica   | —                        | F-02, F-04, F-05, F-06, F-07, F-08 |
| F-02 | Autenticación (login)                | Usuarios | Crítica   | F-01                     | F-04, F-05, F-06, F-07, F-08       |
| F-03 | Listar productos (con filtros)       | Productos| Crítica   | —                        | F-04, F-05                          |
| F-04 | Ver detalle de producto              | Productos| Alta      | F-03                     | F-05                                |
| F-05 | Agregar producto al carrito          | Carrito  | Crítica   | F-02, F-03, F-04         | F-06, F-07                          |
| F-06 | Ver resumen del carrito              | Carrito  | Alta      | F-05                     | F-07                                |
| F-07 | Iniciar proceso de pago              | Pagos    | Crítica   | F-05, F-06               | F-08                                |
| F-08 | Confirmar / rechazar pago            | Pagos    | Crítica   | F-07                     | —                                   |
| F-09 | Actualizar cantidad en carrito       | Carrito  | Media     | F-05                     | F-06                                |
| F-10 | Eliminar producto del carrito        | Carrito  | Media     | F-05                     | F-06                                |
| F-11 | Reintentar pago rechazado            | Pagos    | Alta      | F-08                     | —                                   |
| F-12 | Crear / gestionar productos (admin)  | Admin    | Baja      | F-02                     | F-03, F-04                          |

2. Especificación de funcionalidades REST

[punto2.md](docs/punto2.md)

3. Diagrama Componentes General

![img.png](docs/images/general.png)

4. Diagrama de componentes especifico

![img.png](docs/images/especifico.png)

5. Diagrama de clases

![img.png](docs/images/clases.png)

6. Diagramas 

### Relacional

![img.png](docs/images/relacional.png)

### No relacional
7.  Seguridad en SportLife

## Tipo de seguridad recomendado

**JWT (JSON Web Tokens) + Spring Security + BCrypt + HTTPS/TLS**

| Capa | Mecanismo | Propósito |
|---|---|---|
| Autenticación | JWT Bearer Token | Identificar al usuario en cada request sin sesión en servidor |
| Autorización | Spring Security + Roles | Controlar qué endpoints puede acceder cada rol |
| Contraseñas | BCrypt (factor 12) | Hashear contraseñas de forma segura y resistente a brute-force |
| Transporte | TLS 1.2/1.3 | Cifrar comunicación entre cliente y servidor |
| API Keys | Header `X-API-Key` | Para integraciones internas entre microservicios |

## Ventajas de seguridad

- **Sin estado (stateless):** el servidor no almacena sesiones; el token JWT lleva la información del usuario, mejorando escalabilidad
- **Firma digital:** los tokens JWT están firmados con clave secreta (HS256), lo que impide su manipulación
- **Expiración configurable:** los tokens expiran reduciendo la ventana de ataque en caso de robo
- **Separación de roles:** Spring Security intercepta cada request antes de llegar al controlador, aplicando reglas de autorización de forma centralizada
- **BCrypt:** resistente a ataques de rainbow table y brute-force por su factor de trabajo ajustable

---

8.  Roles y permisos

## Roles identificados

| Rol | Descripción |
|---|---|
| `ANONYMOUS` | Usuario no autenticado |
| `USER` | Comprador registrado y autenticado |
| `ADMIN` | Administrador del catálogo y sistema |

## Matriz de permisos

| Funcionalidad | ANONYMOUS | USER | ADMIN |
|---|---|---|---|
| F-01 Registro | ✅ | — | — |
| F-02 Login | ✅ | — | — |
| F-03 Listar productos | ✅ | ✅ | ✅ |
| F-04 Ver detalle de producto | ✅ | ✅ | ✅ |
| F-05 Agregar al carrito | ❌ | ✅ | ❌ |
| F-06 Ver carrito | ❌ | ✅ | ❌ |
| F-07 Iniciar pago | ❌ | ✅ | ❌ |
| F-08 Confirmar/rechazar pago | ❌ | ✅ | ❌ |
| F-09 Actualizar cantidad carrito | ❌ | ✅ | ❌ |
| F-10 Eliminar del carrito | ❌ | ✅ | ❌ |
| F-11 Reintentar pago | ❌ | ✅ | ❌ |
| F-12 Gestionar productos (admin) | ❌ | ❌ | ✅ |

> La anotación `@PreAuthorize("hasRole('ADMIN')")` en Spring Security protege los endpoints de administración.

---

# Punto 9 — TLS/SSL en una API REST

## ¿Cómo se implementa?

En Spring Boot se configura en `application.properties`:

```properties
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=${SSL_KEYSTORE_PASSWORD}
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=sportlife
server.port=8443
```

En producción (Azure / AWS) se termina TLS en el balanceador de carga o API Gateway, y el tráfico interno viaja por red privada cifrada.

## Ventajas para SportLife

| Ventaja | Descripción |
|---|---|
| **Confidencialidad** | Los datos del usuario (contraseñas, tarjetas) viajan cifrados; un interceptor solo ve texto cifrado |
| **Integridad** | Garantiza que los datos no fueron modificados en tránsito (man-in-the-middle) |
| **Autenticidad** | El certificado SSL prueba que el servidor es legítimo (evita phishing) |
| **Confianza del usuario** | El candado HTTPS en el navegador genera confianza para realizar compras |
| **Cumplimiento normativo** | Requerido por PCI DSS para cualquier aplicación que maneje datos de tarjetas |

---

# Punto 10 — CORS en una API REST

## ¿Por qué es importante?

CORS (Cross-Origin Resource Sharing) es un mecanismo de seguridad del navegador que bloquea por defecto las peticiones HTTP hacia un dominio distinto al que sirvió el frontend.

## Problema sin CORS

Si el frontend de SportLife corre en `https://sportlife.co` y la API en `https://api.sportlife.co`, el navegador bloquea las peticiones por política de same-origin. Sin configurar CORS correctamente, la aplicación no funciona en el navegador.

## Implementación en Spring Boot

```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins(
                "https://sportlife.co",
                "https://www.sportlife.co"
            )
            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
            .allowedHeaders("Authorization", "Content-Type")
            .allowCredentials(true)
            .maxAge(3600);
    }
}
```

## Beneficios de usar CORS correctamente

| Beneficio | Descripción |
|---|---|
| **Seguridad** | Solo los orígenes autorizados pueden consumir la API; se bloquean peticiones de dominios maliciosos |
| **Control granular** | Se puede permitir solo los métodos HTTP necesarios por endpoint |
| **Prevención de CSRF** | Combinado con tokens CSRF, mitiga ataques de falsificación de solicitudes entre sitios |
| **Separación frontend/backend** | Permite desplegar el frontend y la API en dominios distintos sin problemas |
| **Headers preflight** | El navegador envía un `OPTIONS` previo; el servidor puede responder con políticas de caché (`maxAge`) reduciendo overhead |

