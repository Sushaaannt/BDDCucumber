package stepdefination;

import com.microsoft.playwright.*;
import com.microsoft.playwright.Frame;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.awt.*;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static stepdefination.GenericSteps.jsonh;
import static stepdefination.GenericSteps.logger;


public class PlaywrightGenericSteps {
    public static BrowserContext browserContext;
    public static Page page = null ;
    static int currentWindowCount;
    public ElementHandle element = null ;
    private static Browser browser;
    double loadStateTime=60000;
    String waitTime="3";

    public static void launchBrowser(){
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        double width = screenSize.getWidth();
        double height = screenSize.getHeight();
        Map<String,String> env = new HashMap<>();
        env.put("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD","1");
        Playwright.CreateOptions createOptions=new Playwright.CreateOptions();
        createOptions.setEnv(env);
        boolean headlessRun = Boolean.parseBoolean(System.getenv("HeadlessRun"));{
            if(headlessRun){
                System.out.println("Executing Test cases in headless mode");
            }
        }
        Playwright playwright = Playwright.create(createOptions);
        Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                        // channel "chrome" = use the Google Chrome installed on this machine
                        // (setExecutablePath must point to a browser, never to chromedriver)
                        .setHeadless(headlessRun).setChannel("chrome")
                .setChromiumSandbox(true));

        browserContext = browser.newContext(new Browser.NewContextOptions().setViewportSize((int) width,(int) height));
        page = browserContext.newPage();
    }

    public static void userLaunchesApplicationUsing(String url){
        page.navigate(url);
        currentWindowCount = browserContext.pages().size();
        System.out.println("current Window Count : "+currentWindowCount);
    }
    public String getPlaywrightElementAttribute(String identifier) throws Exception {
        String elementIdentifier = jsonh.getJsonData("value",identifier);
        try {
            logger.info("Attribute for the given element is : "+ elementIdentifier);
            return elementIdentifier;
        } catch (Exception e) {
            logger.info("Failed to get Attribute for element " +identifier);
            throw new RuntimeException(e);
        }
    }
    public String getPlaywrightElementAttribute(String identifier,String dynamicValue1,String dynamicValue2) throws Exception {
        try {
            String elementIdentifier = jsonh.getJsonData("value", identifier);

            if (elementIdentifier.contains(dynamicValue1)) {
            /*if (dynamicValue1.charAt(0) == '#') {
                dynamicValue1=TestdataHandler.getTestData(dynamicValue1);
                logger.info("Dynamic Value from Excel : "+dynamicValue1);
            }*/
                elementIdentifier = elementIdentifier.replace("dynamicValue1", dynamicValue1);
            }
            if (elementIdentifier.contains(dynamicValue2)) {
            /*if (dynamicValue2.charAt(0) == '#') {
                dynamicValue2=TestdataHandler.getTestData(dynamicValue1);
                logger.info("Dynamic Value from Excel : "+dynamicValue2);
            }*/
                elementIdentifier = elementIdentifier.replace("dynamicValue2", dynamicValue2);
            }

            logger.info("Attribute for the given element is : " + elementIdentifier);
            return elementIdentifier;
        } catch (Exception e) {
            logger.info("Failed to get Attribute for element " + identifier);
            throw new RuntimeException(e);
        }
    }

    public ElementHandle findElementInFrames(String elementIdentifier) {
        if (elementIdentifier == null || elementIdentifier.trim().isEmpty()) {
            logger.error("Element identifier cannot be null or empty");
            throw new IllegalArgumentException("Element identifier cannot be null or empty");
        }

        List<Frame> frames = page.frames();
        if (frames.isEmpty()) {
            logger.info("No frames found in the page");
            return null;
        }

        logger.info("Searching for element '" + elementIdentifier + "' in " + frames.size() + " frames");

        for (int i = 0; i < frames.size(); i++) {
            Frame frame = frames.get(i);
            try {
                // Configure wait options
                Frame.WaitForSelectorOptions options = new Frame.WaitForSelectorOptions()
                        .setTimeout(2000) // 2 seconds timeout
                        .setState(WaitForSelectorState.VISIBLE); // Wait for visibility

                element = frame.waitForSelector(elementIdentifier, options);

                if (element != null) {
                    frame.page().bringToFront();
                    logger.info("Element found in frame " + (i + 1) + " with URL: " + frame.url());
                    return element;
                }
            } catch (TimeoutError te) {
                logger.debug("Timeout while searching in frame " + (i + 1) + ": " + te.getMessage());
            } catch (Exception e) {
                logger.warn("Error searching in frame " + (i + 1) + ": " + e.getMessage());
            }
        }

        logger.warn("Element '" + elementIdentifier + "' not found in any frame");
        return null;
    }

    public ElementHandle getPlaywrightElement(String identifier) throws Exception {
        page.waitForLoadState(LoadState.DOMCONTENTLOADED,
                new Page.WaitForLoadStateOptions().setTimeout(6000));

        String elementIdentifier=getPlaywrightElementAttribute(identifier);
        element=findElementInFrames(elementIdentifier);
        if(element!=null){
            page.bringToFront();
            logger.info("Element Found!");
            return element;
        }
        return null;
    }
    public ElementHandle getPlaywrightElement(String identifier,String dynamicValue1,String dynamicValue2) throws Exception {
        page.waitForLoadState(LoadState.DOMCONTENTLOADED,
                new Page.WaitForLoadStateOptions().setTimeout(6000));

        String elementIdentifier=getPlaywrightElementAttribute(identifier,dynamicValue1,dynamicValue2);
        element=findElementInFrames(elementIdentifier);
        if(element!=null){
            page.bringToFront();
            logger.info("Element Found!");
            return element;
        }
        return null;
    }
    public boolean user_verifies_if_element_is_visible(String identifier) throws Exception {
        element=getPlaywrightElement(identifier);
        return element.isVisible();
    }
    public String user_captures_text_for_element(String identifier) throws Exception {
        element=getPlaywrightElement(identifier);
        logger.info("captured text for given element is : "+ element.textContent());
        return element.textContent();
    }
    public void user_select_value_from_dropdown(String identifier,String value) throws Exception {
        element=getPlaywrightElement(identifier);
        element.waitForElementState(com.microsoft.playwright.options.ElementState.VISIBLE,
                new ElementHandle.WaitForElementStateOptions().setTimeout(5000));  // 5 seconds timeout
        logger.info("user will select value from dropdown : "+ element.textContent());
        element.selectOption(value);
        if (!element.inputValue().equalsIgnoreCase(value)){
            throw new AssertionError("Dropdown value was not selected: " + value);
        }
    }
}
