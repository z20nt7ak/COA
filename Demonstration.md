Залить необходимые папки на сервер
rsync -avR \
docker-compose.yml haproxy.cfg frontend/nginx.conf frontend/dist/ \
api-gateway/target/api-gateway-0.0.1-SNAPSHOT.jar \
config-server/target/config-server-0.0.1-SNAPSHOT.jar \
discovery-server/target/discovery-server-0.0.1-SNAPSHOT.jar \
labs-service/target/labs.jar \
bars-service/target/bars.jar \
root@176.12.70.243:/opt/coa-lab3-final/

Labs

Запуск нового инстанса lab
docker compose run -d --no-deps --name labs-3 \
-e EUREKA_INSTANCE_HOSTNAME=labs-3 \
labs-2

Остановка
docker stop labs-3
docker rm -f labs-3
Найти его
docker ps -a --filter 'name=^/labs-3$'
Проверим что эврика его нашла
docker compose logs discovery-server | grep 'labs-3'

Bars
Запуск нового инстанса bars
docker compose up -d --no-deps --scale bars-2=2 bars-2
docker compose ps bars-1 bars-2
Остановка
docker compose up -d --no-deps --scale bars-2=1 bars-2
docker compose ps bars-1 bars-2

Посмотреть все запущенное
docker compose -f docker-compose.yml ps

Проверка балансировки Labs через логи

```bash
curl -ki -X POST 'https://127.0.0.1:3000/api/labs/lab-works' \
  -H 'Content-Type: application/json' \
  -d '{"name":"Тест балансировки 1","coordinates":{"x":1,"y":1.5},"minimalPoint":10,"difficulty":"EASY"}'
```

```bash
curl -ki -X POST 'https://127.0.0.1:3000/api/labs/lab-works' \
  -H 'Content-Type: application/json' \
  -d '{"name":"Тест балансировки 2","coordinates":{"x":2,"y":2.5},"minimalPoint":20,"difficulty":"EASY"}'
```

docker compose logs -f --tail=2 labs-1 labs-2

Проверка работоспособности нового инстанса Lab

```bash
curl -ki 'https://127.0.0.1:3000/api/labs/lab-works/search' \
-H 'Content-Type: application/json' \
-d '{}'
```

docker compose logs -f --tail=2 labs-1 labs-2
docker logs -f --tail=2 labs-3

Вывели из строя
```bash
curl -fsS -X PUT \
'http://127.0.0.1:8761/eureka/apps/LABS/labs-3/status?value=OUT_OF_SERVICE'
```

```bash
curl -fsS -X DELETE \
'http://127.0.0.1:8761/eureka/apps/LABS/labs-3/status?value=UP'
```

ssh -L 8761:127.0.0.1:8761 root@176.12.70.243


set server bars_instances/bars-1 state drain