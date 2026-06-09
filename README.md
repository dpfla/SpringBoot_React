# Stock Backtest Platform

CSV 주가 데이터를 기반으로 투자 전략을 검증하는 포트폴리오용 백테스트 플랫폼입니다.  
초기 버전은 실제 증권사 API 연동 없이 샘플 주가 데이터와 CSV 업로드를 통해 이동평균 교차 전략을 실행합니다.

## 프로젝트 목적

기존 ASP.NET MVC / MSSQL 기반 웹 개발 경험을 바탕으로, 최신 백엔드 구조와 프론트엔드 SPA, Docker 기반 실행 환경까지 구성한 포트폴리오 프로젝트입니다.

이 프로젝트는 단순 게시판 CRUD가 아니라 다음 역량을 보여주는 것을 목표로 합니다.

- Spring Boot 기반 REST API 설계
- JPA Entity / Repository / Service 계층 분리
- PostgreSQL + Flyway 기반 DB 마이그레이션
- Redis를 활용한 캐시/최근 실행 결과 저장 구조
- React SPA와 API 연동
- CSV 데이터 적재 및 백테스트 도메인 로직 구현
- Docker Compose 기반 로컬 실행 환경 구성
- GitHub Actions CI 구성

## 기술 스택

### Backend
- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- PostgreSQL
- Redis
- Flyway
- OpenCSV

### Frontend
- React
- Vite
- Axios
- Recharts

### Infra
- Docker
- Docker Compose
- GitHub Actions

## 주요 기능

| 구분 | 기능 |
|---|---|
| 종목 | 종목 목록 조회, CSV 주가 데이터 업로드 |
| 전략 | 이동평균 전략 등록, 전략 목록 조회 |
| 백테스트 | 특정 종목/기간/전략 기준 백테스트 실행 |
| 결과 | 최종 자산, 수익률, 최대 낙폭, 매매 횟수 조회 |
| 시각화 | 백테스트 수익률 차트 표시 |

## 백테스트 전략

현재 구현된 전략은 이동평균 교차 전략입니다.

- 단기 이동평균 > 장기 이동평균: 매수
- 단기 이동평균 < 장기 이동평균: 매도
- 초기 투자금 기준으로 전량 매수/전량 매도
- 최종 자산, 총 수익률, MDD, 매매 횟수 계산

## 실행 방법

### 1. Docker Compose 실행

```bash
docker compose up --build
```

### 2. 접속

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080/api
- PostgreSQL: localhost:5432
- Redis: localhost:6379

초기 실행 시 Flyway가 샘플 종목, 샘플 가격 데이터, 기본 전략을 자동 생성합니다.

## API 예시

### 전략 등록

```http
POST /api/strategies
Content-Type: application/json

{
  "name": "MA Crossover 5/20",
  "description": "단기 이동평균이 장기 이동평균을 상향 돌파하면 매수",
  "shortWindow": 5,
  "longWindow": 20,
  "initialCash": 1000000
}
```

### 백테스트 실행

```http
POST /api/backtests/run
Content-Type: application/json

{
  "strategyId": 1,
  "stockId": 1,
  "startDate": "2024-01-01",
  "endDate": "2024-03-31"
}
```

### CSV 업로드 형식

`data/sample_prices.csv` 파일을 참고합니다.

```csv
date,open,high,low,close,volume
2024-01-01,10000,10200,9800,10100,100000
```

## 폴더 구조

```text
stock-backtest-platform
├── backend
│   ├── src/main/java/com/portfolio/stockbacktest
│   │   ├── controller
│   │   ├── dto
│   │   ├── entity
│   │   ├── repository
│   │   └── service
│   └── src/main/resources/db/migration
├── frontend
│   └── src
├── data
├── docker-compose.yml
└── README.md
```

## 이력서 작성 예시

> Spring Boot와 React를 활용해 CSV 기반 주가 데이터를 적재하고 이동평균 교차 전략을 백테스트하는 투자 전략 검증 플랫폼을 개발했습니다. JPA 기반 도메인 모델링, Flyway DB 마이그레이션, Redis 캐시, Docker Compose 실행 환경을 구성했으며, 백테스트 결과로 최종 자산, 수익률, MDD, 매매 횟수를 계산하고 React/Recharts로 시각화했습니다.

## 향후 개선 계획

- Spring Security + JWT 로그인 추가
- 사용자별 전략/백테스트 결과 분리
- 한국투자증권 Open API 연동
- 일봉/분봉 데이터 수집 배치 추가
- 전략별 매매 로그 상세 조회
- QueryDSL 기반 검색 조건 고도화
- 단위 테스트 및 통합 테스트 추가
- AWS EC2/RDS 배포

## 포트폴리오 어필 포인트

이 프로젝트는 단순 CRUD가 아니라 데이터 적재, 전략 실행, 수익률 계산, 결과 저장, 시각화까지 하나의 흐름을 갖습니다. 면접에서는 다음 질문에 답변할 수 있습니다.

- 이동평균 전략을 어떻게 코드로 모델링했는가?
- JPA Entity 간 관계를 어떻게 설계했는가?
- Flyway를 사용한 이유는 무엇인가?
- Redis를 어디에 사용했고, 향후 어떻게 확장할 수 있는가?
- 백테스트 결과 계산에서 트랜잭션 범위를 어떻게 잡았는가?
- 실제 증권사 API 연동 시 어떤 구조로 확장할 것인가?
