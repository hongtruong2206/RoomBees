package testcases;

import common.Constant;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;
import roombees.OTP;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoginTest {

    @BeforeMethod
    public void setup() {
        System.out.println("Pre-condition: Khởi tạo trình duyệt với chế độ giả lập mobile");

        Map<String, String> mobileEmulation = new HashMap<>();
        mobileEmulation.put("deviceName", Constant.MOBILE_DEVICE_NAME);

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("mobileEmulation", mobileEmulation);

        Constant.WEBDRIVER = new ChromeDriver(options);
        Constant.WEBDRIVER.manage().window().maximize();
    }

    @AfterMethod
    public void teardown() {
        System.out.println("Post-condition: Đóng trình duyệt");
        if (Constant.WEBDRIVER != null) {
            Constant.WEBDRIVER.quit();
        }
    }

    @Test(description = "TC01 - Người dùng có thể truy cập màn hình đăng nhập từ màn hình chính")
    public void TC01_LoginButtonNavigatesToLoginPage() throws InterruptedException {
        Constant.WEBDRIVER.get(Constant.BASE_URL);
        Thread.sleep(2000);

        // Nhấn nút Login
        Constant.WEBDRIVER.findElement(By.xpath("//button[contains(text(), 'Login')]")).click();
        Thread.sleep(2000);

        // Kiểm tra URL có chứa /login không
        String currentUrl = Constant.WEBDRIVER.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/login"),
                "Không chuyển tới trang login. URL hiện tại: " + currentUrl);
        System.out.println("Chuyển đúng đến trang Login: " + currentUrl);
    }

    @Test
    public void TC02_CountryDropdownDisplaysList() throws InterruptedException {
        System.out.println("TC02 - Hiển thị danh sách mã vùng khi nhấn vào dropdown cờ quốc gia");

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));

        // Step 1: Vào trang chính
        Constant.WEBDRIVER.get(Constant.BASE_URL);
        Thread.sleep(2000);

        // Step 2: Nhấn nút Login
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Login')]")));
        loginBtn.click();
        Thread.sleep(2000);

        // Step 3: Nhấn vào dropdown cờ quốc gia
        WebElement dropdownFlag = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div.flex.items-center.gap-2")));
        dropdownFlag.click();
        Thread.sleep(1000);

        // Step 4: Lấy danh sách quốc gia
        List<WebElement> countryList = Constant.WEBDRIVER.findElements(
                By.cssSelector("div[role='presentation'] div[role='option']")
        );

        // Step 5: Kiểm tra danh sách hiển thị
        Assert.assertFalse(countryList.isEmpty(), "Không hiển thị danh sách mã vùng");
        System.out.println("Hiển thị danh sách mã vùng: " + countryList.size() + " quốc gia");

        // Optional: In ra 5 quốc gia đầu tiên
        countryList.stream().limit(5).forEach(e ->
                System.out.println(" - " + e.getText())
        );
    }
    @Test
    public void TC03_UserCanSelectValidCountryCode() throws InterruptedException {
        System.out.println("TC03 - Người dùng có thể chọn mã quốc gia hợp lệ từ danh sách mã vùng các nước");

        Constant.WEBDRIVER.get(Constant.BASE_URL);
        Thread.sleep(1000);

        Constant.WEBDRIVER.findElement(By.xpath("//button[contains(text(), 'Login')]")).click();
        Thread.sleep(1000);

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[role='combobox']")));
        dropdown.click();
        Thread.sleep(1000);

        WebElement algeriaOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@role='option' and contains(.,'+213')]")));
        algeriaOption.click();
        Thread.sleep(1000);

        WebElement selectedCountry = Constant.WEBDRIVER.findElement(
                By.cssSelector("div.flex.items-center.gap-2"));
        String selectedText = selectedCountry.getText().trim();

        System.out.println("=> Đã chọn: " + selectedText);
        Assert.assertTrue(selectedText.contains("\uD83C\uDDE9\uD83C\uDDFF"), "Không hiển thị mã quốc gia DZ");
        System.out.println("Đã chọn đúng quốc gia Algeria (DZ)");
    }

    @Test
    public void TC04_UserCanEnterPhoneAndClickSendOTP() throws InterruptedException {
        System.out.println("TC10 - Người dùng có thể nhập số điện thoại và nhấn nút 'Send OTP' để tiếp tục");

        // Truy cập trang chủ
        Constant.WEBDRIVER.get(Constant.BASE_URL);
        Thread.sleep(1000);

        // Nhấn nút Login
        Constant.WEBDRIVER.findElement(By.xpath("//button[contains(text(), 'Login')]")).click();
        Thread.sleep(1000);
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));

        // Chọn mã vùng Việt Nam (+84)
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[role='combobox']")));
        dropdown.click();
        Thread.sleep(500);
        WebElement vietnamOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@role='option' and contains(.,'+84')]")));
        vietnamOption.click();
        Thread.sleep(500);

        // Nhập số điện thoại
        WebElement phoneInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("phone")));
        phoneInput.sendKeys("0975069308");
        Thread.sleep(500);

        // Nhấn nút Send OTP
        WebElement sendOtpBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Send OTP')]")));
        sendOtpBtn.click();

        // Kiểm tra xem có hiển thị ô nhập mã OTP không
        WebElement otpInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='123 456']")));
        Assert.assertTrue(otpInput.isDisplayed(), "Không hiển thị ô nhập OTP sau khi nhấn Send OTP");

        System.out.println("Gửi OTP thành công và hiển thị màn hình nhập mã OTP");
    }
    @Test
    public void TC05_UnregisteredPhoneNumber_ShouldShowError() {
        System.out.println("TC09 - Người dùng không nhận được mã OTP khi nhập số điện thoại chưa đăng ký");

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));
        Constant.WEBDRIVER.get(Constant.BASE_URL);

        // Step 1: Nhấn Login
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Login')]")));
        loginBtn.click();

        // Step 2: Nhập số điện thoại chưa đăng ký
        WebElement phoneInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[name='phone']")));
        phoneInput.sendKeys("0999999999");

        // Step 3: Nhấn Send OTP
        WebElement sendOtpBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Send OTP')]")));
        sendOtpBtn.click();

        // Step 4: Lấy thông báo lỗi thực tế từ UI
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[@role='status']")));

        String actualMsg = errorMsg.getText().trim();
        String expectedMsg = "Your phone number hasn't been registered yet";

        // Log Expected vs Actual
        System.out.println("Expected: " + expectedMsg);
        System.out.println("Actual  : " + actualMsg);

        // So sánh
        Assert.assertEquals(actualMsg, expectedMsg,
                "Thông báo lỗi không khớp khi nhập số chưa đăng ký");
    }


    @Test
    public void TC06_InvalidPhoneFormat_ShowsError() {
        System.out.println("TC06 - Người dùng không nhận được mã OTP khi nhập số điện thoại sai format");

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));
        Constant.WEBDRIVER.get(Constant.BASE_URL);

        // Step 1: Click Login
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Login')]")));
        loginBtn.click();

        // Step 2: Nhập số điện thoại sai format
        WebElement phoneInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[name='phone']")));
        phoneInput.sendKeys("0975068");

        // Step 3: Nhấn Send OTP
        WebElement sendOtpBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Send OTP')]")));
        sendOtpBtn.click();

        // Step 4: Lấy thông báo lỗi thực tế từ UI
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.go3958317564")));  // class thực tế từ UI
        String actualMsg = errorMsg.getText();

        // Expected message theo spec
        String expectedMsg = "please check and enter valid phone number";

        // In ra để so sánh
        System.out.println("Expected: " + expectedMsg);
        System.out.println("Actual  : " + actualMsg);

        // Step 5: So sánh
        Assert.assertEquals(actualMsg, expectedMsg, "Thông báo lỗi không đúng với spec");
    }
    @Test
    public void TC07_LoginWithInvalidOTP_ShowErrorMessage() {
        System.out.println("TC11 - Người dùng không thể đăng nhập khi nhập sai mã OTP");
        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));
        Constant.WEBDRIVER.get(Constant.BASE_URL);

        // Step 1: Nhấn Login
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Login')]")));
        loginBtn.click();

        // Step 2: Nhập số điện thoại hợp lệ
        WebElement phoneInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[name='phone']")));
        phoneInput.sendKeys("0975069308");

        // Step 3: Nhấn "Send OTP"
        WebElement sendOtpBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Send OTP')]")));
        sendOtpBtn.click();

        // Step 4: Nhập sai mã OTP
        WebElement otpInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='123 456']")));
        otpInput.sendKeys("111111");

        // Step 5: Nhấn "Submit"
        WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Submit')]")));
        submitBtn.click();

        // Step 6: Kiểm tra hiển thị lỗi "Invalid OTP"
        WebElement errorMessage = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(text(),'Invalid OTP')]")));

        String actualResult = errorMessage.getText().trim();
        String expectedResult = "Invalid OTP";

        // In ra Expected vs Actual
        System.out.println("Expected: " + expectedResult);
        System.out.println("Actual  : " + actualResult);

        Assert.assertEquals(actualResult, expectedResult,
                "Không hiển thị thông báo lỗi khi nhập sai OTP");
    }
    @Test
    public void TC08_UserCanSelectEmailTab_ShowEmailLoginForm() {
        System.out.println("TC17 - Người dùng có thể chọn được tab Email, hiển thị giao diện nhập Email");

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));
        Constant.WEBDRIVER.get(Constant.BASE_URL);

        // Step 1: Nhấn Login
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Login')]")));
        loginBtn.click();

        // Step 2: Nhấn vào tab Email
        WebElement emailTab = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@role='tab' and text()='Email']")));
        emailTab.click();

        // Step 3: Kiểm tra ô nhập email xuất hiện
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Enter your email address']")));

        boolean isDisplayed = emailInput.isDisplayed();

        // In ra kết quả
        System.out.println("Email input hiển thị: " + isDisplayed);

        Assert.assertTrue(isDisplayed, "Không hiển thị ô nhập Email khi chọn tab Email");
    }
    @Test
    public void TC09_InvalidEmailFormat_ShowsError() {
        System.out.println("TC18 - Người dùng không thể nhận mã code khi nhập email sai định dạng");

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));
        Constant.WEBDRIVER.get(Constant.BASE_URL);

        // Step 1: Click Login
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Login')]")));
        loginBtn.click();

        // Step 2: Chọn tab Email
        WebElement emailTab = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@role='tab' and text()='Email']")));
        emailTab.click();

        // Step 3: Nhập email sai định dạng
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Enter your email address']")));
        emailInput.sendKeys("abc123@gml.com"); // sai format email

        // Step 4: Nhấn Send code
        WebElement sendCodeBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Send code')]")));
        sendCodeBtn.click();

        // Step 5: Lấy thông báo lỗi thực tế từ UI
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.go3958317564")));  // class thực tế từ UI (giống ảnh bạn chụp)
        String actualMsg = errorMsg.getText();

        // Expected message theo spec
        String expectedMsg = "please check and enter valid email";

        // In ra Expected vs Actual để so sánh
        System.out.println("Expected: " + expectedMsg);
        System.out.println("Actual  : " + actualMsg);

        // Assert để test fail nếu khác
        Assert.assertEquals(actualMsg, expectedMsg, "Thông báo lỗi không đúng theo spec");
    }

    @Test
    public void TC10_UnregisteredEmail_ShowsError() {
        System.out.println("TC20 - Người dùng không thể nhận mã code với email chưa được đăng ký");

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));
        Constant.WEBDRIVER.get(Constant.BASE_URL);

        // Step 1: Click Login
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Login')]")));
        loginBtn.click();

        // Step 2: Chọn tab Email
        WebElement emailTab = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@role='tab' and text()='Email']")));
        emailTab.click();

        // Step 3: Nhập email chưa đăng ký
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Enter your email address']")));
        emailInput.sendKeys("notregistered@example.com"); // email chưa đăng ký

        // Step 4: Nhấn Send code
        WebElement sendCodeBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Send code')]")));
        sendCodeBtn.click();

        // Step 5: Lấy thông báo lỗi thực tế từ UI
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.go3958317564")));  // class từ UI (theo ảnh bạn gửi)
        String actualMsg = errorMsg.getText();

        // Expected message theo spec
        String expectedMsg = "Your email hasn't been registered yet";

        // In ra Expected vs Actual để so sánh
        System.out.println("Expected: " + expectedMsg);
        System.out.println("Actual  : " + actualMsg);

        // Assert so sánh
        Assert.assertEquals(actualMsg, expectedMsg, "Thông báo lỗi không đúng theo spec");
    }

    @Test
    public void TC11_ValidEmail_ShowsCheckYourEmailScreen() {
        System.out.println("TC21 - Người dùng nhận được mã OTP khi đăng nhập với email hợp lệ");

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(15));
        Constant.WEBDRIVER.get(Constant.BASE_URL);

        // Step 1: Click Login
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Login')]")));
        loginBtn.click();

        // Step 2: Chọn tab Email
        WebElement emailTab = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@role='tab' and text()='Email']")));
        emailTab.click();

        // Step 3: Nhập email hợp lệ
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Enter your email address']")));
        emailInput.sendKeys("hongtruong2206@gmail.com"); // email hợp lệ

        // Step 4: Nhấn "Send code"
        WebElement sendCodeBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Send code')]")));
        sendCodeBtn.click();

        // Step 5: Kiểm tra màn hình "Check your email"
        WebElement checkEmailTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(text(),'Check your email')]")));
        String actualMsg = checkEmailTitle.getText();

        // Expected message
        String expectedMsg = "Check your email";

        // In ra Expected vs Actual
        System.out.println("Expected: " + expectedMsg);
        System.out.println("Actual  : " + actualMsg);

        // Assert
        Assert.assertEquals(actualMsg, expectedMsg, "Không chuyển sang màn hình 'Check your email'");
    }

    @Test
    public void TC12_ClickEnterCode_ShowsEnterCodeScreen() {
        System.out.println("TC22 - Người dùng được chuyển sang màn hình Enter the code khi nhấn 'Enter code'");

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));
        Constant.WEBDRIVER.get(Constant.BASE_URL);

        // Step 1: Click Login
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Login')]")));
        loginBtn.click();

        // Step 2: Chọn tab Email
        WebElement emailTab = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@role='tab' and text()='Email']")));
        emailTab.click();

        // Step 3: Nhập email hợp lệ
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Enter your email address']")));
        emailInput.sendKeys("hongtruong2206@gmail.com"); // email hợp lệ

        // Step 4: Nhấn "Send code"
        WebElement sendCodeBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Send code')]")));
        sendCodeBtn.click();

        // Step 5: Kiểm tra màn hình "Check your email"
        WebElement checkEmailTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(text(),'Check your email')]")));
        String actualMsg = checkEmailTitle.getText();

        // Step 6: Nhấn link "Enter code"
        WebElement enterCodeLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(text(), 'Enter Code')]")));
        enterCodeLink.click();

        // Step 7: Kiểm tra màn hình hiển thị "Enter the code"
        WebElement enterCodeTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(text(), 'Enter the code sent to')]")));
        String actualTitle = enterCodeTitle.getText();

        String expectedTitle = "Enter the code sent to";

        // So sánh
        System.out.println("Expected: " + expectedTitle);
        System.out.println("Actual  : " + actualTitle);
        Assert.assertEquals(expectedTitle, actualTitle);
    }

    @Test
    public void TC13_InvalidOtp_ShowsError() {
        System.out.println("TC24 - Người dùng không thể đăng nhập khi nhập sai mã OTP");

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));
        Constant.WEBDRIVER.get(Constant.BASE_URL);

        // Step 1: Click Login
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Login')]")));
        loginBtn.click();

        // Step 2: Chọn tab Email
        WebElement emailTab = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Email')]")));
        emailTab.click();

        // Step 3: Nhập email hợp lệ
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[name='email']")));
        emailInput.sendKeys("truonghong2206@gmail.com");

        // Step 4: Nhấn Send code
        WebElement sendCodeBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Send code')]")));
        sendCodeBtn.click();

        // Step 5: Nhấn link "Enter code"
        WebElement enterCodeLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(text(), 'Enter Code')]")));
        enterCodeLink.click();

        // Step 6: Nhập sai OTP (VD: 123456)
        WebElement otpInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='123 456']")));
        otpInput.sendKeys("999999");

        // Step 7: Nhấn Submit
        WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Submit')]")));
        submitBtn.click();

        // Step 8: Lấy error message thực tế
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.go3958317564"))); // class error thực tế trong UI
        String actualMsg = errorMsg.getText();

        // Expected
        String expectedMsg = "Invalid OTP";

        // In ra so sánh
        System.out.println("Expected: " + expectedMsg);
        System.out.println("Actual  : " + actualMsg);

        Assert.assertEquals(expectedMsg, actualMsg, "Sai thông báo khi nhập OTP không hợp lệ!");
    }

    @Test
    public void TC14_ValidOtp_LoginSuccess() throws Exception {
        System.out.println("TC25 - Người dùng có thể đăng nhập khi nhập đúng mã OTP");

        WebDriverWait wait = new WebDriverWait(Constant.WEBDRIVER, Duration.ofSeconds(10));
        Constant.WEBDRIVER.get(Constant.BASE_URL);

        // Step 1: Click Login
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Login')]")));
        loginBtn.click();

        // Step 2: Chọn tab Email
        WebElement emailTab = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Email')]")));
        emailTab.click();

        // Step 3: Nhập email hợp lệ
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[name='email']")));
        emailInput.sendKeys("hong@mechanicspedia.com");

        // Step 4: Nhấn Send code
        WebElement sendCodeBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Send code')]")));
        sendCodeBtn.click();

        // Step 5: Nhấn link "Enter code"
        WebElement enterCodeLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(text(), 'Enter Code')]")));
        enterCodeLink.click();
        Thread.sleep(10000);

        // Step 6: Lấy OTP từ mail
        OTP.MailAccount account = OTP.loginMailTm(Constant.EMAIL, Constant.PASSWORD);
        String code = OTP.getVerificationCode(account, 30);

        if (code == null || code.isEmpty()) {
            throw new RuntimeException("Không lấy được mã OTP.");
        }
        System.out.println("Mã OTP lấy được: " + code);

        // Step 7: Nhập OTP hợp lệ
        WebElement otpInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='123 456']")));
        otpInput.sendKeys(code);

        // Step 8: Nhấn Submit
        WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(), 'Submit')]")));
        submitBtn.click();

        // Step 9: Kiểm tra URL sau khi login
        wait.until(ExpectedConditions.urlContains("/app"));
        String actualUrl = Constant.WEBDRIVER.getCurrentUrl();

        // Expected
        String expectedUrlPart = "/app";

        System.out.println("Expected URL chứa: " + expectedUrlPart);
        System.out.println("Actual URL: " + actualUrl);

        Assert.assertTrue(actualUrl.contains(expectedUrlPart),
                "Đăng nhập thất bại! URL không chứa /app");
    }
}
