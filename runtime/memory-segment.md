# 内存段对齐

演示 [SegmentAlign.java](../demos/src/SegmentAlign.java)，输出 [SegmentAlign.txt](../demos/transcripts/SegmentAlign.txt)。`MemorySegment` 从 JDK 22 起在 `java.lang.foreign`。本机编译用的是 JDK 17，所以这个类不调用它，也不读取本机地址。它用固定的基址和偏移把两件事固定下来：偏移必须是布局对齐的倍数；段自己的最大对齐小于布局时，偏移为 0 也不够。

区域关掉以后不能再读，是另一件事，见 [外部函数和内存](foreign-function.md#区域关闭以后不能再读)。

## 偏移必须是对齐的倍数

基址 16、布局按 8 字节对齐时，偏移 0 和 8 可读，偏移 4 不行。`16+4` 不是 8 的倍数。真实 API 在这里抛出 `IllegalArgumentException`。

本次运行：

```text
场景1 偏移必须是对齐的倍数
基址=16 段对齐=8 布局对齐=8 偏移=0 允许=true
基址=16 段对齐=8 布局对齐=8 偏移=4 允许=false
基址=16 段对齐=8 布局对齐=8 偏移=8 允许=true
```

`ValueLayout.JAVA_LONG` 的对齐是 8。偏移写成 4，即使段本身按 8 对齐，这一次读取也不成立。

## 段的最大对齐小于布局时偏移为零也不够

`MemorySegment.ofArray` 包出来的字节数组段，最大对齐是 1。布局要对齐到 8 时，偏移 0 仍然失败，因为段提供不了这么高的对齐。基址碰巧是 16 的倍数也不够，限制来自段，不来自这次偏移。

```text
场景2 段的最大对齐小于布局时偏移为零也不够
基址=16 段对齐=1 布局对齐=8 偏移=0 允许=false
原因=段的对齐小于布局
```

要按 8 字节读 long，得用分配时就声明了对齐的本地段，不能拿字节数组段顶上。对齐失败和区域已关闭是两种拒绝，不要看成同一种异常。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `MemorySegment`、`ValueLayout` | https://github.com/openjdk/jdk 的 `java.base` 中 `java/lang/foreign` |
| JEP 454 | https://openjdk.org/jeps/454 |
