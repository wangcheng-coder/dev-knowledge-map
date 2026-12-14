# 有序映射

演示 [SequencedMapOrder.java](../demos/src/SequencedMapOrder.java)，输出 [SequencedMapOrder.txt](../demos/transcripts/SequencedMapOrder.txt)。`SequencedMap` 从 JDK 21 开始是正式 API，`LinkedHashMap` 带上了它。本机编译用的是 JDK 17，所以这个类不调用它。它用一份键的顺序把三件事固定下来：已经在映射里的键再放到开头，会离开原来的位置；反转视图的 `putFirst` 写到原映射的末尾；空映射的第一个条目是空，不抛异常。

列表的 `getFirst` 在空的时候失败，见 [有序集合](sequenced-collection.md#空列表和不可改列表)。映射的 `firstEntry` 不是那一条规则。

## 已有的键放到开头会挪位置

原顺序是 `a,b`。对已经存在的 `b` 调用 `putFirst`，`b` 挪到开头，值改成 9。顺序变成 `b,a`。这不是在开头再插一个同名键，映射里每个键仍然只有一条。

本次运行：

```text
场景1 已有的键放到开头会挪位置
原顺序 a,b
putFirst b
顺序 b,a
第一个 b=9
```

只改值、不改位置，要用原来的 `put`。`putFirst` 和 `putLast` 在键已存在时会把条目搬到那一端。

## 反转视图的开头写到原映射的末尾

反转视图读出来是 `b,a`。在反转视图的开头放入 `c` 之后，视图变成 `c,b,a`，原映射变成 `a,b,c`。`c` 加在原映射的末尾，所以它出现在反转视图的开头。

```text
场景2 反转视图的开头写到原映射的末尾
原顺序 a,b
反转视图 b,a
反转视图 putFirst c
反转视图 c,b,a
原顺序 a,b,c
```

`reversed()` 返回的是视图，不是拷贝。要留一份当时的键顺序，得自己拷贝键。

## 空映射的第一个条目是空

空映射没有条目。`firstEntry` 和 `lastEntry` 返回空，不抛 `NoSuchElementException`。列表的 `getFirst` 才会在没有元素时失败。把映射当成列表来取第一个，会把“没有”看成异常。

```text
场景3 空映射的第一个条目是空
firstEntry=空
```

`pollFirstEntry` 在空映射上也是返回空。要区分没有条目和值为空，先看条目是不是空，再读值。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `SequencedMap`（JDK 21 起） | https://github.com/openjdk/jdk 的 `java.base` 中 `java/util/SequencedMap.java` |
| JEP 431 | https://openjdk.org/jeps/431 |
