package pe.edu.iesptecnojuliaca.inventario.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class NuevaVentaPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final String URL = "http://localhost:8080/nueva-venta.html";

    private final By inputCliente = By.id("cliente");
    private final By selectProducto = By.id("selectProducto");
    private final By inputCantidad = By.id("cantidad");
    private final By btnConfirmar = By.id("btnConfirmarVenta");
    private final By textoProcesando = By.id("procesando");
    private final By estadoBoleta = By.id("estadoBoleta");
    private final By totalBoleta = By.id("totalBoleta");
    private final By errorVenta = By.id("errorVenta");

    public NuevaVentaPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void abrir() {
        driver.get(URL);
        // Esperar a que carguen las opciones del select desde la API
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#selectProducto option")));
    }

    public void realizarVenta(String cliente, String codigoProducto, int cantidad) {
        driver.findElement(inputCliente).clear();
        driver.findElement(inputCliente).sendKeys(cliente);
        new Select(driver.findElement(selectProducto)).selectByValue(codigoProducto);

        WebElement campoCant = driver.findElement(inputCantidad);
        campoCant.clear();
        campoCant.sendKeys(String.valueOf(cantidad));

        driver.findElement(btnConfirmar).click();

        // Esperar explícitamente a que desaparezca el mensaje "Validando stock..."
        wait.until(ExpectedConditions.invisibilityOfElementLocated(textoProcesando));
    }

    public String obtenerEstadoBoleta() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(estadoBoleta)).getText();
    }

    public String obtenerTotalBoleta() {
        return driver.findElement(totalBoleta).getText();
    }

    public String obtenerErrorVenta() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorVenta)).getText();
    }
}
