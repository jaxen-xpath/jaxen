# jaxen

[![Maven Central](https://img.shields.io/maven-central/v/jaxen/jaxen.svg?label=Maven%20Central)](https://search.maven.org/search?q=g:%22jaxen%22%20AND%20a:%22jaxen%22)

The Jaxen XPath Engine for Java

Jaxen is an open source XPath 1.0 library written in Java.
It is adaptable to many different object models, including
DOM, XOM, dom4j, and JDOM. It is also possible to write
adapters that treat non-XML trees such as compiled Java byte code
or Java beans as XML, thus enabling you to query these trees with XPath too.

Development builds require Java 7 or later.
The current release, *2.1.0*, runs on Java 5 or later.
If you're still using Java 1.4 or earlier, try Jaxen 1.2.0. 
If you're still using Java 1.3 or earlier, try Jaxen 1.1.6.
There are bug fixes in 2.0.x that are not available in earlier releases,
and these will not be backported unless someone funds that work,
so if you really need support for older JDKs budget accordingly.

## Adding Jaxen to your build

Jaxen's Maven group ID is `jaxen` and its artifact ID is `jaxen`. To add a dependency on jaxen using Maven, add this `dependency` element to your pom.xml:

```xml
<dependency>
  <groupId>jaxen</groupId>
  <artifactId>jaxen</artifactId>
  <version>2.1.0</version>
</dependency>
```

To add a dependency using Gradle:

```gradle
dependencies {
  implementation 'jaxen:jaxen:2.1.0'
}
```

## Building from Source

To build Jaxen from source, use a JDK that supports the Java 7 compiler target, such as JDK 8 or 17. CI compiles with JDK 8. Use the included Maven wrapper or Maven 3.6.3+.

```bash
# Using Maven wrapper (recommended)
./mvnw clean test

# Or using system Maven if installed
mvn clean test
```

## Reproducible Builds

Jaxen supports [Maven reproducible builds](https://maven.apache.org/guides/mini/guide-reproducible-builds.html).
This means that building the same source code multiple times will produce bit-for-bit identical artifacts,
enabling better security and verification of releases.

To verify that builds are reproducible, you can run the included verification script:

```bash
./verify-reproducible-build.sh
```

The reproducible build timestamp is configured in the `project.build.outputTimestamp` property in the main `pom.xml`.


## Development and API Compatibility

Jaxen includes comprehensive automated API compatibility checking:

1. **Java API Compatibility**: Uses Animal Sniffer to ensure code only uses APIs available in Java 7
2. **Jaxen API Protection**: Uses Japicmp to detect breaking changes to jaxen's own public API

This dual approach helps maintain backward compatibility and prevents accidental introduction of breaking changes.

See [API_COMPATIBILITY.md](API_COMPATIBILITY.md) for detailed information about the API compatibility checking system.
