@echo off
chcp 65001 >nul
echo ================================
echo  灵感记录器 - Git 初始化脚本
echo ================================
echo.

cd /d D:\git\inspiration-recorder

:: 初始化 Git 仓库
git init
git config user.email "your_email@example.com"
git config user.name "Your Name"

:: 改名为 main 分支
git branch -m master main 2>nul

:: 添加所有文件
git add .

:: 查看状态
echo.
echo [当前状态]
git status

:: 提交
echo.
echo [提交中...]
git commit -m "Initial commit: Inspiration Recorder Android app"

echo.
echo ================================
echo  本地 Git 仓库初始化完成！
echo ================================
echo.
echo 下一步：在 GitHub 上创建新仓库（不要勾选 README）
echo 然后运行以下命令：
echo.
echo   git remote add origin https://github.com/你的用户名/inspiration-recorder.git
echo   git push -u origin main
echo.
pause
