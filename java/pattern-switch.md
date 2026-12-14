# 模式匹配的 switch

演示 [PatternSwitchPitfalls.java](../demos/src/PatternSwitchPitfalls.java)，输出 [PatternSwitchPitfalls.txt](../demos/transcripts/PatternSwitchPitfalls.txt)。`switch` 的类型模式在 JDK 21 才成为正式语法，JDK 17 还要加预览参数。本机编译不用预览，所以这个类不写那种 `switch`。它把三件已经定下来的规则按顺序印出来：`null` 不会走进类型分支；父类型写在前面会挡住子类型；`default` 会让新增的许可类型不再变成编译错误。

密封类型的许可名单见 [密封类](sealed-classes.md#许可类型没有全覆盖)。

## null 不会走进类型分支

类型模式不匹配 `null`。选择器是 `null`，又没有 `case null`，也没有 `default`，`switch` 在进入分支之前就抛出 `NullPointerException`。单独写 `case null` 之后，`null` 走进这一支，不会掉进 `Circle`。

`Circle` 仍按类型走进自己的分支。

本次运行：

```text
场景1 null 不会走进类型分支
选择器 null 没有 case null: 失败 空指针
选择器 null 有 case null: 走到 null
选择器 Circle: 走到 Circle
```

`case null, default` 可以把空和其余合在一支。不要以为「有类型分支」就已经接住了空引用。

## 父类型在前会挡住子类型

模式有支配关系。前面的分支已经接住的值，后面的分支就到不了，编译器直接拒绝。`case Shape s` 写在 `case Circle c` 前面时，`Circle` 也是 `Shape`，子类型那一支被挡住。把子类型放在前面，`Circle` 才能走进自己的分支，剩下的 `Shape` 再走进父类型。

```text
场景2 父类型在前会挡住子类型
父类型在前 子类型在后: 编译失败 被挡住
子类型在前 父类型在后: 走到 Circle
```

带 `when` 的分支不支配它后面的分支，因为守卫可能为假。守卫为假时，选择器继续看下一支。只写了守卫、没有无条件分支时，覆盖不算数。

## default 会吞掉新类型

密封类型的分支如果把每个许可类型都写了，可以不写 `default`。这时再增加一个许可类型，这些 `switch` 会编译失败，提醒把新类型补上。

一旦写了 `default`，新增的 `Triangle` 会走进 `default`，编译仍然通过。`when` 守卫也不算把那个类型覆盖完，所以未穷尽仍是 true。

```text
场景3 default 会吞掉新类型
没有 default 时新增 Triangle: 编译失败 未覆盖
有 default 时新增 Triangle: 走到 default
when 守卫不算覆盖: 未穷尽=true
```

想让新增许可类型变成编译错误，就不要用 `default` 把剩下的全部接住。`non-sealed` 下面长出来的子类仍会走进已有的父类型分支，见 [密封类](sealed-classes.md#non-sealed-会重新打开继承)。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| 模式匹配的 `switch`（JDK 21 起正式） | https://github.com/openjdk/jdk 的 `java.base` 中 `java/lang/runtime/SwitchBootstraps.java` |
| JEP 441 | https://openjdk.org/jeps/441 |
