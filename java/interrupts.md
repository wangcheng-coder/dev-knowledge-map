# 中断

演示 [InterruptFlag.java](../demos/src/InterruptFlag.java)，输出 [InterruptFlag.txt](../demos/transcripts/InterruptFlag.txt)。线程在 `sleep` 里被打断。`sleep` 的等待时间是 60 秒，中断在它结束之前到达，所以打印顺序是固定的。

## 抛出异常时标记已经被清掉

`Thread.interrupt()` 只把目标线程的中断标记设上，自己不抛异常。`sleep`、`wait`、可中断的 `join` 发现标记之后做两件事：抛出 `InterruptedException`，并把标记清成 false。捕获异常的那一行看到的 `isInterrupted()` 已经是 false。

如果这里把异常吃掉，又不把标记设回去，调用方和线程池都看不到这次中断。线程池的 `shutdownNow` 靠这个标记通知正在跑的任务。任务清掉标记又继续循环，池会以为任务还不愿停。

恢复的办法是在捕获之后调用 `Thread.currentThread().interrupt()`。它只把标记设回 true。

## 读标记的两个方法不一样

`isInterrupted()` 只读，不清。`Thread.interrupted()` 是静态方法，读的是当前线程，并且把标记清掉。这次演示在恢复标记之后立刻调用它，所以返回 true，随后 `isInterrupted()` 又是 false。

本次运行：

```text
sleep 抛出 InterruptedException，标记仍为 false
调用 interrupt() 之后，标记为 true
Thread.interrupted() 返回 true，之后标记为 false
```

捕获 `InterruptedException` 只说明这一次等待被打断了。标记要不要继续往外传，由捕获它的代码决定。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `Thread.interrupt`、`sleep` | https://github.com/openjdk/jdk 的 `java.base` 中 `java/lang/Thread.java` |
| 线程池如何把中断传给任务 | https://github.com/openjdk/jdk 的 `java.base` 中 `java/util/concurrent/ThreadPoolExecutor.java` |
