@echo off
echo ============================================
echo Kafka Topic Setup Script for OrderDepartment
echo ============================================
echo.

REM Set your Kafka installation path here
set KAFKA_HOME=C:\kafka

echo Please update KAFKA_HOME variable in this script if Kafka is installed elsewhere
echo Current KAFKA_HOME: %KAFKA_HOME%
echo.

if not exist "%KAFKA_HOME%\bin\windows" (
    echo ERROR: Kafka not found at %KAFKA_HOME%
    echo Please update KAFKA_HOME in this script
    pause
    exit /b 1
)

echo Checking if Kafka is running...
netstat -an | findstr ":9092" >nul
if errorlevel 1 (
    echo.
    echo WARNING: Kafka doesn't appear to be running on port 9092
    echo Please start Kafka before running this script:
    echo.
    echo 1. Start Zookeeper:
    echo    %KAFKA_HOME%\bin\windows\zookeeper-server-start.bat %KAFKA_HOME%\config\zookeeper.properties
    echo.
    echo 2. Start Kafka:
    echo    %KAFKA_HOME%\bin\windows\kafka-server-start.bat %KAFKA_HOME%\config\server.properties
    echo.
    pause
    exit /b 1
)

echo Kafka is running!
echo.

echo Creating topic: order_default_topic
"%KAFKA_HOME%\bin\windows\kafka-topics.bat" --create --topic order_default_topic --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1 --if-not-exists

if errorlevel 1 (
    echo.
    echo Topic creation failed or topic already exists
) else (
    echo.
    echo Topic created successfully!
)

echo.
echo Listing all topics:
"%KAFKA_HOME%\bin\windows\kafka-topics.bat" --list --bootstrap-server localhost:9092

echo.
echo ============================================
echo Setup Complete!
echo ============================================
pause
