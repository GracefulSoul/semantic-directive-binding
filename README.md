# Semantic Directive Binding Project

## 프로젝트 개요

메타지침 바인딩 기술(Semantic Directive Binding)의 실제 구현 샘플입니다.  
Java 21과 Spring Boot 3.3을 기반으로 구축되었습니다.

## 주요 기능

### 1. 코어 컴포넌트

- **SemanticDirective**: 메타지침의 기본 인터페이스
- **DirectiveContext**: 지시사항 실행 컨텍스트
- **DirectiveRegistry**: 지시사항 중앙 관리소
- **DirectiveProcessor**: 지시사항 실행 엔진

### 2. 내장 지시사항

- **ValidationDirective**: 콘텐츠 유효성 검증
- **AccessControlDirective**: 사용자 권한 기반 접근 제어
- **ContentFormattingDirective**: 콘텐츠 형식 지정
- **CachingDirective**: 결과 캐싱 및 성능 최적화

### 3. REST API 엔드포인트

```bash
# 문서 생성
POST /api/documents
{
  "title": "My Document",
  "content": "Content here",
  "author": "John Doe"
}

# 문서 조회
GET /api/documents/{id}

# 모든 문서 조회
GET /api/documents

# 문서에 지시사항 적용
POST /api/documents/{id}/apply-directives
{
  "directives": ["validation", "access-control", "content-formatting"],
  "userId": "admin"
}

# 문서 발행
POST /api/documents/{id}/publish

# 등록된 지시사항 조회
GET /api/documents/directives/list

# 특정 지시사항 실행
POST /api/documents/directives/{directiveName}/execute
{
  "userId": "admin",
  "parameters": {
    "content": "Sample content",
    "formatType": "html"
  }
}
```

## 빌드 및 실행

```bash
# 의존성 설치
mvn clean install

# 애플리케이션 실행
mvn spring-boot:run

# 테스트
mvn test
```

## 애플리케이션 구조

```
src/
├── main/
│   ├── java/com/gracefulsoul/directives/
│   │   ├── core/           # 핵심 컴포넌트
│   │   ├── annotations/    # 커스텀 어노테이션
│   │   ├── directives/     # 구체적 지시사항 구현
│   │   ├── service/        # 비즈니스 로직
│   │   ├── model/          # 데이터 모델
│   │   ├── config/         # 설정
│   │   ├── controller/     # REST 컨트롤러
│   │   └── SemanticDirectiveBindingApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/...
```

## 기술 스택

- **Java**: 21
- **Framework**: Spring Boot 3.3
- **Build Tool**: Maven
- **Database**: H2 (In-Memory)
- **Additional**: Lombok, Reflections

## 라이선스

MIT License
