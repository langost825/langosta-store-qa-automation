package pe.edu.iesptecnojuliaca.inventario.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.iesptecnojuliaca.inventario.service.InventarioService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class VentaApiController {

    private final InventarioService inventarioService;

    public VentaApiController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @GetMapping("/productos")
    public ResponseEntity<List<Map<String, Object>>> obtenerProductos() {
        return ResponseEntity.ok(inventarioService.listarProductos());
    }

    @PostMapping("/productos")
    public ResponseEntity<?> crearProducto(@RequestBody Map<String, Object> body) {
        try {
            String codigo = body.get("codigo").toString();
            String nombre = body.get("nombre").toString();
            String categoria = body.get("categoria").toString();
            double precio = Double.parseDouble(body.get("precio").toString());
            int stock = Integer.parseInt(body.get("stock").toString());

            Map<String, Object> creado = inventarioService.registrarProducto(codigo, nombre, categoria, precio, stock);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/ventas")
    public ResponseEntity<List<Map<String, Object>>> obtenerVentas() {
        return ResponseEntity.ok(inventarioService.listarVentas());
    }

    @PostMapping("/ventas")
    public ResponseEntity<?> registrarVenta(@RequestBody Map<String, Object> body) {
        try {
            String cliente = body.get("cliente").toString();
            String codigoProducto = body.get("codigoProducto").toString();
            int cantidad = Integer.parseInt(body.get("cantidad").toString());

            Map<String, Object> venta = inventarioService.procesarVenta(cliente, codigoProducto, cantidad);
            return ResponseEntity.status(HttpStatus.CREATED).body(venta);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    @PutMapping("/productos/{codigo}")
    public ResponseEntity<?> actualizarProducto(@PathVariable String codigo, @RequestBody Map<String, Object> body) {
        try {
            Map<String, Object> actualizado = inventarioService.actualizarProductoCompleto(
                    codigo,
                    body.get("nombre").toString(),
                    body.get("categoria").toString(),
                    Double.parseDouble(body.get("precio").toString()),
                    Integer.parseInt(body.get("stock").toString())
            );
            return ResponseEntity.ok(actualizado);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/productos/{codigo}")
    public ResponseEntity<?> actualizarPrecio(@PathVariable String codigo, @RequestBody Map<String, Object> body) {
        try {
            double nuevoPrecio = Double.parseDouble(body.get("precio").toString());
            return ResponseEntity.ok(inventarioService.actualizarPrecioParcial(codigo, nuevoPrecio));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/productos/{codigo}")
    public ResponseEntity<?> eliminarProducto(@PathVariable String codigo) {
        if (inventarioService.eliminarProducto(codigo)) {
            return ResponseEntity.ok(Map.of("mensaje", "Producto eliminado correctamente"));
        }
        return ResponseEntity.notFound().build();
    }

}
