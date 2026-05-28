@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo.
echo  ========================================
echo    Inspiration Recorder - Push to GitHub
echo  ========================================
echo.

cd /d "D:\git\inspiration-recorder"
if errorlevel 1 (
    echo [ERROR] Cannot enter project directory D:\git\inspiration-recorder
    pause
    exit /b 1
)
echo Current: %cd%
echo.

:: ===== Check Git =====
git --version >nul 2>&1
if errorlevel 1 (
    echo.
    echo  *** Git NOT FOUND ***
    echo  Please install Git for Windows first:
    echo  https://git-scm.com/download/win
    echo.
    pause
    exit /b 1
)
for /f "tokens=3" %%v in ('git --version') do echo Git version: %%v
echo.

:: ===== Step 1: Download gradle-wrapper.jar =====
echo --- Step 1/6: gradle-wrapper.jar ---
if exist "gradle\wrapper\gradle-wrapper.jar" (
    echo Already exists, skip download.
) else (
    echo Downloading...
    powershell -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://raw.githubusercontent.com/gradle/gradle/master/gradle/wrapper/gradle-wrapper.jar' -OutFile 'gradle\wrapper\gradle-wrapper.jar'" >nul 2>&1
    if exist "gradle\wrapper\gradle-wrapper.jar" (
        echo Done!
    ) else (
        echo Download FAILED! Check your network and try again.
        pause
        exit /b 1
    )
)
echo.

:: ===== Step 2: Init Git =====
echo --- Step 2/6: Initialize Git repo ---
if exist ".git" (
    echo Git repo already exists, skip init.
) else (
    git init
    if errorlevel 1 (
        echo Git init FAILED!
        pause
        exit /b 1
    )
    echo Git repo created.
)
echo.

:: Configure user info
set /p GIT_NAME="Enter your GitHub display name: "
set /p GIT_EMAIL="Enter your GitHub email: "
git config user.name "%GIT_NAME%"
git config user.email "%GIT_EMAIL%"
echo Configured as: %GIT_NAME% ^(%GIT_EMAIL%^)
echo.

:: ===== Step 3: Branch to main =====
echo --- Step 3/6: Set branch to main ---
git branch -m master main >nul 2>&1
echo Branch: main
echo.

:: ===== Step 4: Stage files =====
echo --- Step 4/6: Stage all files ---
git add .
if errorlevel 1 (
    echo git add FAILED!
    pause
    exit /b 1
)
echo Files staged.
echo.

:: ===== Step 5: Commit =====
echo --- Step 5/6: Create commit ---
git commit -m "Initial commit: Inspiration Recorder Android app"
if errorlevel 1 (
    echo (No changes to commit - maybe already committed?)
) else (
    echo Commit done.)
echo.

:: ===== Step 6: Remote config & Push =====
echo --- Step 6/6: Remote repository ---
echo.
git remote get-url origin >nul 2>&1
if errorlevel 1 (
    set /p REPO_URL="Enter your GitHub repo URL (e.g. https://github.com/YOU/inspiration-recorder.git): "
    if "!REPO_URL!"=="" (
        echo URL cannot be empty!
        pause
        exit /b 1
    )
    git remote add origin "!REPO_URL!"
    if errorlevel 1 (
        echo Failed to add remote! Check the URL format.
        pause
        exit /b 1
    )
    echo Remote added.
) else (
    for /f "tokens=1,*" %%a in ('git remote get-url origin') do echo Remote exists: %%b
)

echo.
echo  ========================================
echo       All done! Ready to push.
echo  ========================================
echo.
set /p DO_PUSH="Push to GitHub now? (y/n): "
if /i "!DO_PUSH!"=="y" (
    echo.
    echo Pushing...
    git push -u origin main
    if errorlevel 1 (
        echo.
        echo *** PUSH FAILED ***
        echo Possible reasons:
        echo   1. Repo URL is wrong
        echo   2. Repo must be EMPTY (no README)
        echo   3. Need Personal Access Token instead of password
        echo      Get token: https://github.com/settings/tokens
        echo.
    ) else (
        echo.
        echo  ========================================
        echo     PUSH SUCCESSFUL!
        echo     Go to your repo Actions page
        echo     to download APK in 3-5 minutes.
        echo  ========================================
    )
) else (
    echo.
    echo Skipped. Run later with:
    echo   git push -u origin main
)

echo.
pause
