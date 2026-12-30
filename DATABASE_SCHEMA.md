# 데이터베이스 스키마

## `public.users`

Firebase 계정과 채팅 서비스의 사용자 정보를 연결한다.

| 컬럼 | 타입 | 제약 조건 및 기본값 | 설명 |
| --- | --- | --- | --- |
| id | BIGSERIAL | PRIMARY KEY | 자동 증가하는 사용자 ID |
| firebase_uid | VARCHAR(128) | NOT NULL, UNIQUE | Firebase 사용자 식별자 |
| provider | VARCHAR(50) | NULL 허용 | 로그인 제공자 |
| email | VARCHAR(255) | NULL 허용 | 이메일 주소 |
| display_name | VARCHAR(100) | NULL 허용 | 채팅에 표시할 이름 |
| profile_image_url | TEXT | NULL 허용 | 프로필 이미지 주소 |
| created_at | TIMESTAMPTZ | NOT NULL, DEFAULT now() | 가입 시각 |
| updated_at | TIMESTAMPTZ | NOT NULL, DEFAULT now() | 마지막 수정 시각 |

`updated_at`은 행을 생성할 때만 기본값이 적용된다. 사용자 정보를 수정할 때는 이 값도 함께 갱신해야 한다.

### 테이블 생성 SQL

```sql
CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  firebase_uid VARCHAR(128) NOT NULL UNIQUE,
  provider VARCHAR(50),
  email VARCHAR(255),
  display_name VARCHAR(100),
  profile_image_url TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
```
