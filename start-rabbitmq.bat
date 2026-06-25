@echo off
REM Start RabbitMQ for Gym Microservices
set ERLANG_HOME=C:\Program Files\Erlang OTP
set RABBITMQ_BASE=C:\RabbitMQ

echo Starting RabbitMQ...
start "RabbitMQ" /MIN "C:\RabbitMQ\rabbitmq_server-4.3.0\sbin\rabbitmq-server.bat"
echo.
echo Waiting for RabbitMQ to start...
timeout /t 15 /nobreak >nul
echo.
echo RabbitMQ Management UI: http://localhost:15672
echo Username: guest
echo Password: guest
echo.
echo AMQP port: 5672
echo.
"C:\RabbitMQ\rabbitmq_server-4.3.0\sbin\rabbitmqctl.bat" status | findstr "RabbitMQ version"
pause
