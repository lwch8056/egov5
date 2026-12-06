# AGENTS.md — egov-nova

전자정부 표준프레임워크(eGovFrame) 5.0 **Boot** 샘플 기반 프로젝트. 현재 Spring Security 로그인 기능 개발 중.

## 기술 스택

| 구분 | 내용 |
|---|---|
| 프레임워크 | eGovFrame Boot 5.0.0 (`egovframe-boot-starter-parent`) → Spring Boot 3.5.6 |
| 실행환경 모듈 | `egovframe-rte-ptl-mvc`, `rte-psl-dataaccess`, `rte-fdl-idgnr`, `rte-fdl-property`, `rte-ptl-reactive` (5.0.0) |
| Java | 17 (Jakarta EE, `jakarta.*` 패키지) |
| 빌드 | Maven, packaging `jar` |
| 보안 | Spring Security 6.x (`spring-boot-starter-security`), 폼 로그인 |
| 화면 | Thymeleaf 3.1 + KRDS(대한민국 정부 디자인 시스템) HTML Component Kit + jQuery |
| 데이터 | MyBatis (`@EgovMapper` 인터페이스 + XML 매퍼), HSQLDB 인메모리 (`db/sampledb.sql`로 기동 시 초기화) |
| 로깅 | Log4j2 (`spring-boot-starter-log4j2`) |
| 기타 | Lombok, Validation, DevTools |
| IDE | eGovFrame 개발환경(Eclipse 4.35) + VS Code |

## 프로젝트 구조

```
egov5/
├─ pom.xml
├─ AGENTS.md / CLAUDE.md
├─ priv_doc/                          개인 문서 (git 제외)
├─ .vscode/settings.json              KRDS CSS 클래스 자동완성 설정
└─ src/main/
   ├─ java/egovframework/example/
   │  ├─ EgovBootApplication.java     @SpringBootApplication 진입점
   │  ├─ config/                      Java Config (EgovConfigXxx 명명)
   │  │  ├─ EgovConfigWeb.java          Thymeleaf ViewResolver, 정적 리소스, 예외 처리 (다른 Config 를 @Import)
   │  │  ├─ EgovConfigSecurity.java     SecurityFilterChain (로그인/로그아웃/URL 권한)
   │  │  ├─ EgovConfigDatasource.java   HSQL 내장 DB
   │  │  ├─ EgovConfigMapper.java       MyBatis (@MapperScan, 매퍼 XML 경로)
   │  │  ├─ EgovConfigTransaction.java  트랜잭션
   │  │  ├─ EgovConfigAspect / Common / IdGeneration / Properties / Validation
   │  ├─ exception/                   AOP 예외 처리
   │  ├─ pagination/                  KRDS 페이징 렌더러 + Thymeleaf Dialect
   │  ├─ login/web/
   │  │  └─ EgovLoginController.java    GET /login.do → 로그인 화면
   │  └─ sample/                      샘플 CRUD (계층 구조 참고용)
   │     ├─ web/EgovSampleController.java
   │     └─ service/
   │        ├─ EgovSampleService.java, SampleVO.java, SampleDefaultVO.java
   │        └─ impl/EgovSampleServiceImpl.java, SampleMapper.java
   ├─ resources/
   │  ├─ application.properties       포트 8080, 개발용 계정(spring.security.user.*)
   │  ├─ log4j2.xml
   │  ├─ db/sampledb.sql              HSQL 초기 스키마/데이터
   │  ├─ egovframework/
   │  │  ├─ message/                  메시지 (ko / en)
   │  │  └─ sqlmap/example/           sql-mapper-config.xml, mappers/*.xml
   │  ├─ templates/thymeleaf/         ★ Thymeleaf 화면 (prefix classpath:/templates/thymeleaf/, suffix .html)
   │  │  ├─ login/login.html
   │  │  └─ sample/egovSample{List,Register,Error}.html
   │  └─ static/                      css(KRDS: component/output.css, token/, common/), js, img, fonts, error/
   └─ webapp/                         META-INF 만 있음 (Thymeleaf 화면을 두는 곳 아님)
```

## 실행 / 빌드

- 실행: Eclipse에서 `EgovBootApplication` 실행 또는 `mvn spring-boot:run` → http://localhost:8080
- 빌드: `mvn clean package` → `target/egov-nova-1.0.0.jar`
- 개발용 로그인 계정: `admin` / `1234` (`application.properties`, DB 사용자 조회 구현 후 삭제 예정)
- **Thymeleaf 캐시가 켜져 있음** (`EgovConfigWeb`의 `setCacheable(true)`) → HTML 수정 후 서버 재시작 필요

## 계층 구조 / 명명 규칙 (eGovFrame 관례)

- Controller → Service(인터페이스) → ServiceImpl(`extends EgovAbstractServiceImpl`, `@Service("xxxService")`) → Mapper(`@EgovMapper("xxxMapper")` 인터페이스 + XML)
- 패키지: `egovframework.example.<기능>.web` / `.service` / `.service.impl`
- 클래스: `EgovXxxController`, `EgovXxxService`, `EgovXxxServiceImpl`, `XxxMapper`, `XxxVO`
- URL: `*.do` (예: `/egovSampleList.do`, `/login.do`)
- 설정 클래스: `config/EgovConfigXxx.java`
- ⚠️ `@MapperScan` 범위가 `egovframework.example.sample.service.impl` 뿐 → 새 기능의 Mapper 추가 시 `EgovConfigMapper` 수정 필요

## 작업 규칙

- **주석**: 추가/수정한 코드에는 `[wclee YYYY-MM-DD]` 작성자·날짜 주석 + 무엇을 하는지 + `예)` 사용 예시
  - Java `//`, `/** */` / HTML·XML `<!-- -->` / properties `#`
- **Thymeleaf 화면은 `src/main/resources/templates/thymeleaf/` 아래에** (Eclipse "New → HTML File"은 `webapp/`에 생성하므로 주의)
- **form 은 `th:action` 사용** → CSRF 토큰 자동 삽입 (없으면 POST 403). 로그아웃은 `POST /logout` 만 가능
- **KRDS**: 공통 CSS/JS(`static/css/**`, `static/js/component/ui-script.js`) 원본은 수정하지 않음. 화면별 보완은 해당 화면 또는 별도 파일에서, 색상은 `var(--krds-…)` 토큰 사용. 단위는 `1rem = 10px`
- 로그인 화면은 KRDS 서비스 패턴(로그인 > 정보 입력) 필수 항목을 지킬 것
- eGov 매뉴얼 기준인지 일반 Spring Boot 방식인지 구분해서 설명할 것 (5.0 매뉴얼의 보안 가이드는 XML 프로젝트 기준, Boot 가이드 없음)

## 참고 문서

- eGovFrame 5.0: https://egovframe.go.kr/docs/5.0/ (시작하기 / 실행환경 / 개발환경 / 공통컴포넌트)
- KRDS: https://www.krds.go.kr/ (로그인 패턴: `/html/site/service/service_03_05.html`)
- 개인 정리: `priv_doc/README.md` (조사 결과, 개발 일지, TODO)
