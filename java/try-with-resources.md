# 资源关闭

演示 [CloseOrder.java](../demos/src/CloseOrder.java)，输出 [CloseOrder.txt](../demos/transcripts/CloseOrder.txt)。块体自己抛异常、关闭再抛异常时，主异常仍是块体里的那一个，关闭异常进 suppressed。那一种已经在 [TryWithResources.java](../demos/src/TryWithResources.java) 里跑过，输出在 [TryWithResources.txt](../demos/transcripts/TryWithResources.txt)，说明在 [语言与类型](language.md)。这一页补的是另外三种：后一个资源没打开成功、块体成功但关闭失败、资源是 null。

## 后一个资源打开失败

`try (Res a = new Res("A", false, false); Res b = new Res("B", true, false))` 从左到右初始化。

1. `new Res("A", ...)` 成功。打印“打开 A”。A 已经是要关闭的资源。
2. `new Res("B", true, ...)` 在构造器里抛出“打开 B 失败”。B 没有完成初始化，所以后面不会对 B 调用 `close`。
3. 块体 `a.work()` 不会执行。初始化失败时，已经初始化成功的资源按声明的反序关闭。这里只有 A，打印“关闭 A”。
4. 传出去的主异常是打开 B 的那个。A 的 `close` 这次没有再抛，所以 suppressed 的个数是 0。若 A 的 `close` 也抛，那个异常挂在打开 B 的异常上，不会把“谁没打开成功”盖住。

本次运行的前六行：

```text
场景1 后一个资源打开失败，只关已经打开的
打开 A
打开失败 B
关闭 A
主异常: 打开 B 失败
被压制的个数: 0
```

所以不能写成“进了 try 就一定两个都关”。没构造完的那个资源不存在，只关已经拿到的。

## 块体成功时，关闭异常自己成为主异常

第二个场景只有 C，块体正常返回，`close` 抛出“关闭 C 失败”。没有更早的异常可以当主异常，这个关闭异常就是抛给 `catch` 的那一个。suppressed 仍是 0。

```text
场景2 块体成功，关闭失败成为主异常
打开 C
使用 C
关闭 C
主异常: 关闭 C 失败
被压制的个数: 0
```

这和第一种演示不同。第一种是块体先失败，关闭失败只能附加。这里没有块体异常，调用方看到的就是关闭失败。

## null 不会被关闭

第三个场景声明 `Res ignored = null`。try-with-resources 对 null 不调用 `close`，块体照常执行。输出里没有“关闭”。

```text
场景3 null 资源不会被关闭
块体看到资源为 null
场景3结束，没有关闭打印
```

变量可以是 null，关闭列表里会跳过它。不要靠 `close` 里的空判断来代替这个规则：null 根本不会进 `close`。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `AutoCloseable`、`try-with-resources` 的语言规则 | https://github.com/openjdk/jdk 的 `java.base` 中 `java/lang/AutoCloseable.java` |
| `javac` 展开 try-with-resources | https://github.com/openjdk/jdk 的 `src/jdk.compiler` |
