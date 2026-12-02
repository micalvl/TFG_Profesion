package es.unirioja.tfa.gastos.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import es.unirioja.tfa.gastos.DTO.CategoriaDTO;
import es.unirioja.tfa.gastos.DTO.GastoDTO;
import es.unirioja.tfa.gastos.DTO.GestionDTO;
import es.unirioja.tfa.gastos.DTO.IngresoDTO;
import es.unirioja.tfa.gastos.DTO.ResumenUsuarioDTO;
import es.unirioja.tfa.gastos.DTO.UsuarioDTO;
import es.unirioja.tfa.gastos.Model.Categoria;
import es.unirioja.tfa.gastos.Model.Gasto;
import es.unirioja.tfa.gastos.Model.Gestion;
import es.unirioja.tfa.gastos.Model.Ingreso;
import es.unirioja.tfa.gastos.Repository.GastoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tests de integración de las reglas de negocio: servicios + repositorios reales
 * contra una BD H2 en memoria. @Transactional deshace los cambios tras cada test.
 */
@SpringBootTest
@Transactional
class ReglasNegocioTest {

    @Autowired UsuarioService usuarioService;
    @Autowired GestionService gestionService;
    @Autowired CategoriaService categoriaService;
    @Autowired GastoService gastoService;
    @Autowired IngresoService ingresoService;
    @Autowired ResumenService resumenService;
    @Autowired GastoRepository gastoRepository;

    @BeforeEach
    void partirDe1000Euros() {
        usuarioService.usuarioActual().setSaldoInicial(new BigDecimal("1000.00"));
    }

    // ---------- Gastos ----------

    @Test
    @DisplayName("No se puede asignar a un gasto una categoría de OTRA gestión")
    void categoriaDeOtraGestion() {
        Gestion casa = crearGestion("Casa", "300");
        Gestion viaje = crearGestion("Viaje", "200");
        Categoria comidaDeCasa = categoriaService.crear(casa.getId(), new CategoriaDTO("Comida"));

        GastoDTO dto = gasto("Cena", "25.00");
        dto.setCategoriaId(comidaDeCasa.getId());

        assertThatThrownBy(() -> gastoService.crear(viaje.getId(), dto))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("no pertenece a esta gestión");
    }

    @Test
    @DisplayName("No se aceptan gastos de 0 € ni negativos")
    void cantidadNoPositiva() {
        Gestion casa = crearGestion("Casa", "300");

        assertThatThrownBy(() -> gastoService.crear(casa.getId(), gasto("Nada", "0")))
                .isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> gastoService.crear(casa.getId(), gasto("Negativo", "-5")))
                .isInstanceOf(ReglaNegocioException.class);
    }

    // ---------- Reparto del dinero entre gestiones ----------

    @Test
    @DisplayName("Una gestión no puede reservar más dinero del que queda sin asignar")
    void limiteMayorQueDineroLibre() {
        crearGestion("Casa", "700");

        // Quedan 300 € libres: pedir 400 debe fallar
        assertThatThrownBy(() -> crearGestion("Viaje", "400"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("No hay dinero suficiente");

        // Tras un ingreso de 100 € ya hay 400 € libres
        IngresoDTO nomina = new IngresoDTO();
        nomina.setConcepto("Extra");
        nomina.setCantidad(new BigDecimal("100.00"));
        ingresoService.crear(nomina);

        assertThat(crearGestion("Viaje", "400").getId()).isNotNull();
    }

    @Test
    @DisplayName("Al editar una gestión, su propia reserva actual no cuenta como ocupada")
    void editarNoSeBloqueaASiMisma() {
        Gestion casa = crearGestion("Casa", "1000"); // reserva todo el dinero

        GestionDTO dto = GestionDTO.from(casa);
        dto.setAviso(90);

        assertThat(gestionService.actualizar(casa.getId(), dto).getAviso()).isEqualTo(90);
    }

    @Test
    @DisplayName("No puede haber dos gestiones con el mismo nombre (sin distinguir mayúsculas)")
    void nombreGestionRepetido() {
        crearGestion("Casa", "100");

        assertThatThrownBy(() -> crearGestion("casa", "100"))
                .isInstanceOf(ReglaNegocioException.class);
    }

    // ---------- Balance general ----------

    @Test
    @DisplayName("Saldo actual = inicial + ingresos - gastos, y 'sin asignar' descuenta lo reservado")
    void balanceGeneral() {
        Gestion casa = crearGestion("Casa", "300");
        gastoService.crear(casa.getId(), gasto("Compra", "120.00"));

        IngresoDTO ingreso = new IngresoDTO();
        ingreso.setConcepto("Nómina");
        ingreso.setCantidad(new BigDecimal("500.00"));
        ingresoService.crear(ingreso);

        ResumenUsuarioDTO r = resumenService.resumenUsuario(usuarioService.usuarioActual());

        assertThat(r.saldoActual()).isEqualByComparingTo("1380.00"); // 1000 + 500 - 120
        assertThat(r.asignado()).isEqualByComparingTo("180.00");     // 300 - 120 que le quedan a Casa
        assertThat(r.sinAsignar()).isEqualByComparingTo("1200.00");  // 1380 - 180
    }

    // ---------- Ingresos: no se puede quitar dinero ya repartido ----------

    @Test
    @DisplayName("No se puede borrar un ingreso cuyo dinero ya está repartido en gestiones")
    void borrarIngresoRepartido() {
        Ingreso nomina = ingreso("Nómina", "500.00");  // total: 1000 + 500 = 1500
        crearGestion("Casa", "1200");                   // sin asignar: 300

        assertThatThrownBy(() -> ingresoService.eliminar(nomina.getId()))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Reduce antes el límite");
    }

    @Test
    @DisplayName("Sí se puede borrar un ingreso si su dinero sigue sin asignar")
    void borrarIngresoLibre() {
        Ingreso extra = ingreso("Extra", "200.00");     // total 1200
        crearGestion("Casa", "1000");                   // sin asignar: 200

        ingresoService.eliminar(extra.getId());

        assertThat(resumenService.resumenUsuario(usuarioService.usuarioActual()).sinAsignar())
                .isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("Reducir un ingreso solo se permite hasta el dinero sin asignar")
    void reducirIngreso() {
        Ingreso nomina = ingreso("Nómina", "500.00");   // total 1500
        crearGestion("Casa", "1300");                    // sin asignar: 200

        IngresoDTO menos150 = new IngresoDTO();
        menos150.setConcepto("Nómina");
        menos150.setCantidad(new BigDecimal("350.00"));  // quita 150 <= 200: vale
        ingresoService.actualizar(nomina.getId(), menos150);

        IngresoDTO menos300 = new IngresoDTO();
        menos300.setConcepto("Nómina");
        menos300.setCantidad(new BigDecimal("50.00"));   // quitaría otros 300 > 50 libres
        assertThatThrownBy(() -> ingresoService.actualizar(nomina.getId(), menos300))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    @DisplayName("No se puede bajar el saldo inicial por debajo de lo ya repartido")
    void bajarSaldoInicial() {
        crearGestion("Casa", "800");                     // de 1000, sin asignar: 200

        UsuarioDTO dto = UsuarioDTO.from(usuarioService.usuarioActual());
        dto.setSaldoInicial(new BigDecimal("500.00"));   // quitaría 500 > 200

        assertThatThrownBy(() -> usuarioService.actualizar(dto))
                .isInstanceOf(ReglaNegocioException.class);
    }

    // ---------- Borrados ----------

    @Test
    @DisplayName("Borrar una categoría conserva sus gastos, que quedan sin categoría")
    void borrarCategoriaConservaGastos() {
        Gestion casa = crearGestion("Casa", "300");
        Categoria limpieza = categoriaService.crear(casa.getId(), new CategoriaDTO("Limpieza"));
        GastoDTO dto = gasto("Lejía", "3.50");
        dto.setCategoriaId(limpieza.getId());
        Gasto lejia = gastoService.crear(casa.getId(), dto);

        categoriaService.eliminar(casa.getId(), limpieza.getId());

        Gasto recargado = gastoService.obtener(casa.getId(), lejia.getId());
        assertThat(recargado.getCategoria()).isNull();
    }

    @Test
    @DisplayName("Borrar una gestión borra también sus gastos")
    void borrarGestionBorraGastos() {
        Gestion casa = crearGestion("Casa", "300");
        gastoService.crear(casa.getId(), gasto("Compra", "40.00"));

        gestionService.eliminar(casa.getId());

        assertThat(gastoRepository.sumarPorUsuario(usuarioService.usuarioActual().getId()))
                .isEqualByComparingTo("0");
        assertThatThrownBy(() -> gestionService.obtener(casa.getId()))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    // ---------- Utilidades ----------

    private Gestion crearGestion(String nombre, String limite) {
        GestionDTO dto = new GestionDTO();
        dto.setNombre(nombre);
        dto.setLimiteGasto(new BigDecimal(limite));
        dto.setAviso(80);
        return gestionService.crear(dto);
    }

    private Ingreso ingreso(String concepto, String cantidad) {
        IngresoDTO dto = new IngresoDTO();
        dto.setConcepto(concepto);
        dto.setCantidad(new BigDecimal(cantidad));
        return ingresoService.crear(dto);
    }

    private static GastoDTO gasto(String concepto, String cantidad) {
        GastoDTO dto = new GastoDTO();
        dto.setFecha(LocalDate.now());
        dto.setConcepto(concepto);
        dto.setCantidad(new BigDecimal(cantidad));
        return dto;
    }
}
