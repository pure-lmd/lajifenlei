@echo off
REM 设置 MinIO 根目录
set MINIO_ROOT_USER=minioadmin
set MINIO_ROOT_PASSWORD=minioadmin

REM 启动 MinIO 服务
D:\minio\minio.exe server D:\minio-data --console-address ":9001"

pause
