# code-sample

Spring Boot와 NestJS에서 MySQL Primary/Replica로 문서 조회와 제목 수정을 구현한 API 예제입니다. 조회는 Replica에서 처리하고, 수정 응답에는 같은 Primary 트랜잭션에서 다시 읽은 값을 담습니다.

## 예제 실행

- [Spring Boot](spring/README.md): Kotlin, JPA, Kotlin JDSL
- [NestJS](nestjs/README.md): TypeScript, TypeORM

## 읽기와 쓰기를 나눈 위치

| 예제 | 조회 전용 인터페이스 | Primary에서 수정하고 다시 읽는 코드 |
| --- | --- | --- |
| Spring Boot | [DocumentReadRepository](spring/domain/src/main/kotlin/com/code/sample/domain/document/DocumentReadRepository.kt) | [DocumentWriter](spring/application/src/main/kotlin/com/code/sample/application/document/DocumentWriter.kt) |
| NestJS | [DocumentReadRepository 타입](nestjs/types/document.type.ts) | [DocumentsService](nestjs/documents.service.ts) |

## MySQL E2E

Replica에 변경 사항이 반영되는 것을 잠시 멈추면 PATCH는 새 제목을 반환하지만 GET은 기존 제목을 반환합니다. 복제를 재개하면 GET에도 새 제목이 반영되는지 확인합니다.

- [Spring Boot E2E](spring/core/api/src/test/kotlin/com/code/sample/document/DocumentE2eTest.kt)
- [NestJS E2E](nestjs/test/documents.e2e-spec.ts)
