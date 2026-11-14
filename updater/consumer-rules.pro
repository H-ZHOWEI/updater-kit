# 保留 FileProvider 相关（消费者若开启 R8，AndroidX 自带规则已覆盖，这里兜底）
-keep class androidx.core.content.FileProvider { *; }
