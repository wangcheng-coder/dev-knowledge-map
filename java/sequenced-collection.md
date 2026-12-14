# 有序集合

演示 [SequencedPitfalls.java](../demos/src/SequencedPitfalls.java)，输出 [SequencedPitfalls.txt](../demos/transcripts/SequencedPitfalls.txt)。`SequencedCollection` 从 JDK 21 开始是正式 API，`List`、`Deque` 和 `SortedSet` 都带上了它。本机编译用的是 JDK 17，所以这个类不调用它。它用一份名单和反转视图把三件事固定下来：在反转视图的开头插入，写回的是原列表的末尾；空列表取第一个会失败；不可改的列表不能插入。

`reversed()` 返回的是原集合的视图，不是拷贝。视图上的 `addFirst` 就是原集合的 `addLast`，视图上的 `getFirst` 就是原集合的 `getLast`。改视图就是改原集合。

## 反转视图会改到原列表

原列表是 `a,b`。反转视图读出来是 `b,a`。在反转视图的开头插入 `c` 之后，视图变成 `c,b,a`，原列表变成 `a,b,c`。`c` 加在原列表的末尾，所以它出现在反转视图的开头。

本次运行：

```text
场景1 反转视图会改到原列表
原列表 a,b
反转视图 b,a
反转视图开头插入 c
反转视图 c,b,a
原列表 a,b,c
```

把 `reversed()` 的结果放进另一个变量，并不等于复制了一份。之后无论改哪一边，两边一起变。要留一份当时的顺序，得自己拷贝元素。列表组件被外面改掉以后哈希会变，是同一类问题，见 [记录类](records.md#列表组件被改以后哈希会变)。

## 空列表和不可改列表

空列表没有第一个元素。`getFirst` 和 `getLast` 抛出 `NoSuchElementException`，演示把它印成「失败 没有元素」。

`List.of`、`Arrays.asList` 和 `Collections.unmodifiableList` 可以读第一个元素，不能 `addFirst`。默认实现会抛出 `UnsupportedOperationException`。`ArrayList` 和 `ArrayDeque` 才真正把元素插到两端。`SortedSet` 的顺序由比较器决定，调用 `addFirst` 也会拒绝。

```text
场景2 空列表取第一个
getFirst 失败 没有元素
场景3 不可改列表不能插入
addFirst 失败 不支持
```

遇到只给了 `List` 的旧接口时，不要假设两端都能插。先看这个实现有没有覆盖 `addFirst`，空的时候用 `isEmpty` 而不是直接 `getFirst`。映射的顺序是另一套：已有的键再放到开头会挪位置，空映射的第一个条目是空，见 [有序映射](sequenced-map.md#已有的键放到开头会挪位置)。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `SequencedCollection`（JDK 21 起） | https://github.com/openjdk/jdk 的 `java.base` 中 `java/util/SequencedCollection.java` |
| JEP 431 | https://openjdk.org/jeps/431 |
