@echo off
echo ========================================
echo  启动 RuoYi-Vue-Plus (修复DNS问题)
echo ========================================

cd ruoyi-admin

echo 正在启动应用...
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dsun.net.inetaddr.ttl=0 -Djava.net.preferIPv4Stack=true"

pause

