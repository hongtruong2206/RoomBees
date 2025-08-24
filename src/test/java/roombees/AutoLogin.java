package roombees;

import common.Constant;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class AutoLogin {

    public static WebDriver loginToRoombees() throws Exception {
        // Cấu hình thiết bị giả lập iPhone
        Map<String, String> mobileEmulation = new HashMap<>();
        mobileEmulation.put("deviceName", Constant.MOBILE_DEVICE_NAME);

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("mobileEmulation", mobileEmulation);

        WebDriverManager.chromedriver().setup(); // setup chromedriver
        WebDriver driver = new ChromeDriver(options);

        Constant.WEBDRIVER = driver; // Gán vào biến toàn cục nếu cần

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(Constant.TIMEOUT));
        driver.get(Constant.BASE_URL + "/login");

        // Bước 1: Nhấn Login
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(), 'Login')]"))).click();

        // Bước 2: Nhấn tab Email
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(), 'Email')]"))).click();

        // Bước 3: Nhập email
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Enter your email address']")
        ));
        emailInput.sendKeys(Constant.EMAIL);

        // Bước 4: Nhấn Send Code
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'Send code')]"))).click();

        // Bước 5: Đợi backend gửi OTP
        Thread.sleep(10000);

        // Bước 6: Nhấn Enter Code
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Enter Code']"))).click();

        // Bước 7: Lấy OTP từ mail.tm
        OTP.MailAccount account = OTP.loginMailTm(Constant.EMAIL, Constant.PASSWORD);
        String code = OTP.getVerificationCode(account, 30);

        if (code == null || code.isEmpty()) {
            throw new RuntimeException("Không lấy được mã OTP.");
        }
        System.out.println("Mã OTP: " + code);

        // Bước 8: Nhập mã OTP
        WebElement codeInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='123 456']")
        ));
        codeInput.sendKeys(code);

        // Bước 9: Submit
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Submit']"))).click();

        // Bước 10: Kiểm tra login thành công
        wait.until(ExpectedConditions.urlContains("/app"));
        System.out.println("Đăng nhập thành công: " + driver.getCurrentUrl());

        return driver;
    }
}
