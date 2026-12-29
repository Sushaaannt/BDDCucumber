# 03 · Maven

## 1. What is Maven?
A **build tool**. It:
1. downloads the libraries (jars) your project needs, called **dependencies**
2. compiles your code
3. runs your tests
4. packages the project (jar/war)

Without Maven you'd have to download Selenium jars by hand and add them in Eclipse. With Maven you write a few lines in `pom.xml` and it does the rest.

## 2. Standard folder structure

```
project/
 ├── pom.xml                 ← project recipe
 ├── src/main/java           ← framework code (pages, utils)
 ├── src/main/resources      ← config.properties, log4j2.xml
 ├── src/test/java           ← tests, steps, runners
 ├── src/test/resources      ← feature files, test data
 └── target/                 ← generated output (never commit)
```
Maven only finds files placed in these standard folders. That's why `log4j2.xml` sitting in `src/main/` was never loaded (bug #8 in note 00).

## 3. pom.xml explained

```xml
<project>
  <modelVersion>4.0.0</modelVersion>

  <!-- GAV = the project's "address" -->
  <groupId>com.BDD</groupId>             <!-- organisation / package -->
  <artifactId>WebAppTesting</artifactId>  <!-- project name -->
  <version>0.0.1-SNAPSHOT</version>      <!-- SNAPSHOT = still in development -->

  <properties>                            <!-- variables -->
    <maven.compiler.source>17</maven.compiler.source>
    <selenium.version>4.19.1</selenium.version>
  </properties>

  <dependencies>
    <dependency>
      <groupId>org.seleniumhq.selenium</groupId>
      <artifactId>selenium-java</artifactId>
      <version>${selenium.version}</version>   <!-- uses the property -->
    </dependency>
  </dependencies>

  <build>
    <plugins> ... </plugins>              <!-- tools: compiler, surefire -->
  </build>
</project>
```

Search for libraries on **https://mvnrepository.com** and copy the `<dependency>` block.

## 4. Dependency scopes

| Scope | Available in | Example |
|---|---|---|
| compile (default) | main + test + packaged | selenium-java, poi |
| test | only `src/test` | testng, junit, cucumber-testng, rest-assured |
| provided | compile only; the server gives it at runtime | servlet-api |
| runtime | only at runtime | JDBC drivers |

## 5. BOM (Bill of Materials)
A BOM keeps the versions of a library family in sync:
```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>io.cucumber</groupId>
      <artifactId>cucumber-bom</artifactId>
      <version>7.16.0</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>

<!-- now no version needed: -->
<dependency>
  <groupId>io.cucumber</groupId>
  <artifactId>cucumber-java</artifactId>
</dependency>
```

## 6. Transitive dependencies & conflicts
`selenium-java` itself needs ~40 other jars, and Maven pulls them in automatically (transitive).
If two libraries need different versions of the same jar, you get a conflict. To check:
```bash
mvn dependency:tree                     # see who brings what
mvn dependency:tree -Dincludes=org.apache.poi
```
To exclude a jar you don't want:
```xml
<dependency>
  <groupId>some.group</groupId><artifactId>lib</artifactId><version>1.0</version>
  <exclusions>
    <exclusion><groupId>org.apache.poi</groupId><artifactId>poi</artifactId></exclusion>
  </exclusions>
</dependency>
```

## 7. Lifecycle: phases run in order

```
validate → compile → test → package → verify → install → deploy
```
Running a phase runs every phase before it. `mvn package` also compiles and tests.

| Command | Does |
|---|---|
| `mvn clean` | delete `target/` |
| `mvn compile` | compile main code |
| `mvn test-compile` | compile test code too |
| `mvn test` | run tests (Surefire) |
| `mvn clean test` | fresh build + tests (most used) |
| `mvn package -DskipTests` | build jar without tests |
| `mvn install` | put the jar in `~/.m2/repository` |

`~/.m2/repository` is the **local repository**. Downloaded jars are cached there, so the second build is fast.

## 8. Surefire plugin: runs the tests

```xml
<plugin>
  <groupId>org.apache.maven.plugins</groupId>
  <artifactId>maven-surefire-plugin</artifactId>
  <version>3.2.3</version>
  <configuration>
    <suiteXmlFiles>
      <suiteXmlFile>${suiteXmlFile}</suiteXmlFile>   <!-- testng.xml -->
    </suiteXmlFiles>
  </configuration>
</plugin>
```
Without config, Surefire only runs classes named `Test*.java`, `*Test.java`, `*Tests.java` or `*TestCase.java`.
`TestRunner.java` doesn't match any of those, so the old setup ran 0 tests (bug #1).

## 9. Passing values from the command line

```bash
mvn test -Dbrowser=firefox -Dheadless=false
mvn test -Dcucumber.filter.tags="@smoke and not @wip"
mvn test -DsuiteXmlFile=testng-rerun.xml
```
`-Dname=value` sets a Java system property, which `ConfigReader` reads with `System.getProperty`.

## 10. Profiles: switch environments

```xml
<profiles>
  <profile>
    <id>qa</id>
    <properties><baseUrl>https://qa.myapp.com</baseUrl></properties>
  </profile>
  <profile>
    <id>prod</id>
    <properties><baseUrl>https://myapp.com</baseUrl></properties>
  </profile>
</profiles>
```
```bash
mvn test -Pqa
```

## ✍️ Practice
1. Run `mvn dependency:tree` and find which library brings `guava`.
2. Add a `smoke` profile that sets `cucumber.filter.tags=@smoke`.
3. Break the version of a dependency on purpose (e.g. `9.9.9`), run `mvn compile`, and read the error.
