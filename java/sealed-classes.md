# 密封类

演示 [SealedExhaustiveness.java](../demos/src/SealedExhaustiveness.java)，输出 [SealedExhaustiveness.txt](../demos/transcripts/SealedExhaustiveness.txt)。`sealed` 把可以直接继承或实现的类型写在 `permits` 里。这份名单在编译期是封闭的。许可类型用 `final` 收口之后不能再往下派生子类。标成 `non-sealed` 会把封闭重新打开。

## 许可类型没有全覆盖

`Shape` 许可 `Circle`、`Rect` 和 `OpenMark`。演示里的分支只把 `Circle` 和 `Rect` 分开写。对照 `getPermittedSubclasses()`，还剩下 `OpenMark`。新增一个直接许可类型时，没有穷尽检查的分支不会自动改。`Circle` 是 `final`，这一支不能再长出子类。

本次运行：

```text
Circle 是 final: true
OpenMark 仍是 sealed: false
只处理 Circle 和 Rect 时，许可列表里还剩下: OpenMark
圆 r=3
矩形 2x4
```

`permits` 里多一个类型，所有打算穷尽的分支都要补上这一支。漏掉的名字留在许可列表里，不会在运行时变成编译错误。

## non-sealed 会重新打开继承

`OpenMark` 标了 `non-sealed`，`isSealed()` 是 false。`Stamp` 实现它，`ExtraStamp` 再继承 `Stamp`。这两步都不用改 `Shape` 的 `permits`。

`covered` 用 `instanceof Stamp` 接住这一支。`ExtraStamp` 也是 `Stamp`，所以走进同一支。打印出来的运行时类名是 `ExtraStamp`，它并不在 `Shape` 的许可列表里。

```text
Stamp 走进 Stamp 分支 text=ok
ExtraStamp 走进 Stamp 分支 text=extra
```

密封类型收住的是直接许可名单。`non-sealed` 下面还可以继续继承。调用方如果把这一支当成封闭集合，新的子孙类会走进已经写好的那一支。哈希键的字段不能再改，见 [语言与类型](language.md#哈希键的字段不能再改)。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `Class.getPermittedSubclasses`、`isSealed` | https://github.com/openjdk/jdk 的 `java.base` 中 `java/lang/Class.java` |
| JEP 409 | https://openjdk.org/jeps/409 |
