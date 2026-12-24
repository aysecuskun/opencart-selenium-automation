package testCases;

import java.util.UUID;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import pages.HomePage;
import pages.LoginPage;
import testBase.BaseClass;

public class InvalidLoginTest extends BaseClass {

    @BeforeMethod
    public void loginClick() {
        HomePage homepage = new HomePage(driver);
        homepage.goToLoginPage();
        Assert.assertEquals(
            driver.getCurrentUrl(),
            "http://localhost/opencart/upload/index.php?route=account/login&language=en-gb"
        );
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() {
        String runId = UUID.randomUUID().toString();

        return new Object[][] {
            {"invalid-password-" + runId + "@example.com", "Deneme", "invalidPassword"},
            {"invalid-email-" + runId + "@example.com", "Deneme1", "invalidEmail"},
            {"empty-password-" + runId + "@example.com", "", "emptyPassword"},
            {"", "Deneme1", "emptyEmail"}
        };
    }

    @Test(dataProvider = "invalidLoginData")
    public void invalidLoginTest(String email, String password, String scenario) {
        LoginPage loginpage = new LoginPage(driver);

        loginpage.getLogin(email, password);

        Assert.assertTrue(
            loginpage.isLoginErrorDisplayed(),
            "Login error alert should be displayed for scenario: " + scenario
        );
        Assert.assertEquals(
            loginpage.getLoginErrorMessage(),
            "Warning: No match for E-Mail Address and/or Password.",
            "Unexpected login error for scenario: " + scenario
        );
    }
}
