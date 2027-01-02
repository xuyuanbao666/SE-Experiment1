<h1 align="center">Git &amp; SonarJava lab</h1>

<p align="center">Trace a change through Git, then check a Java refactor with boundary tests and SonarJava rule S1126.</p>

<p align="center">
  <a href="src/Grade.java">Grade function</a> &nbsp;·&nbsp; <a href="analysis/src/test/java/GradeRuleTest.java">Rule test</a> &nbsp;·&nbsp; <a href="https://github.com/xuyuanbao666/SE-Experiment1/actions/workflows/experiment.yml">CI runs</a> &nbsp;·&nbsp; <a href="README.md">简体中文</a>
</p>

<p align="center">
  <img src="docs/readme/grade.svg" width="100%" alt="Scores below 0 or above 100 are rejected. Valid scores from 60 to 100 pass.">
</p>

## What changed?

The grade function accepts integers from 0 to 100 and passes students at 60. A redundant boolean branch was replaced by `return score >= 60;` after range validation. The [implementation](src/Grade.java) and [behavior test](tests/GradeTest.java) are short enough to compare side by side.

## Read the history

Use a full Git clone for this step. Inspect the change to [experiment1.txt](experiment1.txt) and compare it with the [remote README edit](https://github.com/xuyuanbao666/SE-Experiment1/commit/011154c8ad5cb7e182d4fd197f172b30266f4207).

```sh
git log --all --graph --oneline -- experiment1.txt README.md
git diff 7c011fa 6f8d566 -- experiment1.txt
```

Look for `Feature update on dev branch.` in the diff.

## Check behavior with JDK 17

```sh
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes src/Grade.java tests/GradeTest.java
java -cp build/classes GradeTest
```

The expected output is `101 valid scores and 2 invalid scores passed`. The test compares all valid scores and expects exceptions for −1 and 101.

## Check the rule with JDK 21 and Maven

```sh
mvn -B -ntp -f analysis/pom.xml test
```

[GradeRuleTest](analysis/src/test/java/GradeRuleTest.java) uses SonarJava to expect one S1126 finding in the original method and none in the refactored file. It checks one rule offline. A full SonarQube scan needs a separate server, scanner and credentials. The project-wide quality gate has not been measured.

## License

The original Java implementation, regression tests, rule verification examples and lab notes are covered by the [MIT License](LICENSE).

SonarJava, JUnit, Maven and other external components retain their own licenses. Course materials supplied by others are outside this grant.

### Static analysis dependencies

The [Maven module](analysis/pom.xml) resolves the following components in test scope. No copies of these JARs are shipped in this repository. You can run the Java behavior checks independently.

| Test dependency | Declared terms |
| --- | --- |
| `java-checks` and `java-checks-testkit` 8.46.0.59609 | The [parent POM](https://repo.maven.apache.org/maven2/org/sonarsource/java/java/8.46.0.59609/java-8.46.0.59609.pom) identifies [SSALv1](https://www.sonarsource.com/license/ssal/), which includes a non-competitive purpose condition |
| `sonar-plugin-api` 14.2.0.5584 | [LGPLv3](https://repo.maven.apache.org/maven2/org/sonarsource/api/plugin/sonar-plugin-api/14.2.0.5584/sonar-plugin-api-14.2.0.5584.pom) |
| `junit-jupiter` 5.11.4 | [EPL 2.0](https://www.eclipse.org/legal/epl-2.0/) |

The project MIT license leaves these terms intact. Check each version and intended use before embedding analyzers in products, services or redistributable bundles.
