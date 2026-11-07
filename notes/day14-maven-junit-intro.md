# Maven

## 1. The problem (before Maven)

Imagine we're building a simple Java application like `Calculator.java`. If it doesn't need any external libraries, we can compile it using:

```bash
javac Calculator.java
```

But what if we're building `ConfigReader` and later want to add JUnit for testing or a PostgreSQL JDBC driver?

Without Maven, we'd need to find the JAR files, download the right versions, download any libraries *those* JARs depend on, and manually set the classpath while compiling and running the application.

A **JAR (Java ARchive)** is a packaged file containing compiled Java classes and other resources. A **dependency** is a library our application relies on.

When a teammate clones the repo, they don't automatically get JARs stored only on our machine or our manual classpath setup. So the project might work on one computer but fail on another.

## 2. What is Maven?

**Maven is a build automation and dependency management tool mainly used for Java projects.** It simplifies how Java applications are configured, compiled, tested and packaged.

Instead of managing everything manually, we describe our project and dependencies in `pom.xml`, and Maven follows a standard build process.

## 3. Convention over configuration

Maven follows a standard project structure. For example:

```text
Before Maven                 After Maven
java-practice/               java-practice/
├── ConfigReader.java        ├── pom.xml
├── Config.java              ├── src/
├── ConfigReader.class       │   ├── main/java/
└── Config.class             │   │   ├── ConfigReader.java
                            │   │   └── Config.java
                            │   └── test/java/
                            └── target/classes/
                                ├── ConfigReader.class
                                └── Config.class
```

We don't need to tell Maven where our main source code is because, by default, it already expects it under `src/main/java`. Test code belongs under `src/test/java`.

**Tradeoff:** We follow Maven's directory conventions, or we need extra configuration for a different layout.

## 4. Classpath

The **classpath** tells Java where to look for classes and external libraries.

Earlier, `java ConfigReader` worked when the compiled `.class` files were in the current directory, because Java normally includes the current directory in its default classpath.

After moving to Maven's structure, compiled classes are under `target/classes`. So from `java-practice`, we run:

```bash
java -cp target/classes ConfigReader
```

Here, `-cp` tells Java where to search, and `ConfigReader` is the class to run. This command works for our current example because it doesn't need external runtime JARs; an application that does would need those on its runtime classpath too.

## 5. What is `pom.xml`?

POM means **Project Object Model**. It's Maven's main configuration file.

Our project has three identity coordinates:

```xml
<groupId>com.yourname</groupId>
<artifactId>config-reader</artifactId>
<version>0.1.0</version>
```

- `groupId`: identifies the organization or group.
- `artifactId`: identifies the project/artifact.
- `version`: identifies its version.

Together, these identify the artifact when it's installed or published. Maven also uses the same three coordinates to identify dependencies:

```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>6.1.3</version>
    <scope>test</scope>
</dependency>
```

`<maven.compiler.release>21</maven.compiler.release>` tells the compiler to target Java 21 language features and APIs, and produce Java 21-compatible bytecode. It doesn't install JDK 21 for us.

## 6. Where do dependencies come from?

```text
pom.xml
   ↓
Maven checks local repository (~/.m2/repository)
   ↓ if not available
Configured remote repository (e.g., Maven Central)
   ↓
Downloaded JARs/POM metadata cached in ~/.m2/repository
   ↓
Maven puts the right dependencies on the right build classpath
```

The local repository is inside our home folder because it's a **shared cache for Maven projects on that computer**, not a folder belonging to one project. If two projects need the same version, Maven can reuse it.

If `pom.xml` requests version `42.7.4` but only `42.6.0` is cached, Maven tries to resolve `42.7.4` instead of silently substituting the older version.

## 7. Transitive dependencies

A **direct dependency** is one we declare in `pom.xml`. A **transitive dependency** is another library required by that dependency.

For example, we declared just `junit-jupiter`, but our dependency tree showed nine JARs. That's because JUnit Jupiter itself needs other components, such as its API and engine, and those can have dependencies too. The exact number depends on the version and dependency tree.

To see what Maven resolved:

```bash
mvn dependency:tree
```

This is why Maven is useful: we don't need to find every additional JAR ourselves.

## 8. What does `<scope>test</scope>` mean?

A dependency's **scope controls where it's available on the build classpaths**. It doesn't mean Maven won't download the dependency.

JUnit is needed for tests, not for our main application code. So `test` scope makes it available while compiling/running tests, but not while compiling the main source files.

We tested this by adding:

```java
import org.junit.jupiter.api.Test;
```

inside `src/main/java/Config.java` and running `mvn compile`.

Maven reported:

```text
package org.junit.jupiter.api does not exist
```

The JUnit JARs were already downloaded into `~/.m2`, but they weren't on the **main compilation classpath**. Removing the import and compiling again resulted in `BUILD SUCCESS`.

This boundary also helps keep testing libraries out of a normal production runtime dependency set. Packaging details still depend on the build configuration.

## 9. Stale code, `compile`, and `clean`

When we compiled manually, old `.class` files could remain and confuse us, especially after moving or deleting source files.

With Maven:

```bash
mvn compile
```

Maven's compiler plugin checks whether recompilation is needed. In our session it reported:

```text
Recompiling the module because of changed source code.
Compiling 11 source files with javac [debug release 21] to target/classes
BUILD SUCCESS
```

Incremental compilation isn't a guarantee that every possible stale-output problem gets detected. When we need a fresh build:

```bash
mvn clean
```

This removes the `target/` directory by default, including previous compiled output. It **doesn't delete** downloaded dependencies from `~/.m2/repository`.

## 10. Git side note: deleted vs. renamed

After moving Java files into `src/main/java`, Git initially showed the old paths as **deleted** because the new directory was still untracked.

After `git add`, Git could compare deleted files with newly added files. Since their contents matched or were very similar, it displayed them as **renamed**.

Git doesn't store a special “move” operation in a commit. Rename detection is inferred when Git compares file contents.

Example commit message for the Maven migration:

```text
Migrate Java practice project to Maven structure

Separate source files from compiled output and automate compilation to prevent stale classes.
```

For the JUnit change, `build: add JUnit Jupiter dependency for testing` is clearer than calling it JUnit 5 when the declared version is `6.1.3`.

## 11. Interview version (around 45 seconds)

Maven is a build automation and dependency management tool mainly used in Java projects. Without Maven, we'd need to download external JAR files manually, manage their versions, and configure the classpath. With Maven, we declare dependencies in `pom.xml`, and it resolves them, including transitive dependencies, using local and remote repositories. Maven also follows a standard project structure and provides commands for compiling, testing and packaging. For example, in a Java practice project, we moved source files into `src/main/java` and added JUnit with test scope. That allowed tests to use JUnit without exposing it to the main compilation classpath. The tradeoff is following Maven's conventions and learning its configuration.

---

**Next topic, not covered in detail yet:** Maven's build lifecycle (`compile`, `test`, `package`, `install`) and writing the first JUnit test under `src/test/java`.
