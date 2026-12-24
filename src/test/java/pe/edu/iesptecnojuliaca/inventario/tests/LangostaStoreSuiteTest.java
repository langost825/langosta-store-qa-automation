package pe.edu.iesptecnojuliaca.inventario.tests;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;
import pe.edu.iesptecnojuliaca.inventario.pages.LoginPage;
import pe.edu.iesptecnojuliaca.inventario.pages.NuevaVentaPage;
import pe.edu.iesptecnojuliaca.inventario.pages.ProductosPage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LangostaStoreSuiteTest {

    private WebDriver driver;
    private LoginPage loginPage;
    private ProductosPage productosPage;
    private NuevaVentaPage nuevaVentaPage;

    @BeforeClass
    public void iniciarNavegador() {
        driver = new EdgeDriver();
        driver.manage().window().maximize();

        loginPage = new LoginPage(driver);
        productosPage = new ProductosPage(driver);
        nuevaVentaPage = new NuevaVentaPage(driver);
    }

    @Test(priority = 1, description = "Login negativo con credenciales erróneas y positivo con credenciales válidas")
    public void testAutenticacionLangostaStore() {
        loginPage.abrir();
        // Caso negativo
        loginPage.iniciarSesion("intruder@gmail.com", "12345");
        Assert.assertTrue(loginPage.esErrorVisible(), "Debe mostrar alerta roja con clave incorrecta");

        // Caso positivo
        loginPage.iniciarSesion("admin@langostastore.pe", "Langosta2026");
        Assert.assertTrue(loginPage.obtenerUrlActual().contains("productos.html"));
    }

    @DataProvider(name = "nuevosEquipos")
    public Object[][] datosEquiposComputo() {
        return new Object[][] {
                {"P005", "Router WiFi 6 TP-Link Archer", "Redes", "329.00", "12"},
                {"P006", "SSD NVMe Kingston 1TB PCIe 4.0", "Computo", "289.00", "15"}
        };
    }

    @Test(priority = 2, dataProvider = "nuevosEquipos", description = "Registro masivo de equipos usando @DataProvider de TestNG")
    public void testRegistroEquiposConDataProvider(String codigo, String nombre, String categoria, String precio, String stock) {
        productosPage.abrir();
        productosPage.registrarEquipo(codigo, nombre, categoria, precio, stock);

        String mensaje = productosPage.esperarYLeerAlerta();
        Assert.assertTrue(mensaje.contains(nombre));
        Assert.assertEquals(productosPage.obtenerStockDeTablaPorCodigo(codigo), stock + " unid.");
    }

    @Test(priority = 3, description = "Flujo E2E de Venta en Soles (PEN) y validación de descuento de stock en almacén")
    public void testVentaYDescuentoStockReal() {
        // 1. Realizamos venta de 2 Laptops P001 (S/ 2499.00 c/u = S/ 4998.00)
        nuevaVentaPage.abrir();
        nuevaVentaPage.realizarVenta("Empresa Altiplano SAC - RUC 20601234567", "P001", 2);

        Assert.assertTrue(nuevaVentaPage.obtenerEstadoBoleta().contains("Boleta Emitida"));
        Assert.assertTrue(nuevaVentaPage.obtenerTotalBoleta().contains("4998.00"));

        // 2. Verificamos en la pantalla de Inventario que el stock bajó de 10 a 8
        productosPage.abrir();
        Assert.assertEquals(productosPage.obtenerStockDeTablaPorCodigo("P001"), "8 unid.");
    }

    @Test(priority = 4, description = "Regla de negocio: Bloqueo de venta cuando supera el stock disponible")
    public void testBloqueoVentaSinStockSuficiente() {
        nuevaVentaPage.abrir();
        // P004 solo tiene 6 unidades
        nuevaVentaPage.realizarVenta("Cliente Prueba Límite", "P004", 50);

        String error = nuevaVentaPage.obtenerErrorVenta();
        Assert.assertTrue(error.contains("Stock insuficiente en Langosta Store"));
    }

    @AfterMethod
    public void capturarEvidencia(ITestResult result) throws IOException {
        Path dir = Path.of("capturas");
        Files.createDirectories(dir);
        String estado = result.isSuccess() ? "PASS" : "FAIL";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Files.copy(src.toPath(), dir.resolve(estado + "_" + result.getName() + "_" + timestamp + ".png"), StandardCopyOption.REPLACE_EXISTING);
    }

    @AfterClass(alwaysRun = true)
    public void cerrarNavegador() {
        if (driver != null) {
            driver.quit();
        }
    }
}
