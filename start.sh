#!/bin/zsh
# 빌드 후 백그라운드 실행 (터미널을 닫아도 계속 동작). 로그: logs/out.log
cd "$(dirname "$0")"
[ -f connect.pid ] && kill -0 $(cat connect.pid) 2>/dev/null && { echo "이미 실행 중 (pid $(cat connect.pid))"; exit 0; }
./mvnw -q -DskipTests package || exit 1
mkdir -p logs
nohup java -jar target/connect-0.1.0.jar > logs/out.log 2>&1 &
echo $! > connect.pid
# 서버가 켜져 있는 동안 맥이 잠들지 않게 (잠들면 다른 사람이 접속 못 함)
caffeinate -s -w $! >/dev/null 2>&1 &
IP=$(ipconfig getifaddr en0 2>/dev/null)
echo "Connect 시작 (pid $!)"
echo "  내 컴퓨터:   http://localhost:8200"
echo "  회사 사람들: http://${IP:-내IP}:8200   (같은 와이파이)"
