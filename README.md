# 软件工程实验一 · Git 与 SonarQube

本实验分两步。先从真实的提交历史区分远程修改和分支修改，再对一段 Java 代码做行为验证与静态分析。

## 1. 核对 Git 历史

| 历史节点 | 观察 |
| --- | --- |
| [7c011fa](https://github.com/xuyuanbao666/SE-Experiment1/commit/7c011fad9) | 增加实验文本 |
| [011154c](https://github.com/xuyuanbao666/SE-Experiment1/commit/011154c8a) | 远程修改 README |
| [6f8d566](https://github.com/xuyuanbao666/SE-Experiment1/commit/6f8d5664b) | 提交说明记录了 dev 分支的修改，文本新增一行 |

```sh
git fetch origin
git log --all --graph --oneline -12
git diff 7c011fa 6f8d566 -- experiment1.txt
```

预期差异中出现 `Feature update on dev branch.`。用 `git status -sb` 检查当前分支与远端的关系。单独执行 fetch 后，工作区文件保持原状。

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

## 3. 在自己的 SonarQube 实例复测

在本机准备 SonarScanner、服务地址和项目权限，通过环境变量配置 `SONAR_HOST_URL` 和 `SONAR_TOKEN`。分别将上述初稿和修正后的判定放在同一方法内，每次重新编译、执行测试，再运行 `sonar-scanner`。保持项目、规则集和扫描版本一致，记录规则、行号、问题数量和质量门禁结果。不要提交令牌、扫描缓存或本机配置。

| 指标 | 初稿 | 修正后 |
| --- | --- | --- |
| 判定部分显式 if 分支数（代码检查） | 1 | 0 |
| SonarQube 问题数和门禁 | 待扫描 | 待扫描 |

仓库未提供 SonarQube 服务的实际扫描报告，表中分支数来自源码。原始远程编辑练习保留在 Git 历史中。
