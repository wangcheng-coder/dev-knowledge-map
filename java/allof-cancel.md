# allOf 的取消

演示 [AllOfCancel.java](../demos/src/AllOfCancel.java)，输出 [AllOfCancel.txt](../demos/transcripts/AllOfCancel.txt)。`CompletableFuture.allOf` 等一组子任务都结束。这个类不另开线程，所以输出里没有会变的线程号。取消组合和子任务失败是两件分开的事：取消 `allOf` 不会把子任务标成取消；一个子任务先失败时，`allOf` 还要等其余子任务结束，才把异常交出来。

结构化并发里失败会取消同级，见 [结构化并发](structured-concurrency.md#子任务失败会取消同级)。`allOf` 没有那一步。

## 取消组合不会取消子任务

`allOf` 返回的是另一个 `CompletableFuture`。对它 `cancel(true)`，取消的是这个组合。两个子任务的 `isCancelled` 仍是 false，之后还能 `complete`，`join` 得到 `ok`。

`cancel` 的参数表示要不要打断正在跑的任务。子任务如果是自己 `new` 出来、还没绑到线程上的，没有可以打断的东西。就算子任务正在另一个线程里跑，`allOf` 的取消也不会顺着引用去调子任务的 `cancel`。

本次运行：

```text
场景1 取消组合不会取消子任务
allOf 取消=true
allOf 已取消=true
子任务A 已取消=false
子任务B 已取消=false
子任务A 完成=true
子任务B 完成=true
子任务A 结果=ok
子任务B 结果=ok
```

要停掉子任务，得自己留着那些引用，逐个 `cancel`。只取消 `allOf`，组合等不到结果，子任务还在写。

## 一个失败还要等其余任务

一个子任务先 `completeExceptionally` 时，另一个还没结束，`allOf` 的 `isDone` 仍是 false。这时去 `join`，调用会停在还没结束的那个子任务上。等它也 `complete` 之后，`allOf` 才以异常结束，原因是先前的 `boom`。

```text
场景2 一个失败还要等其余任务
失败后 allOf 已完成=false
子任务B 已完成=false
子任务B 完成=true
子任务B 结果=ok
allOf 已异常=true
allOf 原因=boom
```

失败不会让兄弟任务停下来。兄弟任务仍会把自己的结果写完。异常要等这一组都有了结果才从 `allOf` 上抛出。线程池拒绝任务的顺序仍在 [并发](concurrency.md)。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `CompletableFuture.allOf` | https://github.com/openjdk/jdk 的 `java.base` 中 `java/util/concurrent/CompletableFuture.java` |
