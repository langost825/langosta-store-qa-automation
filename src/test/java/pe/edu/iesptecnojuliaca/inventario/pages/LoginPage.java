package pe.edu.iesptecnojuliaca.inventario.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {

    private final WebDriver driver;
    private static final String URL = "http://localhost:8080/login.html";

    private final By inputUsuario = By.id("usuario");
    private final By inputClave = By.id("clave");
    private final By btnIngresar = By.id("btnIngresar");
    private final By mensajeError = By.id("mensajeError");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void abrir() {
        driver.get(URL);
    }

    public void iniciarSesion(String correo, String clave) {
        driver.findElement(inputUsuario).clear();
        driver.findElement(inputUsuario).sendKeys(correo);
        driver.findElement(inputClave).clear();
        driver.findElement(inputClave).sendKeys(clave);
        driver.findElement(btnIngresar).click();
    }

    public boolean esErrorVisible() {
        return driver.findElement(mensajeError).isDisplayed();
    }

    public String obtenerUrlActual() {
        return driver.getCurrentUrl();
    }
}
