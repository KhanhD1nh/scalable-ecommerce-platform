@echo off
echo ===================================================
echo 🚀 Starting Scalable E-Commerce Microservices via PM2
echo ===================================================
call npx pm2 start ecosystem.config.js
call npx pm2 list
echo.
echo ✅ Microservices started in PM2 background!
echo Useful PM2 commands:
echo   npx pm2 list         - View status of all microservices
echo   npx pm2 logs         - View live logs of all services
echo   npx pm2 restart all  - Restart all microservices
echo   npx pm2 stop all     - Stop all microservices
echo   npx pm2 kill         - Completely stop PM2 background daemon
