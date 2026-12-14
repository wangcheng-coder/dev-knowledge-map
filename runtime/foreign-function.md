# 外部函数和内存

演示 [ForeignArena.java](../demos/src/ForeignArena.java)，输出 [ForeignArena.txt](../demos/transcripts/ForeignArena.txt)。Foreign Function & Memory API 从 JDK 22 起是正式 API，JDK 19 到 21 还是预览。本机编译用的是 JDK 17，所以这个类不调用 `Arena` 和 `Linker`。它把四件事的顺序固定下来：下标按字节算，越界会失败；受限区域不能给别的线程用；区域关掉以后不能再读；本地函数的返回码只是整数，崩溃不会变成 Java 异常。

调用约定本身仍在 [运行时](README.md#链接和进程装载) 那一节。

## 区域关闭以后不能再读

`Arena.ofConfined()` 划出一块本地内存。长度是字节数。在里面写下标 0，读回来是 7。下标 8 已经等于长度，读取失败，真实 API 抛出的是 `IndexOutOfBoundsException`。

受限区域只允许开辟它的那条线程访问。别的线程来读，失败，真实 API 抛出 `WrongThreadException`。`Arena.global()` 才能跨线程，而且不会关掉。

`close` 之后同一下标再读，失败。真实 API 抛出 `IllegalStateException`。关掉的是整块区域里分配出来的段，不是某一个下标。通常把 `Arena` 放进 try-with-resources，离开作用域就释放。资源关闭的顺序见 [资源关闭](../java/try-with-resources.md#后一个资源打开失败)。

本次运行：

```text
场景1 区域关闭以后不能再读
分配 长度=8
写下标 0 值=7
当前线程 读下标 0 =7
当前线程 读下标 8 失败 越界
其他线程 读下标 0 失败 线程不对
关闭区域
当前线程 读下标 0 失败 已关闭
```

段的地址每次分配都会变，所以这里不打印地址。要留的是顺序：先看长度，再看是不是开辟它的线程，最后看区域还开着没有。

## 本地错误不会变成异常

`Linker.downcallHandle` 按函数描述符调用本地函数。返回 0 只是一个整数，不会变成异常，调用方要自己看这个码。

本地代码如果访问了非法地址，进程会停掉。控制权不会回到 Java 的 `catch`。演示只把这件事印出来，不真的把进程打崩。

```text
场景2 本地错误不会变成异常
本地函数返回 0 抛出异常=false
本地函数崩溃 抛出异常=false 控制权没有回到调用方
```

所以本地边界上有两层失败：能返回的错误码，和不能返回的崩溃。前者要检查返回值，后者靠不把非法地址交进去。对齐是另一层：偏移不是布局对齐的倍数，或者段自己的最大对齐更小，读取会失败，见 [内存段对齐](memory-segment.md#偏移必须是对齐的倍数)。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `Arena`、`MemorySegment`、`Linker`（JDK 22 起正式） | https://github.com/openjdk/jdk 的 `java.base` 中 `java/lang/foreign` |
| JEP 454 | https://openjdk.org/jeps/454 |
