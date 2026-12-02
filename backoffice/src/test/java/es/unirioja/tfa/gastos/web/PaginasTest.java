package es.unirioja.tfa.gastos.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import es.unirioja.tfa.gastos.DTO.GestionDTO;
import es.unirioja.tfa.gastos.Model.Gestion;
import es.unirioja.tfa.gastos.Service.GestionService;
import es.unirioja.tfa.gastos.Service.UsuarioService;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tests de la capa web: las páginas se generan sin errores y el flujo
 * "añadir gasto -> aviso" funciona de principio a fin.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PaginasTest {

    @Autowired MockMvc mvc;
    @Autowired UsuarioService usuarioService;
    @Autowired GestionService gestionService;

    private Gestion casa;

    @BeforeEach
    void preparar() {
        usuarioService.usuarioActual().setSaldoInicial(new BigDecimal("1000.00"));
        GestionDTO dto = new GestionDTO();
        dto.setNombre("Casa");
        dto.setLimiteGasto(new BigDecimal("100.00"));
        dto.setAviso(80);
        casa = gestionService.crear(dto);
    }

    @Test
    @DisplayName("Todas las páginas principales se cargan correctamente")
    void paginasCargan() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Casa")))
                .andExpect(content().string(containsString("1.000,00 €")));
        mvc.perform(get("/gestiones/" + casa.getId())).andExpect(status().isOk());
        mvc.perform(get("/gestiones/nueva")).andExpect(status().isOk());
        mvc.perform(get("/gestiones/" + casa.getId() + "/editar")).andExpect(status().isOk());
        mvc.perform(get("/gestiones/" + casa.getId() + "/eliminar")).andExpect(status().isOk());
        mvc.perform(get("/gestiones/" + casa.getId() + "/gastos/nuevo")).andExpect(status().isOk());
        mvc.perform(get("/ingresos")).andExpect(status().isOk());
        mvc.perform(get("/ingresos/nuevo")).andExpect(status().isOk());
        mvc.perform(get("/cuenta")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Una gestión inexistente devuelve 404")
    void gestionInexistente() throws Exception {
        mvc.perform(get("/gestiones/999999")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Al añadir un gasto que supera el umbral, se redirige con un aviso")
    void gastoQueDisparaAviso() throws Exception {
        mvc.perform(post("/gestiones/" + casa.getId() + "/gastos")
                        .param("fecha", "2026-11-06")
                        .param("concepto", "Compra grande")
                        .param("cantidad", "85.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/gestiones/" + casa.getId()))
                .andExpect(flash().attribute("aviso", containsString("85")));

        mvc.perform(get("/gestiones/" + casa.getId()))
                .andExpect(content().string(containsString("Compra grande")))
                .andExpect(content().string(containsString("85,00 €")));
    }

    @Test
    @DisplayName("Un formulario de gasto inválido vuelve a mostrarse con errores")
    void gastoInvalido() throws Exception {
        mvc.perform(post("/gestiones/" + casa.getId() + "/gastos")
                        .param("fecha", "2026-11-06")
                        .param("concepto", "")
                        .param("cantidad", "-3"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("gasto", "concepto", "cantidad"))
                .andExpect(content().string(containsString("La cantidad debe ser mayor que 0")));
    }

    @Test
    @DisplayName("Crear una gestión que supera el dinero libre muestra el error en el formulario")
    void gestionSinDineroSuficiente() throws Exception {
        mvc.perform(post("/gestiones")
                        .param("nombre", "Viaje")
                        .param("limiteGasto", "5000")
                        .param("aviso", "80"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No hay dinero suficiente")));
    }
}
