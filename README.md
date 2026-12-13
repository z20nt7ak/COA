# Лабораторная работа № 3. API Gateway

Шлюз `api-gateway` слушает порт `8080`. Zuul выбирает маршрут по пути запроса. Фронтенд обращается к обоим сервисам через шлюз. Когда `Bars` вызывает `Labs`, запрос тоже проходит через Zuul.

## Почему Spring Cloud Hoxton.SR12

По заданию шлюз должен использовать Zuul Proxy и Ribbon. Для этого в [pom.xml шлюза](api-gateway/pom.xml) выбраны Java 11, Spring Boot `2.3.12.RELEASE` и Spring Cloud `Hoxton.SR12`. В этой связке доступны обе интеграции. Начиная с [Spring Cloud 2020.0](https://github.com/spring-cloud/spring-cloud-release/wiki/Spring-Cloud-2020.0-Release-Notes) их удалили.

Строка `<version>Hoxton.SR12</version>` задаёт версию BOM `spring-cloud-dependencies`. Из него Maven берёт согласованные версии зависимостей Zuul, Eureka Client и Ribbon для шлюза.

## Config Server

При запуске оба экземпляра `Labs` получают общие настройки из [labs.properties](config-server/src/main/resources/config/labs.properties). Config Server работает на порту `8888` и с профилем `native` читает файлы из `classpath:/config/`.

В файле заданы порт по умолчанию (`8082`), адрес и пользователь PostgreSQL, диалект SQL и адрес Eureka. Hibernate обновляет схему БД при запуске (`ddl-auto=update`), а Jackson отклоняет дробные значения в целочисленных полях JSON.

[Docker Compose](docker-compose.yml) задаёт экземплярам порты `8082` и `8084`, переопределяет адреса PostgreSQL и Eureka для сети контейнеров и передаёт пароль БД через `SPRING_DATASOURCE_PASSWORD`.

## Discovery Server (Eureka)

Модуль `discovery-server` хранит реестр сервисов. При запуске оба экземпляра `Labs` регистрируются под общим именем `labs` и сообщают Eureka свои адреса и порты. Шлюз получает из реестра список экземпляров, а Ribbon выбирает один из них для каждого запроса.

В [настройках Discovery Server](discovery-server/src/main/resources/application.properties) указаны имя приложения, порт и параметры встроенного клиента Eureka.

```properties
spring.application.name=discovery-server
server.port=8761
eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
```

В проекте один сервер Eureka, поэтому у его встроенного клиента отключены две функции.

- `register-with-eureka=false` — сервер не регистрирует сам себя в реестре.
- `fetch-registry=false` — сервер не запрашивает копию реестра у другого сервера Eureka. Если включить эту настройку с адресом по умолчанию, клиент будет периодически обращаться к своему же серверу на порту `8761`.

Эти параметры действуют только на встроенный клиент. Сервер продолжает принимать регистрации от `Labs` и отдавать реестр шлюзу. После запуска Docker Compose в [панели Eureka](http://localhost:8761/) у приложения `LABS` должны отображаться два экземпляра со статусом `UP`.

## Как шлюз получает адреса сервисов

В [application.properties](api-gateway/src/main/resources/application.properties) шлюз настроен как клиент Eureka.

| Параметр | Назначение |
|---|---|
| `eureka.client.service-url.defaultZone` | Адрес реестра. Локально используется `http://localhost:8761/eureka/`, в Docker Compose — `http://discovery-server:8761/eureka/`. |
| `eureka.client.register-with-eureka=false` | Шлюз не регистрирует себя в Eureka. |
| `eureka.client.fetch-registry=true` | Шлюз получает и обновляет список зарегистрированных экземпляров сервисов. |

## Как Zuul выбирает маршрут

`zuul.ignored-services=*` отключает автоматическое создание маршрутов по реестру Eureka. В конфигурации явно заданы два маршрута.

| Идентификатор | Шаблон пути (`path`) | Куда Zuul отправляет запрос |
|---|---|---|
| `labs` | `/labs/**` | По `serviceId=labs` Ribbon выбирает экземпляр из списка, полученного через Eureka. |
| `bars` | `/bars/**` | По `url` запрос уходит в HAProxy. Переменная `BARS_UPSTREAM_URL` в Docker Compose задаёт `http://haproxy:8090`. Локальное значение по умолчанию — `http://127.0.0.1:8090`. |

В обоих маршрутах `strip-prefix=true` убирает префикс перед передачей запроса. Например, браузер запрашивает `/api/labs/disciplines`. Nginx убирает `/api`, Zuul получает `/labs/disciplines` и передаёт в `Labs` путь `/disciplines`.

## Балансировка нагрузки

Для `Labs` в шлюзе задано правило Ribbon

```properties
labs.ribbon.NFLoadBalancerRuleClassName=com.netflix.loadbalancer.RoundRobinRule
```

Ribbon по очереди выбирает доступные экземпляры `Labs`. Для `Bars` поочерёдное распределение выполняет [HAProxy](haproxy.cfg) между `bars-1:8081` и `bars-2:8083`. Заголовок ответа `X-Bars-Instance` показывает, какой экземпляр обработал запрос.
