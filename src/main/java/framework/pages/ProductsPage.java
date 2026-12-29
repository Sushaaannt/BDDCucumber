package framework.pages;

import java.util.List;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class ProductsPage extends BasePage {

    @FindBy(css = "span.title")
    private WebElement pageTitle;

    @FindBy(className = "inventory_item_name")
    private List<WebElement> productNames;

    @FindBy(className = "inventory_item_price")
    private List<WebElement> productPrices;

    @FindBy(css = "select[data-test='product-sort-container']")
    private WebElement sortDropdown;

    @FindBy(className = "shopping_cart_badge")
    private List<WebElement> cartBadge;   // List: the badge does not exist when the cart is empty

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public String getTitle() {
        return textOf(pageTitle);
    }

    public List<String> getProductNames() {
        // Java 8 Stream: turn List<WebElement> into List<String>
        wait.until(ExpectedConditions.visibilityOfAllElements(productNames));
        return productNames.stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public List<Double> getProductPrices() {
        wait.until(ExpectedConditions.visibilityOfAllElements(productPrices));
        return productPrices.stream()
                .map(e -> Double.parseDouble(e.getText().replace("$", "")))
                .collect(Collectors.toList());
    }

    public void sortBy(String visibleText) {
        // always wait before touching an element: the page may still be loading
        new Select(wait.until(ExpectedConditions.visibilityOf(sortDropdown))).selectByVisibleText(visibleText);
    }

    /** Dynamic locator: build the XPath from the product name. */
    public void addToCart(String productName) {
        By addButton = By.xpath("//div[text()='" + productName + "']"
                + "/ancestor::div[@class='inventory_item']//button");
        wait.until(ExpectedConditions.elementToBeClickable(addButton)).click();
    }

    public int getCartCount() {
        return cartBadge.isEmpty() ? 0 : Integer.parseInt(cartBadge.get(0).getText());
    }
}
