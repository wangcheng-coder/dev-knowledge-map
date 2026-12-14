# Optional

演示 [OptionalMisuse.java](../demos/src/OptionalMisuse.java)，输出 [OptionalMisuse.txt](../demos/transcripts/OptionalMisuse.txt)。`Optional` 表示这个方法这一次可能没有值。它不是把每一个 null 都包起来的容器。

## orElse 会先把参数算出来

`orElse` 的参数在进入方法之前就已经算完。值已经在盒子里时，备用调用仍然发生。`orElseGet` 收的是一个供应函数，只有空的时候才调用它。

本次运行：

```text
已有值时 orElse(load()) 仍执行 load，次数=1 结果=ready
已有值时 orElseGet(load) 不执行 load，次数=0 结果=ready
空值时 orElseGet 才执行 load，次数=1 结果=loaded
```

备用动作如果会查库、打远程或者打日志，写成 `orElse(load())` 就会在有值时也做一遍。这种动作放到 `orElseGet` 里。

## get 和 of(null) 直接抛异常

`Optional.empty().get()` 在没有值时抛 `NoSuchElementException`。先 `isPresent` 再 `get`，判断和取值分成两处，有人删掉判断之后异常就从 `get` 出来。没有值时要给出的结果，用 `orElse`、`orElseGet` 或 `orElseThrow` 写在同一处。

`Optional.of` 要求参数不是 null。传入 null 立刻抛 `NullPointerException`，盒子还没建出来。可能是 null 的引用用 `ofNullable`：null 变成 empty，不是一个装着 null 的盒子。

```text
空 Optional 上 get() 抛出 NoSuchElementException
Optional.of(null) 抛出 NullPointerException
ofNullable(null) 是 empty: true
```

## map 返回 null 等于没有值

`map` 的函数如果返回 null，结果是 empty，不会得到一个装着 null 的 Optional。后面的 `map` 不会再执行。函数自己也可能没有结果时，用 `flatMap`，让它直接返回 Optional。

空的时候给出默认字符串，用 `orElse`，不要先 `get`。

```text
map 里返回 null 会变成 empty: true
空值用 orElse 得到 anonymous
```

字段、方法参数和集合元素不要改成 Optional。Optional 不是稳定的序列化形状，调用方每一层都要拆盒。没有值的集合用空列表。一个方法要不要用 Optional 作返回值，只看这个方法自己的合同。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `Optional.of`、`ofNullable`、`orElse`、`orElseGet`、`map` | https://github.com/openjdk/jdk 的 `java.base` 中 `java/util/Optional.java` |
