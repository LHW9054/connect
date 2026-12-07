#!/bin/zsh
cd "$(dirname "$0")"
if [ -f connect.pid ] && kill $(cat connect.pid) 2>/dev/null; then echo "Connect 종료"; else echo "실행 중이 아님"; fi
rm -f connect.pid
