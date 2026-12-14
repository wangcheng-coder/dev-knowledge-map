# 作用域值

演示 [ScopedBinding.java](../demos/src/ScopedBinding.java)，输出 [ScopedBinding.txt](../demos/transcripts/ScopedBinding.txt)。本机编译用的是 JDK 17，`ScopedValue` 要到 JDK 21 才作为预览 API 出现，JDK 25 的 JEP 506 才把它定成正式 API，所以这个类不调用它。它用一层绑定把四件事的顺序固定下来：这次调用里面读得到，离开以后就没有了；嵌套重绑只盖住内层；结构化子任务看得见，线程池任务看不见；`ThreadLocal` 忘了 `remove` 会留给下一个任务。

`ScopedValue.where(key, value).run(...)` 把值绑在这次 `run` 上。`run` 里面直接或间接调用的代码可以 `get`。没有 `set`。`run` 正常返回或抛出以后，绑定被拆掉。还没有绑定就 `get`，抛出 `NoSuchElementException`。

## 绑定只在这次调用里

进入前没有绑定，读取失败。进入之后深度是 1，绑定是 `request-1`。处理中和同一次调用里的子任务读到的都是 `request-1`。离开后深度回到 0，再读仍然失败。

本次运行：

```text
场景1 绑定只在这次调用里
进入前 读取失败 未绑定
进入 深度=1 绑定=request-1
处理中 读到=request-1
同一次调用里的子任务 读到=request-1
离开 深度=0 绑定=无
离开后 读取失败 未绑定
```

这次调用结束以后，同一个线程也读不到刚才的值。绑定跟着 `run` 走，不跟着这根线程一直留着。演示里的 `finally` 在返回时把上一层绑定放回去。真实的 `run` 在正常返回或抛出时都会拆掉绑定。

## 嵌套重绑只盖住内层

外层先绑 `request-1`。内层再绑 `request-2`，内层读到的是 `request-2`。内层离开以后深度回到 1，外层读到的还是 `request-1`。外层自己看见的绑定没有被内层改掉。再离开外层，绑定又没了。

```text
场景2 嵌套重绑只盖住内层
进入 深度=1 绑定=request-1
外层 读到=request-1
进入 深度=2 绑定=request-2
内层 读到=request-2
离开 深度=1 绑定=request-1
内层结束 读到=request-1
离开 深度=0 绑定=无
```

要换成另一个值，只能再开一层 `where`。这一层结束，外面的值还在。调用方不能在中途把自己正在用的绑定改掉。

## 线程池任务不继承这次绑定

结构化子任务和这次 `run` 用的是同一份绑定，所以它读到 `request-9`。线程池任务拿的是另一份还没有绑定的作用域，读取失败。`StructuredTaskScope` 叉出去的子线程会继承父线程的作用域值，并且要在 `join` 之后才让 `run` 返回，绑定这时才拆掉。`ForkJoinPool` 这一类线程池保证不了子任务会在父作用域结束前退出，所以不继承。

作用域结束以后，后续任务再读，仍然失败。

```text
场景3 线程池任务不继承这次绑定
进入 深度=1 绑定=request-9
结构化子任务 读到=request-9
线程池任务 读取失败 未绑定
离开 深度=0 绑定=无
作用域结束后的后续任务 读取失败 未绑定
```

子任务要在 `join` 前结束，见 [结构化并发](structured-concurrency.md#子任务失败会取消同级)。谁在跑这些任务，见 [虚拟线程](virtual-threads.md)。

## 线程本地忘了 remove

同一根工人先跑任务 A，写下 `alice`。A 读到 alice。A 返回时没有 `remove`。任务 B 还在这根工人上，读到的仍是 alice。B 做了 `remove` 之后，任务 C 读到的才是无。

```text
场景4 线程本地忘了 remove
任务A 读到=alice
任务B 读到=alice
任务B remove
任务C 读到=无
```

`ThreadLocal` 可以在调用栈的任何地方 `set`，值会留在这根线程上，直到有人 `remove`。作用域值没有这种留下：场景 1 离开以后再读就已经失败。线程池拒绝任务的顺序仍在 [并发](concurrency.md)。

## 源码入口

| 内容 | 地址 |
| --- | --- |
| `ScopedValue`（JDK 25 起正式，JDK 21 起预览） | https://github.com/openjdk/jdk 的 `java.base` 中 `java/lang/ScopedValue.java` |
| JEP 506 | https://openjdk.org/jeps/506 |
