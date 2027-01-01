# Working on Jaxen

Jaxen implements [XPath 1.0](https://www.w3.org/TR/1999/REC-xpath-19991116/)
for DOM, dom4j, JDOM, and XOM. When changing XPath behavior, identify the
relevant rule in the specification and check how it applies across object models.

## Where to work

- [Core implementation](core/src/java/main/org/jaxen/) contains the XPath
  evaluator. Start with `BaseXPath` for the public entry points, `expr/` for
  expressions, and `function/` for built-in functions.
- Use `Navigator` for tree access in shared code. Keep model-specific behavior
  in the corresponding adapter.
- Put focused regression tests in [core tests](core/src/java/test/).
  For behavior shared by the four XML models, add a case to
  [XPathTestBase](integration-tests/src/java/test/org/jaxen/test/XPathTestBase.java)
  so each navigator runs it.

## Making changes

- For a bug fix, reproduce the failure in a test before changing the implementation.
  Assert the observable XPath result, including node identity or order when relevant.
- Preserve Java 1.5 source, bytecode, and API compatibility. Avoid breaking
  existing callers of Jaxen's public API. See [API compatibility](API_COMPATIBILITY.md).
- Follow the surrounding Java style. Import types and use simple names unless
  names conflict. Use American English in documentation and comments.

## Building and testing

Run commands from the repository root. Set `JAVA_HOME` to a JDK 8 installation
for compilation. Newer compilers have dropped support for the Java 1.5 target.
Use the Maven wrapper or a Maven version accepted by the [parent POM](pom.xml).

```sh
./mvnw -pl core -Dtest=NumberTest test  # Example focused test
./mvnw clean test                      # Core and integration tests
./mvnw verify                          # Includes public API compatibility checks
```

Run the affected tests while developing and the full suite before submitting
code changes. Animal Sniffer checks Java API usage during `test`. Run `verify`
when changing public APIs to check source and binary compatibility with japicmp.

To test on a newer runtime, keep Maven on JDK 8 and point Surefire at the
other Java executable with `./mvnw test -Djvm=/path/to/jdk/bin/java`.
See the [CI workflow](.github/workflows/ci.yml) for the current test matrix.
