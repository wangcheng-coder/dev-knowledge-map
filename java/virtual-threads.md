# 虚拟线程

演示 [VirtualThreadSchedule.java](../demos/src/VirtualThreadSchedule.java)，输出 [VirtualThreadSchedule.txt](../demos/transcripts/VirtualThreadSchedule.txt)。本机编译用的是 JDK 17，`Thread.ofVirtual()` 要到 JDK 21 才是正式 API，所以这个类不调用它。它用一根载体和四个任务，把两种阻塞的顺序固定下来：在套接字上阻塞会让出载体，在 `synchronized` 里阻塞会钉住载体。

平台线程由操作系统调度。虚拟线程由 JVM 挂到少数平台线程上，挂着它的那一根叫载体。CPU 上同时算的个数不超过载体的个数。等 I/O 的虚拟线程可以很多，这不增加核数。

## 套接字阻塞会让出载体

vt-A 去读套接字，数据还没到。它不再占着载体，载体变成空闲，接着挂上已经就绪的 vt-B。vt-B 只做加法，算完就结束。同一根 carrier-1 再挂回 vt-A，把读到的字节打印出来。中间没有再向操作系统要第二根线程。

本次运行：

```text
场景1 套接字阻塞让出载体
载体 carrier-1 挂上 vt-A
vt-A 读套接字，阻塞并让出 carrier-1
载体 carrier-1 挂上 vt-B
vt-B 算完，结果=2
载体 carrier-1 挂上 vt-A
vt-A 读到字节=8
```

vt-B 的计算没有因为 vt-A 在等套接字而变成两核并行。让出只是把这根载体让给另一个已经就绪的虚拟线程。

## 监视器里阻塞会钉住载体

vt-C 先进入 `synchronized`，然后在监视器里面阻塞。这个阻塞不让出载体。vt-D 已经就绪，但是唯一的载体还挂在 vt-C 上，挂载会被拒绝，所以 vt-D 不能开始。

vt-C 退出监视器之后，钉住结束，载体变为空闲，这才挂上 vt-D。

```text
场景2 synchronized 钉住载体
载体 carrier-1 挂上 vt-C
vt-C 持有监视器后阻塞，钉住 carrier-1
vt-D 已经就绪，载体仍被钉住，所以还没开始
vt-C 退出监视器，放开 carrier-1
载体 carrier-1 挂上 vt-D
vt-D 算完，结果=4
```

不能把“虚拟线程一阻塞就会让出”理解成每一次阻塞。套接字这类阻塞会让出。`synchronized` 里面的阻塞在这个模型里会钉住载体。热路径上如果在监视器里等 I/O，其他虚拟线程会排在这根载体后面。

钉住会不会在某一版 JDK 里消失，以那一版的发行说明为准。这里固定的是演示里的顺序，用来对照两种阻塞。一次调用里 fork 出去的子任务要在 join 前结束，失败时取消同级，见 [结构化并发](structured-concurrency.md#子任务失败会取消同级)。线程池拒绝任务的顺序仍在 [并发](concurrency.md)。中断标记在 [中断](interrupts.md)。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| 虚拟线程与载体（JDK 21 起） | https://github.com/openjdk/jdk 的 `java.base` 中 `java/lang/VirtualThread.java` |
| JEP 444 | https://openjdk.org/jeps/444 |
