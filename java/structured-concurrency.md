# 结构化并发

演示 [StructuredScope.java](../demos/src/StructuredScope.java)，输出 [StructuredScope.txt](../demos/transcripts/StructuredScope.txt)。本机编译用的是 JDK 17，`StructuredTaskScope` 要到 JDK 21 才作为预览 API 出现，所以这个类不调用它。它用一个作用域对象把两件事的顺序固定下来：子任务失败时同级被取消，`join` 返回时作用域里已经没有还在跑的子任务。

裸着 `new Thread` 或把任务丢进另一个线程池，子任务的生命周期和这次调用分开。调用方返回之后，那个任务还可以继续写。结构化并发把 fork 出去的任务收进当前作用域，`join` 之前它们要结束。

## 子任务失败会取消同级

`parse` 失败。作用域记下失败的名字，运行中的计数回到 0。后面的 `load` 已经不再继续，打印的是被取消，不是完成。`join` 带着 `parse` 的失败返回，此时运行中仍是 0。`join` 之后再 `fork` 会被拒绝。

本次运行：

```text
场景1 子任务失败会取消同级
fork parse 运行中=1
parse 失败 运行中=0
fork load 运行中=1
load 被取消 运行中=0
join 失败于 parse 运行中=0
join 之后再 fork 被拒绝: true
```

取消的是还没做完的同级，不是把失败藏进一个没人看的线程。`join` 是这次调用看到失败的地方。

## join 成功时子任务已经结束

`read` 和 `write` 都完成以后才 `join`。返回时运行中是 0。调用方往下走的时候，这两个子任务已经不在跑。

```text
场景2 全部成功才从 join 返回
fork read 运行中=1
read 完成 运行中=0
fork write 运行中=1
write 完成 运行中=0
join 成功 运行中=0
```

## 不加入作用域的任务还在外面

不放进作用域的任务没有人 `join`。父任务可以先返回，写审计的那一步仍然标着还在跑。这就是结构化并发要收住的那种泄漏：方法已经结束，副作用还在另一个线程里继续。

```text
场景3 不加入作用域的任务
父任务返回
写审计 仍在跑，没有人 join 它
```

虚拟线程改变的是谁在跑这些任务，见 [虚拟线程](virtual-threads.md)。传给这次调用、调用结束就消失的值，见 [作用域值](scoped-values.md#绑定只在这次调用里)。任务被线程池拒绝的顺序仍在 [并发](concurrency.md)。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `StructuredTaskScope`（JDK 21 起预览） | https://github.com/openjdk/jdk 的 `java.base` 中 `java/util/concurrent/StructuredTaskScope.java` |
| JEP 453 | https://openjdk.org/jeps/453 |
