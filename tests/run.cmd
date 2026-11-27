@echo off
setlocal EnableExtensions EnableDelayedExpansion
pushd "%~dp0.."
if errorlevel 1 exit /b 1
if not "%~1"=="" if /i not "%~1"=="--unit" (
    echo Usage: tests\run.cmd [--unit]
    popd
    exit /b 2
)

set "build=out\tests"
if not exist "%build%" mkdir "%build%"
if not exist "%build%" goto failed
(
    for /r src %%F in (*.java) do (
        set "source=%%~fF"
        echo "!source:\=/!"
    )
    echo "tests/DictionaryUnitTests.java"
    echo "tests/SearchSwingTests.java"
) > "%build%\sources.txt"

javac --release 8 -Xlint:-options -encoding UTF-8 -d "%build%" @"%build%\sources.txt"
if errorlevel 1 goto failed
java -cp "%build%" DictionaryUnitTests
if errorlevel 1 goto failed
if /i "%~1"=="--unit" goto done
java -cp "%build%" SearchSwingTests
if errorlevel 1 goto failed

:done
popd
exit /b 0

:failed
popd
exit /b 1
