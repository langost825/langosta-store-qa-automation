package pe.edu.iesptecnojuliaca.inventario.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class InventarioService {

    private final List<Map<String, Object>> productos = new ArrayList<>();
    private final List<Map<String, Object>> ventas = new ArrayList<>();

    public InventarioService() {
        // Precios reales en Soles (PEN - IGV 18% incluido según normativa peruana)
        registrarProducto("P001", "Laptop Lenovo IdeaPad Slim 3 Core i5", "Computo", 2499.00, 10);
        registrarProducto("P002", "Mouse Inalámbrico Logitech G305", "Accesorios", 159.00, 25);
        registrarProducto("P003", "Teclado Mecánico Redragon Kumara", "Accesorios", 189.00, 8);
        registrarProducto("P004", "Monitor Gamer LG UltraGear 24'' 144Hz", "Monitores", 699.00, 6);
    }

    public List<Map<String, Object>> listarProductos() {
        return productos;
    }

    public Map<String, Object> registrarProducto(String codigo, String nombre, String categoria, double precio, int stock) {
        if (precio <= 0 || stock <= 0) {
            throw new IllegalArgumentException("El precio en soles y el stock deben ser mayores a cero");
        }
        Map<String, Object> prod = new LinkedHashMap<>();
        prod.put("codigo", codigo);
        prod.put("nombre", nombre);
        prod.put("categoria", categoria);
        prod.put("precio", precio);
        prod.put("stock", stock);
        productos.add(prod);
        return prod;
    }

    // Lógica de precios Perú: El precio de venta ya incluye IGV (18%)
    public double calcularTotalVenta(double precioUnitarioIgvIncluido, int cantidad) {
        if (precioUnitarioIgvIncluido <= 0 || cantidad <= 0) {
            return 0.0;
        }
        return Math.round((precioUnitarioIgvIncluido * cantidad) * 100.0) / 100.0;
    }

    public double calcularBaseImponible(double totalConIgv) {
        if (totalConIgv <= 0) {
            return 0.0;
        }
        return Math.round((totalConIgv / 1.18) * 100.0) / 100.0;
    }

    public double calcularIgvDesglosado(double totalConIgv) {
        double base = calcularBaseImponible(totalConIgv);
        return Math.round((totalConIgv - base) * 100.0) / 100.0;
    }

    public Map<String, Object> procesarVenta(String cliente, String codigoProducto, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a vender debe ser mayor a 0");
        }

        for (Map<String, Object> prod : productos) {
            if (prod.get("codigo").equals(codigoProducto)) {
                int stockActual = (int) prod.get("stock");
                if (cantidad > stockActual) {
                    throw new IllegalStateException("Stock insuficiente en Langosta Store. Disponible: " + stockActual);
                }

                double precioUnitario = ((Number) prod.get("precio")).doubleValue();
                double totalPagar = calcularTotalVenta(precioUnitario, cantidad);
                double subtotalSinIgv = calcularBaseImponible(totalPagar);
                double igv = calcularIgvDesglosado(totalPagar);

                // Descontar stock automáticamente
                prod.put("stock", stockActual - cantidad);

                Map<String, Object> venta = new LinkedHashMap<>();
                venta.put("idVenta", "B001-" + (ventas.size() + 1001));
                venta.put("cliente", cliente);
                venta.put("producto", prod.get("nombre"));
                venta.put("cantidad", cantidad);
                venta.put("subtotal", subtotalSinIgv);
                venta.put("igv", igv);
                venta.put("totalPagar", totalPagar);
                venta.put("moneda", "PEN");
                venta.put("stockRestante", stockActual - cantidad);
                ventas.add(venta);
                return venta;
            }
        }
        throw new IllegalArgumentException("Equipo no encontrado con código: " + codigoProducto);
    }
    public Map<String, Object> actualizarProductoCompleto(String codigo, String nombre, String categoria, double precio, int stock) {
        for (Map<String, Object> prod : productos) {
            if (prod.get("codigo").equals(codigo)) {
                prod.put("nombre", nombre);
                prod.put("categoria", categoria);
                prod.put("precio", precio);
                prod.put("stock", stock);
                return prod;
            }
        }
        throw new IllegalArgumentException("Producto no encontrado: " + codigo);
    }

    public Map<String, Object> actualizarPrecioParcial(String codigo, double nuevoPrecio) {
        for (Map<String, Object> prod : productos) {
            if (prod.get("codigo").equals(codigo)) {
                prod.put("precio", nuevoPrecio);
                return prod;
            }
        }
        throw new IllegalArgumentException("Producto no encontrado: " + codigo);
    }

    public boolean eliminarProducto(String codigo) {
        return productos.removeIf(prod -> prod.get("codigo").equals(codigo));
    }

    public List<Map<String, Object>> listarVentas() {
        return ventas;
    }

}
