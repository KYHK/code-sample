# NestJS

지원되는 Node.js 버전([package.json](package.json))과 Docker Compose이 필요합니다.

## 실행

저장소 루트에서 테스트용 MySQL Primary와 Replica를 시작합니다. 로컬 포트는 각각 `13306`, `13307`입니다.

```sh
docker compose --env-file /dev/null -p code-sample-mysql -f compose.test.yaml up -d --wait
```

같은 저장소 루트에서 API를 실행합니다.

```sh
cd nestjs
npm ci
npm run build
PRIMARY_DB_PORT=13306 REPLICA_DB_PORT=13307 npm start
```

## API 호출

초기 테스트 데이터의 문서 ID `1`을 조회하고 제목을 수정합니다.

```sh
curl -s http://localhost:3000/documents/1
curl -s -X PATCH http://localhost:3000/documents/1 \
  -H 'Content-Type: application/json' \
  -d '{"title":"Updated title"}'
```

응답 본문으로 문서가 바로 반환됩니다. API E2E는 HTTP 요청과 실제 MySQL을 사용합니다.

## MySQL E2E

위 MySQL 구성을 실행한 상태에서 `nestjs/` 안에서 실행합니다. 두 예제의 테스트는 같은 DB 데이터를 사용하므로 동시에 돌리지 않습니다.

```sh
npm run test:e2e
```

테스트를 마치면 저장소 루트에서 MySQL을 종료합니다.

```sh
docker compose --env-file /dev/null -p code-sample-mysql -f compose.test.yaml down
```
