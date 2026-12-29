# 10 · Parallel runs, Selenium Grid, CI and Git

## 1. Parallel execution
100 scenarios × 20 s = 33 minutes. With 4 threads, that's about 8 minutes.

**The danger:** if all threads share **one** `static WebDriver driver`, thread A clicks in thread B's browser. Chaos.

**The fix:** `ThreadLocal`, which gives each thread its own driver (`DriverFactory`):
```java
private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
public static void initDriver()      { DRIVER.set(new ChromeDriver()); }
public static WebDriver getDriver()  { return DRIVER.get(); }
public static void quitDriver()      { DRIVER.get().quit(); DRIVER.remove(); }
```

**How this repo runs in parallel**
1. `SauceDemoRunner` → `@DataProvider(parallel = true)`
2. `testng.xml` → `data-provider-thread-count="3"`
3. Each scenario's `@Before` hook creates a driver for its own thread.

**Rules for parallel-safe tests**
- No shared `static` mutable data (use PicoContainer / ThreadLocal).
- Each test creates its own data and doesn't depend on other tests.
- Use unique file names for screenshots and downloads.

## 2. Selenium Grid: run on many machines/browsers
```
Test code ──▶ Hub (router) ──▶ Node 1 (Chrome)
                           └─▶ Node 2 (Firefox)
```
**Start a Grid with Docker** (simplest way):
```bash
docker run -d -p 4444:4444 --shm-size=2g selenium/standalone-chrome
# open http://localhost:4444 to watch sessions
```
**Connect to it from code**
```java
ChromeOptions options = new ChromeOptions();
WebDriver driver = new RemoteWebDriver(new URL("http://localhost:4444"), options);
```
Exercise: add `execution=local|remote` to `config.properties` and branch on it in `DriverFactory`.

Cloud grids (BrowserStack, LambdaTest, Sauce Labs) work the same way: you just use their URL plus credentials.

## 3. CI: GitHub Actions
**CI (Continuous Integration)** runs your tests automatically on every push, so nobody has to remember to.

This repo has `.github/workflows/tests.yml`:
```yaml
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest          # GitHub's free Linux machine (Chrome is installed)
    steps:
      - uses: actions/checkout@v4   # download the code
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: '17', cache: maven }
      - run: mvn -B test -Dheadless=true
      - uses: actions/upload-artifact@v4   # save the report
        if: always()
        with: { name: cucumber-report, path: target/cucumber-reports/ }
```
See the results in the repo's **Actions** tab on GitHub. Download the report from the run's **Artifacts** section.

Things to know:
- CI machines have no screen, so you **must** run headless.
- `-B` = batch mode (cleaner logs).
- Secrets (passwords) go in **Settings → Secrets**, used as `${{ secrets.APP_PASSWORD }}`.
- **Jenkins** is the other common CI tool. It works the same way: a job (or Jenkinsfile) runs `mvn clean test`, then publishes the reports.

## 4. Git: everyday commands

```bash
git clone <url>                 # copy a repo
git status                      # what changed
git add .                       # stage all changes
git commit -m "Add login tests" # save a snapshot
git push                        # upload
git pull                        # download others' changes

git checkout -b feature/cart    # new branch
git switch master               # change branch
git merge feature/cart          # bring branch changes in
git log --oneline --graph       # history
git diff                        # unstaged changes
git stash / git stash pop       # park changes temporarily
git restore file.java           # discard local changes in a file
```

**Branch workflow**
```
master ──●────────●── (always working)
          \      /
feature    ●──●─●     (your work → Pull Request → review → merge)
```

**.gitignore** lists what never goes into git:
```
/target/
/logs/
.DS_Store
test-output/
*.class
```
❌ Never commit: passwords/tokens, `target/`, driver binaries, IDE junk, generated reports.

**Merge conflict?** Git marks the file like this:
```
<<<<<<< HEAD
my version
=======
their version
>>>>>>> branch
```
Keep the right lines, delete the markers, then `git add` + `git commit`.

## ✍️ Practice
1. Push a change to this repo and watch the run in the **Actions** tab.
2. Start the Docker Grid and run one scenario through `RemoteWebDriver`.
3. Change `data-provider-thread-count` to 1 and then to 4, and compare the run times.
