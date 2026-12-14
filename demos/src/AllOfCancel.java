package mapdemo;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * allOf 被取消时，子任务不会跟着变成取消。
 * 一个子任务先失败时，allOf 还要等其余子任务结束，才把异常交出来。
 * 这里不启动线程，输出里没有会变的线程号。
 */
public class AllOfCancel {
    public static void main(String[] args) {
        System.out.println("场景1 取消组合不会取消子任务");
        CompletableFuture<String> left = new CompletableFuture<String>();
        CompletableFuture<String> right = new CompletableFuture<String>();
        CompletableFuture<Void> all = CompletableFuture.allOf(left, right);
        System.out.println("allOf 取消=" + all.cancel(true));
        System.out.println("allOf 已取消=" + all.isCancelled());
        System.out.println("子任务A 已取消=" + left.isCancelled());
        System.out.println("子任务B 已取消=" + right.isCancelled());
        System.out.println("子任务A 完成=" + left.complete("ok"));
        System.out.println("子任务B 完成=" + right.complete("ok"));
        System.out.println("子任务A 结果=" + left.join());
        System.out.println("子任务B 结果=" + right.join());

        System.out.println("场景2 一个失败还要等其余任务");
        CompletableFuture<String> failed = new CompletableFuture<String>();
        CompletableFuture<String> sibling = new CompletableFuture<String>();
        CompletableFuture<Void> both = CompletableFuture.allOf(failed, sibling);
        failed.completeExceptionally(new IllegalStateException("boom"));
        System.out.println("失败后 allOf 已完成=" + both.isDone());
        System.out.println("子任务B 已完成=" + sibling.isDone());
        System.out.println("子任务B 完成=" + sibling.complete("ok"));
        System.out.println("子任务B 结果=" + sibling.join());
        String reason = "无";
        try {
            both.join();
        } catch (CompletionException ex) {
            Throwable cause = ex.getCause();
            reason = cause == null ? "无" : String.valueOf(cause.getMessage());
        }
        System.out.println("allOf 已异常=" + both.isCompletedExceptionally());
        System.out.println("allOf 原因=" + reason);
    }
}
