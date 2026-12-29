# 08 · Data-driven testing

**Data-driven** means the same test runs with many sets of data, and the data lives **outside** the code.

| Source | Good for | Library |
|---|---|---|
| `.properties` | settings (URL, browser, timeouts) | built into Java |
| Excel `.xlsx` | big tables managed by manual testers | Apache POI |
| JSON | structured data, API bodies, locators | Jackson / Gson |
| Feature Examples / DataTable | small BDD data sets | Cucumber |
| TestNG DataProvider | data for TestNG tests | TestNG |
| Faker | random unique data (emails, names) | datafaker |

---

## 1. Properties file
`src/main/resources/config.properties`
```properties
baseUrl=https://www.saucedemo.com/
browser=chrome
explicitWait=10
```
```java
Properties p = new Properties();
try (InputStream in = getClass().getClassLoader().getResourceAsStream("config.properties")) {
    p.load(in);
}
String url = p.getProperty("baseUrl");
```
✅ Load from the **classpath** (`getResourceAsStream`), not from `D:\\New folder\\...`. That way it works on every machine and in CI.
⚠️ **Never put real passwords in properties files that you commit.** Use environment variables:
```java
String pwd = System.getenv("APP_PASSWORD");
```

## 2. Excel with Apache POI

```
Workbook (file) → Sheet → Row → Cell
```
```java
try (FileInputStream fis = new FileInputStream("src/test/resources/testdata/users.xlsx");
     Workbook wb = WorkbookFactory.create(fis)) {

    Sheet sheet = wb.getSheet("Login");
    DataFormatter fmt = new DataFormatter();      // reads ANY cell type as text

    for (int r = 1; r <= sheet.getLastRowNum(); r++) {    // row 0 = header
        Row row = sheet.getRow(r);
        String user = fmt.formatCellValue(row.getCell(0));
        String pass = fmt.formatCellValue(row.getCell(1));
        System.out.println(user + " / " + pass);
    }
}
```
⚠️ `getStringCellValue()` **throws** on a number cell (e.g. a PIN `1234`). Use `DataFormatter`.

**Write to Excel**
```java
Row row = sheet.getRow(1) == null ? sheet.createRow(1) : sheet.getRow(1);
Cell cell = row.createCell(3);
cell.setCellValue("PASS");
try (FileOutputStream out = new FileOutputStream(path)) { wb.write(out); }
```
Your `utilities/FileOperations.java` is a full helper for this (add column, find row by test id, colour a cell).

**Excel → DataProvider**
```java
@DataProvider
public Object[][] loginData() throws IOException {
    Sheet s = WorkbookFactory.create(new File("users.xlsx")).getSheet("Login");
    int rows = s.getLastRowNum(), cols = s.getRow(0).getLastCellNum();
    Object[][] data = new Object[rows][cols];
    DataFormatter f = new DataFormatter();
    for (int r = 1; r <= rows; r++)
        for (int c = 0; c < cols; c++)
            data[r - 1][c] = f.formatCellValue(s.getRow(r).getCell(c));
    return data;
}
```

## 3. JSON with Jackson
`src/main/resources/pages/sample.json` (your locator repository):
```json
{ "sample": { "search": { "locator": "xpath", "value": "//textarea[@aria-label='Search']" } } }
```
```java
ObjectMapper mapper = new ObjectMapper();
JsonNode root = mapper.readTree(new File("src/main/resources/pages/sample.json"));
String xpath = root.path("sample").path("search").path("value").asText();
```
**JSON → Java object (POJO)**
```java
public class User { public String username; public String password; }

List<User> users = mapper.readValue(new File("users.json"), new TypeReference<List<User>>() {});
```

## 4. Random test data with datafaker
```java
Faker faker = new Faker();
faker.name().firstName();        // "Priya"
faker.internet().emailAddress(); // "rahul.k@example.com"
faker.address().zipCode();
faker.number().digits(6);
```
Use it when every run needs **new** data (sign-up forms, so you don't hit "email already exists").

## 5. Where should test data live?
```
src/test/resources/
 ├── features/
 └── testdata/
      ├── users.json
      └── orders.xlsx
```
Keep **environment settings** (URLs) separate from **test data** (users, products).

## ✍️ Practice
1. Create `testdata/users.xlsx` with columns username/password/expected, and feed it into a DataProvider.
2. Read `users.json` into `List<User>` and log in with each user.
3. Generate a random first name, last name and zip with datafaker for the saucedemo checkout form.
