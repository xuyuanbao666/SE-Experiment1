<h1 align="center">软件工程实验一 · Git 与 SonarQube</h1>

<p align="center">从一次 Java 成绩判定重构出发，沿 Git 历史查看改动，再用行为测试和静态规则验证结果。</p>

<p align="center">
  <a href="src/Grade.java">成绩函数</a> &nbsp;·&nbsp; <a href="analysis/src/test/java/GradeRuleTest.java">规则测试</a> &nbsp;·&nbsp; <a href="https://github.com/xuyuanbao666/SE-Experiment1/actions/workflows/experiment.yml">检查记录</a> &nbsp;·&nbsp; <a href="README.en.md">English</a>
</p>

<p align="center">
  <img src="docs/readme/grade.svg" width="100%" alt="成绩边界。0 至 59 分不通过，60 至 100 分通过，负 1 和 101 均为非法输入。">
</p>

**先看边界。** 59 不通过，60 通过，−1 和 101 应当抛出异常。行为测试回答“结果有没有变”，静态检查回答“多余的分支是否还在”。

| 想验证什么 | 需要准备 | 成功标志 |
| --- | --- | --- |
| 文件何时变化 | Git 与完整提交历史 | 能找到 dev 分支增加的那一行 |
| 成绩判定是否等价 | JDK 17 | 101 个合法输入结果一致，2 个越界值被拒绝 |
| 布尔返回值能否简化 | JDK 21 与 Maven | 旧方法命中一次 S1126，修正后为零 |

## 1. 核对 Git 历史

| 历史节点 | 观察 |
| --- | --- |
| [7c011fa](https://github.com/xuyuanbao666/SE-Experiment1/commit/7c011fad96b62b5ef8497bcbcc7738684449cb7e) | 增加实验文本 |
| [011154c](https://github.com/xuyuanbao666/SE-Experiment1/commit/011154c8ad5cb7e182d4fd197f172b30266f4207) | 远程修改 README |
| [6f8d566](https://github.com/xuyuanbao666/SE-Experiment1/commit/6f8d5664b3c3ce3cdbb8644b76f30039fe136cda) | 提交说明记录了 dev 分支的修改，文本新增一行 |

```sh
git fetch origin
git log --all --graph --oneline -- experiment1.txt README.md
git diff 7c011fa 6f8d566 -- experiment1.txt
```

预期差异中出现 `Feature update on dev branch.`。用 `git status -sb` 检查当前分支与远端的关系。单独执行 fetch 后，工作区文件保持原状。

如果下载的是源码 ZIP，文件里不包含提交历史。做第一步时请用完整的 Git 克隆。后两步可以直接在源码目录进行。

## 2. 代码检查与一次修正

练习目标是将 0 至 100 的成绩判定为通过或未通过，超出范围的输入应抛出异常。下面的初稿在通过分支和失败分支直接返回布尔常量。

```java
if (score >= 60) {
    return true;
} else {
    return false;
}
```

[修正后](src/Grade.java) 保留输入范围校验，直接返回 `score >= 60`。判定部分从一个条件分支减到零个。用 [GradeTest](tests/GradeTest.java) 逐一比较全部 101 个有效成绩，再检查 −1 和 101 两个非法值。

```sh
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes src/Grade.java tests/GradeTest.java
java -cp build/classes GradeTest
```

预期输出为 `101 valid scores and 2 invalid scores passed`，也可查看 [GitHub Actions 运行记录](https://github.com/xuyuanbao666/SE-Experiment1/actions/workflows/experiment.yml)。

## 3. 用 SonarJava 复现一条规则

[2026-12-29 检查记录](https://github.com/xuyuanbao666/SE-Experiment1/actions/runs/52451823240) 同时通过行为测试和两项静态规则断言。行为测试使用 JDK 17。规则测试使用 JDK 21、Maven 和 SonarJava 8.46.0.59609，直接运行 Java 规则 S1126，检查可以用一次返回代替的布尔条件分支。

```sh
mvn -B -ntp -f analysis/pom.xml test
```

[规则测试](analysis/src/test/java/GradeRuleTest.java) 要求旧方法在 `// Noncompliant` 标注的行恰好产生一条报告，简化后的文件不产生此规则的报告。标注用于指定预期位置，分析结果由 SonarJava 产生。若删掉初稿中的分支却保留标注，测试也会失败。

| 指标 | 初稿 | 修正后 |
| --- | --- | --- |
| 判定部分显式 if 分支数 | 1 | 0 |
| SonarJava S1126 命中数 | 1 | 0 |
| 0 到 100 的有效输入 | 比较基准 | 101 个结果一致 |
| 非法输入 | 未加入范围校验 | −1 与 101 均被拒绝 |

## 4. 可选的完整 SonarQube 项目扫描

在本机准备 SonarScanner、服务地址和项目权限，通过环境变量配置 `SONAR_HOST_URL` 和 `SONAR_TOKEN`。分别将上述初稿和修正后的判定放在同一方法内，每次重新编译、执行测试，再运行 `sonar-scanner`。保持项目、规则集和扫描版本一致，记录规则、行号、问题数量和质量门禁结果。不要提交令牌、扫描缓存或本机配置。

上述离线规则检查只统计 S1126。完整 SonarQube 项目的问题总数和质量门禁尚未测量。原始的远程编辑练习保留在 Git 历史中。

## 许可范围

本仓库原创的成绩判定代码、回归测试、规则验证示例和实验说明采用 [MIT 许可证](LICENSE)。

SonarJava、JUnit、Maven 和其他外部组件使用各自的许可。课程提供方的材料不包含在本授权中。

### 静态分析组件的适用条件

[分析模块](analysis/pom.xml) 通过 Maven 在测试阶段取得下列组件。仓库中没有分发这些 JAR。成绩判定的纯 Java 行为测试可以单独运行。

| 测试依赖 | 核对到的许可 |
| --- | --- |
| `java-checks` 与 `java-checks-testkit` 8.46.0.59609 | [SonarJava 父 POM](https://repo.maven.apache.org/maven2/org/sonarsource/java/java/8.46.0.59609/java-8.46.0.59609.pom) 标注 [SSALv1](https://www.sonarsource.com/license/ssal/)，包含非竞争用途条件 |
| `sonar-plugin-api` 14.2.0.5584 | [LGPLv3](https://repo.maven.apache.org/maven2/org/sonarsource/api/plugin/sonar-plugin-api/14.2.0.5584/sonar-plugin-api-14.2.0.5584.pom) |
| `junit-jupiter` 5.11.4 | [EPL 2.0](https://www.eclipse.org/legal/epl-2.0/) |

本项目的 MIT 许可不改变这些依赖的使用条件。若将分析器集成到产品、托管服务或包含依赖的分发包，请先核对对应版本的许可及用途。
