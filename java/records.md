# 记录类

演示 [RecordEquals.java](../demos/src/RecordEquals.java)，输出 [RecordEquals.txt](../demos/transcripts/RecordEquals.txt)。记录类按组件生成 `equals` 和 `hashCode`。两个 `Point(1, 2)` 组件相同就相等，它们仍是两个对象。数组组件比的是引用。列表组件如果在记录外面被改掉，哈希会跟着变。

## 数组组件按引用比较

`Label` 的第二个组件是 `int[]`。两份数组都是 `{1, 2}`，`Arrays.equals` 为 true，两条记录的 `equals` 仍是 false。组件放进同一个数组引用时，`equals` 才为 true。整数组件没有这个问题：两个 `Point(1, 2)` 的 `equals` 和 `hashCode` 都一致。

本次运行：

```text
相同组件 equals=true 同一对象=false
相同组件 hash 相等=true
数组内容相同 equals=false Arrays.equals=true
同一数组引用 equals=true
```

生成的 `equals` 对数组调用的是 `Objects.equals`，它看引用，不看元素。要按元素比较，就不要把数组直接放进组件；自己写的类型要在 `equals` 和 `hashCode` 里调用 `Arrays.equals` 和 `Arrays.hashCode`。

## 列表组件被改以后哈希会变

`Bag` 的组件是一个 `ArrayList`。列表里只有 `"x"` 时，记录的 hash 是 151。再往同一个列表里加 `"y"`，记录持有的还是原来那个引用，hash 变成 4802。

```text
改列表前 hash=151
改列表后 hash=4802 变了=true
```

`HashMap` 放入时用当时的哈希选桶，查找时用现在的哈希选桶。哈希变了，查找走另一只桶，条目还在原来的桶里。记录的组件引用可以是 final 的，引用指向的列表仍然能改。普通对象改了参与哈希的字段，是同一件事，见 [语言与类型](language.md#哈希键的字段不能再改)。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| 记录类的 `equals` 和 `hashCode` | https://github.com/openjdk/jdk 的 `java.base` 中 `java/lang/runtime/ObjectMethods.java` |
| JEP 395 | https://openjdk.org/jeps/395 |
