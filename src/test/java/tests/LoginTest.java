package tests;

import base.BaseTest;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class LoginTest extends BaseTest {

    private WebDriverWait uiWait() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    private WebElement findFirstVisible(By... locators) {
        for (By by : locators) {
            try {
                return uiWait().until(ExpectedConditions.visibilityOfElementLocated(by));
            } catch (TimeoutException ignored) {}
        }
        throw new NoSuchElementException("Không tìm thấy phần tử với các locator đã thử.");
    }

    private WebElement phoneField() {
        return findFirstVisible(
            By.cssSelector("input[placeholder*='Số điện thoại']"),
            By.cssSelector("input[type='tel']"),
            By.id("phone"),
            By.cssSelector("input[id*='phone']"),
            By.name("username") // fallback nếu site có name
        );
    }

    private WebElement passwordField() {
        return findFirstVisible(
            By.cssSelector("input[placeholder*='Mật khẩu']"),
            By.cssSelector("input[type='password']"),
            By.id("password"),
            By.name("password")
        );
    }

    private WebElement loginButton() {
        return findFirstVisible(
            By.cssSelector("button[type='submit']"),
            By.xpath("//button[contains(.,'Đăng nhập')]")
        );
    }

    // TC01 – Đăng nhập hợp lệ
    @Test(priority = 1)
    public void loginWithValidAccount() {
        phoneField().clear();
        phoneField().sendKeys("0795568318"); // Điền tài khoản hợp lệ thực tế

        passwordField().clear();
        passwordField().sendKeys("password123"); // Điền mật khẩu hợp lệ thực tế

        uiWait().until(ExpectedConditions.elementToBeClickable(loginButton())).click();

        uiWait().until(ExpectedConditions.urlContains("dashboard"));
        Assert.assertTrue(driver.getCurrentUrl().contains("dashboard"), "Đăng nhập không thành công!");
    }

    // TC02 – Sai mật khẩu
    @Test(priority = 2)
    public void loginWithInvalidPassword() {
        driver.navigate().refresh();

        phoneField().clear();
        phoneField().sendKeys("0795568318");

        passwordField().clear();
        passwordField().sendKeys("saimatkhau");

        uiWait().until(ExpectedConditions.elementToBeClickable(loginButton())).click();

        WebElement error = findFirstVisible(
            By.xpath("//*[contains(text(),'Sai thông tin đăng nhập')]"),
            By.xpath("//*[contains(text(),'không đúng')]"),
            By.cssSelector(".error, .text-danger, .invalid")
        );
        String msg = error.getText().toLowerCase();
        Assert.assertTrue(msg.contains("sai") || msg.contains("không đúng"),
                "Không hiển thị thông báo lỗi!");
    }

    // TC03 – Bỏ trống dữ liệu
    @Test(priority = 3)
    public void loginWithEmptyData() {
        driver.navigate().refresh();

        uiWait().until(ExpectedConditions.elementToBeClickable(loginButton())).click();

        WebElement validation = findFirstVisible(
            By.xpath("//*[contains(text(),'Vui lòng nhập')]"),
            By.cssSelector(".validation, .text-danger")
        );
        Assert.assertTrue(validation.getText().toLowerCase().contains("vui lòng nhập"),
                "Không hiển thị validate!");
    }
}
