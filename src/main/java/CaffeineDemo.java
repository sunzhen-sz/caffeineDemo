import com.github.benmanes.caffeine.cache.*;
import com.github.benmanes.caffeine.cache.stats.CacheStats;

import java.util.concurrent.*;
import java.util.*;

public class CaffeineDemo {
    public static void main(String[] args) throws InterruptedException {
        // 1. 创建缓存
        LoadingCache<String, String> cache = Caffeine.newBuilder()
                .maximumSize(3) // 最大缓存 3 个元素
                .expireAfterWrite(2, TimeUnit.SECONDS) // 写入后 2 秒过期
                .recordStats() // 开启统计
                .build(key -> {
                    // 当缓存中没有值时，会调用这里加载数据
                    System.out.println(">>> 缓存未命中，加载 key: " + key);
                    return "value_for_" + key;
                });

        // 2. 初次访问（缓存未命中 -> 触发加载）
        System.out.println("第一次获取: " + cache.get("A"));
        System.out.println("第一次获取: " + cache.get("B"));
        System.out.println("第一次获取: " + cache.get("C"));

        // 3. 再次访问（缓存命中，不会重新加载）
        System.out.println("第二次获取: " + cache.get("A"));
        System.out.println("第二次获取: " + cache.get("B"));

        // 4. 插入超过最大容量的元素，触发淘汰
        System.out.println("第一次获取: " + cache.get("D")); // 会淘汰掉最早的 key

        // 查看缓存中的内容
        System.out.println("当前缓存中的 key: " + cache.asMap().keySet());

        // 5. 等待 3 秒，让缓存过期
        System.out.println("等待 3 秒...");
        Thread.sleep(3000);

        // 访问过期的数据（会触发重新加载）
        System.out.println("过期后再次获取: " + cache.get("A"));

        // 6. 打印缓存统计信息
        CacheStats stats = cache.stats();
        System.out.println("\n=== 缓存统计信息 ===");
        System.out.println("命中次数: " + stats.hitCount());
        System.out.println("未命中次数: " + stats.missCount());
        System.out.println("加载次数: " + stats.loadCount());
        System.out.println("淘汰次数: " + stats.evictionCount());
    }
}
