@echo off
echo ===================================================
echo 🚀 Starting Scalable E-Commerce Microservices via PM2
echo ===================================================
npx pm2 start ecosystem.config.js
npx pm2 list
echo.
echo ✅ Microservices started in PM2!
echo Useful PM2 commands:
echo   npx pm2 list         - View status of all microservices
echo   npx pm2 logs         - View live logs of all services
echo   npx pm2 logs <name>  - View logs of a specific service (e.g., npx pm2 logs order-service)
echo   npx pm2 restart all  - Restart all microservices
echo   npx pm2 stop all     - Stop all microservices
echo   npx pm2 monit        - Terminal monitoring dashboard (CPU/Memory/Logs)
pause
