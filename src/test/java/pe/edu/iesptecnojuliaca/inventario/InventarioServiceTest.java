package pe.edu.iesptecnojuliaca.inventario;

import org.junit.jupiter.api.Test;
import pe.edu.iesptecnojuliaca.inventario.service.InventarioService;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class InventarioServiceTest {

    @Test
    public void testCalculoDesgloseIgvPeru() {
        // Arrange: Precio en Perú S/ 1180.00 (IGV 18% incluido)
        InventarioService servicio = new InventarioService();
        double total = servicio.calcularTotalVenta(590.00, 2); // 1180.00

        // Act
        double baseImponible = servicio.calcularBaseImponible(total);
        double igv = servicio.calcularIgvDesglosado(total);

        // Assert
        assertEquals(1180.00, total);
        assertEquals(1000.00, baseImponible, "La base imponible debe ser S/ 1000.00");
        assertEquals(180.00, igv, "El IGV (18%) debe ser S/ 180.00");
    }

    @Test
    public void testProcesarVentaDescuentaStock() {
        InventarioService servicio = new InventarioService();
        // P001 empieza con stock 10
        Map<String, Object> boleta = servicio.procesarVenta("Carlos Mamani", "P001", 3);

        assertEquals("B001-1001", boleta.get("idVenta"));
        assertEquals(7, boleta.get("stockRestante"));
    }

    @Test
    public void testBloquearVentaSiSuperaStock() {
        InventarioService servicio = new InventarioService();
        // P004 tiene solo 6 unidades en stock
        Exception ex = assertThrows(IllegalStateException.class, () -> {
            servicio.procesarVenta("Ana Quispe", "P004", 20);
        });
        assertTrue(ex.getMessage().contains("Stock insuficiente"));
    }
}
