#!/bin/bash

# 确保脚本在项目根目录执行
cd "/Users/admin/Projects/Java/vmp-bms"

echo "🚀 开始更新 JAR 指纹..."

# 1. 更新文件时间戳（诱导 IDEA 重新扫描该文件）
JAR_PATH="src/main/resources/lib/interactive-protobuf-service-release-lib.jar"
if [ -f "$JAR_PATH" ]; then
    touch "$JAR_PATH"
    echo "✅ 已更新 JAR 时间戳"
else
    echo "❌ 错误：找不到 JAR 包，请确认路径是否正确！"
    exit 1
fi

# 2. 清理并重新编译生成 gRPC 代码
# 这是解决 AdminService 报红的关键，因为生成的类在 target 里
echo "⚙️  正在清理并重新编译 gRPC 生成类..."
mvn clean compile -DskipTests

echo "✨ 完成！"
echo "👉 现在请回到 IDEA，点击右侧 Maven 栏的 'Reload All Maven Projects' 图标。"
