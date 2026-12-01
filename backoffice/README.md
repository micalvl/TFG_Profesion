# Gestión de ingresos y gastos

Aplicación web para repartir el dinero en **gestiones** (módulos independientes como "Casa" u "Ocio"). Cada gestión tiene un límite de gasto y un porcentaje de aviso.

TFA de *Profesión de Ingeniero Informático*, Universidad de La Rioja.

## Tecnologías

- Java 21 y Spring Boot 4.1 (Spring Web MVC, Spring Data JPA, Bean Validation)
- Thymeleaf para generar el HTML en el servidor, con HTML5 y CSS sin JavaScript
- MySQL 8, con H2 en memoria solo para los tests
- JUnit 5, AssertJ y MockMvc

## Cómo ejecutarlo

1. Hace falta un MySQL en `localhost:3306` con usuario y contraseña `gastos`/`gastos`. La base de datos se crea sola.
   Con Docker basta con:
   ```bash
   docker compose up -d
   ```
   Si queréis usar otro MySQL, cambiad los datos de conexión en `application.properties` o con las variables `DB_URL`, `DB_USER` y `DB_PASSWORD`.
2. Arrancad la aplicación:
   ```bash
   ./mvnw spring-boot:run      # o: mvn spring-boot:run
   ```
   También se puede ejecutar `GestionGastosApplication` desde el IDE.
3. Abrid <http://localhost:8080>.

Las tablas las crea Hibernate a partir de las entidades (`ddl-auto=update`). La primera vez que arranca la aplicación se crea también un usuario por defecto.

## Tests

```bash
mvn test
```

Los tests usan H2 en memoria, así que no necesitan MySQL. Hay 19 tests repartidos en tres clases:

| Clase | Qué comprueba |
|---|---|
| `CalculoResumenTest` | Cálculo del porcentaje, del restante y de los estados NORMAL, AVISO y SUPERADO, incluido el caso límite del redondeo (79,96 % no avisa al 80 %) |
| `ReglasNegocioTest` | Una categoría de otra gestión no se acepta; no se aceptan cantidades de 0 € ni negativas; una gestión no puede reservar más que el dinero sin asignar; no se repiten nombres; el balance general; qué pasa con los gastos al borrar categorías y gestiones |
| `PaginasTest` | Todas las páginas cargan; una gestión inexistente da 404; un gasto que pasa el umbral muestra el aviso; los formularios inválidos vuelven con sus errores |

## Arquitectura

La aplicación está organizada en capas:

```
Navegador ──HTML──▶ controlador ──DTO──▶ servicio ──▶ repositorio ──JPA──▶ MySQL
                    (Thymeleaf)          (reglas)     (Spring Data)
```

| Paquete | Contenido |
|---|---|
| `modelo` | Las entidades `Usuario`, `Gestion`, `Categoria`, `Gasto` e `Ingreso`. Las dos últimas heredan de `Movimiento`, que es abstracta y usa `@MappedSuperclass`, así que no tiene tabla propia |
| `repositorio` | Una interfaz de Spring Data por entidad, con las consultas de suma |
| `servicio` | Las reglas de negocio y los cálculos (`ResumenService`) |
| `dto` | Los datos de los formularios (`GestionDTO`, `GastoDTO`…) y de los resúmenes (`ResumenGestionDTO`, `ResumenUsuarioDTO`) |
| `controlador` | Los controladores MVC, que devuelven vistas Thymeleaf |
| `config` | El formato de importes en español y los datos iniciales |

### Modelo de datos

- Un **Usuario** tiene un saldo inicial, sus **Ingresos** y sus **Gestiones**.
- Una **Gestión** tiene límite de gasto, porcentaje de aviso, sus **Categorías** y sus **Gastos**.
- Un **Gasto** puede tener una categoría o ninguna, pero si la tiene debe ser de su misma gestión.

### Cómo se calcula el dinero

Los saldos no se guardan en la base de datos. Se calculan siempre a partir de los movimientos, para que nunca queden datos desincronizados.

```
saldo actual  = saldo inicial + Σ ingresos − Σ gastos
reservado     = Σ por gestión de max(0, límite − gastado)
sin asignar   = saldo actual − reservado
```

- Al crear una gestión o editar su límite, lo que reserva no puede superar el dinero **sin asignar**.
- Una gestión pasa a **AVISO** cuando `gastado ≥ límite × aviso %`, y a **SUPERADO** cuando `gastado ≥ límite`.

## Trabajo futuro

- Registro y login con Spring Security. Solo habría que cambiar `UsuarioService.usuarioActual()`.
- Lectura de tickets con una API de OCR (Veryfi, Tabscanner o Mindee). El campo `Gasto.imagen` ya está reservado para la ruta de la foto.
