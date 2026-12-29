package framework.steps;

import framework.context.TestContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.ArrayList;
import java.util.List;
import org.testng.Assert;

public class ProductSteps {

    private final TestContext context;

    public ProductSteps(TestContext context) {
        this.context = context;
    }

    @Then("the page title should be {string}")
    public void thePageTitleShouldBe(String expected) {
        Assert.assertEquals(context.productsPage().getTitle(), expected);
    }

    // DataTable with one column -> List<String>
    @Then("the following products are listed:")
    public void theFollowingProductsAreListed(DataTable table) {
        List<String> expected = table.asList();
        List<String> actual = context.productsPage().getProductNames();
        Assert.assertTrue(actual.containsAll(expected),
                "Missing products. Expected " + expected + " but page shows " + actual);
    }

    @When("the user adds {string} to the cart")
    public void theUserAddsToTheCart(String product) {
        context.productsPage().addToCart(product);
    }

    // {int} converts the text "2" into the Java int 2
    @Then("the cart badge shows {int}")
    public void theCartBadgeShows(int expected) {
        Assert.assertEquals(context.productsPage().getCartCount(), expected);
    }

    @When("the user sorts products by {string}")
    public void theUserSortsProductsBy(String option) {
        context.productsPage().sortBy(option);
    }

    @Then("the prices are in ascending order")
    public void thePricesAreInAscendingOrder() {
        List<Double> actual = context.productsPage().getProductPrices();
        List<Double> sorted = new ArrayList<>(actual);
        sorted.sort(null);   // natural order = low to high
        Assert.assertEquals(actual, sorted, "Prices are not sorted low to high");
    }
}
