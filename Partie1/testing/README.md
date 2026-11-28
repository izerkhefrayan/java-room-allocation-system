# Project tests

This directory contains a dependency-free test harness for the project.
It compiles the production sources and tests into a temporary directory, then
runs the test suite. No project source, build output, or dependency files are
changed.

From the repository root, compile and run the tests directly:

```sh
mkdir -p /tmp/project-tests
javac -d /tmp/project-tests $(find Partie1/src -name '*.java') Partie1/testing/ProjectTests.java
java -cp /tmp/project-tests ProjectTests
```

The tests use explicit assertions and work without JUnit or other libraries.
