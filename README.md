# Handle Checker

When using [Method Handles](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/invoke/MethodHandle.html)
or [Var Handles](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/invoke/VarHandle.html),
you might encounter `WrongMethodTypeException`s at run time.
Similarly, the use of helper methods from the `MethodHandles` class can be difficult to understand and validate manually.

The Handle Checker guarantees, at compile time, that your code does not throw any `WrongMethodTypeException`s
when directly invoking Method Handles or Var Handles.
It also prevents a wide range of `IllegalArgumentException`s when using methods to obtain or transform Method Handles
and Var Handles.

To support Method Handles and Var Handles obtained through the Foreign Function & Memory API,
this project also provides a second checker, the Layout Checker.
This checker implements a type system for Memory Layouts, Function Descriptors, and Path Elements.
You can use the Layout Checker separately.
It prevents exceptions due to alignment constraints when constructing Memory Layouts.

## How to use the checker

This project requires Java 25 to build.
First, publish the checker to your local Maven repository by running
`./gradlew publishToMavenLocal` in this repository.

Then, if you use Gradle, add the following to the `build.gradle.kts` file in
the project you wish to type-check (using Maven is similar):

```kotlin
repositories {
    mavenLocal()
    mavenCentral()
}
dependencies {
    val checkerVersion = "..."
    compileOnly("io.github.eisop:checker:$checkerVersion")
    annotationProcessor("io.github.eisop:checker:$checkerVersion")
    val handleCheckerVersion = "0.1-SNAPSHOT"
    compileOnly("io.github.eisop:handle-checker:$handleCheckerVersion")
    annotationProcessor("io.github.eisop:handle-checker:$handleCheckerVersion")
}
```

Alternatively, you can use the [checkerframework-gradle-plugin](https://github.com/kelloggm/checkerframework-gradle-plugin).

You need to enable the annotation processor `de.sirywell.handlechecker.HandleChecker`, for example using the following snippet:

```kotlin
tasks.withType<JavaCompile> {
    options.isFork = true
    options.compilerArgs = listOf("-processor", "de.sirywell.handlechecker.HandleChecker")
    options.forkOptions.jvmArgs =
        listOf(
            "--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.model=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.processing=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED",
            "--add-opens=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED",
        )
}
```

The JVM arguments are required by the Checker Framework.

## How to use the checker

Take a look at the wide range of test cases in the `test/` directory for inspiration.

## More information

The Handle Checker is built upon the Checker Framework.  Please see
the [Checker Framework Manual](https://checkerframework.org/manual/) for
more information about using pluggable type-checkers, including this one.
