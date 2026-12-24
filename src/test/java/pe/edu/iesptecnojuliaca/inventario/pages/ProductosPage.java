package pe.edu.iesptecnojuliaca.inventario.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ProductosPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final String URL = "http://localhost:8080/productos.html";

    private final By inputCodigo = By.id("codigo");
    private final By inputNombre = By.id("nombre");
    private final By selectCategoria = By.id("categoria");
    private final By inputPrecio = By.id("precio");
    private final By inputStock = By.id("stock");
    private final By btnGuardar = By.id("btnGuardarProducto");
    private final By alertaProducto = By.id("alertaProducto");

    public ProductosPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void abrir() {
        driver.get(URL);
    }

    public void registrarEquipo(String codigo, String nombre, String categoria, String precio, String stock) {
        driver.findElement(inputCodigo).sendKeys(codigo);
        driver.findElement(inputNombre).sendKeys(nombre);
        new Select(driver.findElement(selectCategoria)).selectByValue(categoria);
        driver.findElement(inputPrecio).sendKeys(precio);
        driver.findElement(inputStock).sendKeys(stock);
        driver.findElement(btnGuardar).click();
    }

    public String esperarYLeerAlerta() {
        WebElement alerta = wait.until(ExpectedConditions.visibilityOfElementLocated(alertaProducto));
        return alerta.getText();
    }

    public String obtenerStockDeTablaPorCodigo(String codigoProducto) {
        // XPath dinámico para leer la celda de stock de una fila específica
        By celdaStock = By.xpath("//tr[@data-codigo='" + codigoProducto + "']/td[@class='celda-stock']");
        WebElement celda = wait.until(ExpectedConditions.visibilityOfElementLocated(celdaStock));
        return celda.getText();
    }
}
