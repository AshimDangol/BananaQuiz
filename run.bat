@echo off
cd /d %~dp0
if not exist bin mkdir bin
javac --module-path lib -d bin src/module-info.java src/com/bananaquiz/engine/*.java src/com/bananaquiz/peripherals/*.java
if errorlevel 1 (
	echo compile failed, fix the errors above
	pause
	exit /b 1
)
copy /Y src\banana1.png bin\ >nul
java -p "bin;lib" -m BananaQuiz/com.bananaquiz.peripherals.QuizLoginGUI
pause
