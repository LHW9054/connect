<img src="docs/banner.png" width="100%" alt="Connect">

# Connect

<img src="https://img.shields.io/badge/Java-E76F00?style=flat-square&logo=openjdk&logoColor=white" alt="Java"> <img src="https://img.shields.io/badge/Spring%20Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot"> <img src="https://img.shields.io/badge/Spring%20Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white" alt="Spring Security"> <img src="https://img.shields.io/badge/Thymeleaf-005F0F?style=flat-square&logo=thymeleaf&logoColor=white" alt="Thymeleaf"> <img src="https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white" alt="MySQL">

[日本語](#日本語) | [한국어](#한국어)

## 日本語

営業とエンジニアの訪問予定、勤怠、学習記録を一か所で共有する、という想定で作った練習用の社内ポータルです。画面のデータはすべて架空のものです。

| | |
|---|---|
| **練習した技術** | Spring Security の認証・認可、承認フロー、カレンダー画面 |
| **期間** | 2026.12 |
| **人数** | 個人プロジェクト |
| **技術** | Java 17, Spring Boot 4, Spring Security, Thymeleaf, MySQL |

### 🙋 担当したこと

- 訪問スケジュール（月間カレンダー、同行エンジニアの表示）
- 出退勤の打刻と月間勤怠表、チームの出勤状況
- 学習記録とランキング、掲示板
- 会員登録の承認と権限の管理

### 💡 ポイント

- 登録後、管理者が承認するまでログインできません
- Spring Security で管理者画面を保護し、投稿の削除は本人か管理者に限定しています
- パスワードは BCrypt で保存します

### 🖼️ 画面

| ダッシュボード | 訪問スケジュール |
|---|---|
| ![ダッシュボード](docs/dashboard.png) | ![訪問スケジュール](docs/schedule.png) |

| 勤怠 | 会員承認 |
|---|---|
| ![勤怠](docs/attendance.png) | ![会員承認](docs/members.png) |


### 🚀 動かし方

```bash
cd src/main/resources && cp application-local.properties.example application-local.properties && cd -
./mvnw spring-boot:run
```

起動する前に、設定ファイルへ MySQL のパスワードと最初の管理者アカウントを入力します。起動後に http://localhost:8200 を開いてください。DB `connect` は自動で作成されます。

---

## 한국어

영업과 엔지니어의 방문 일정, 근태, 학습 기록을 한곳에서 공유한다는 가정으로 만든 연습용 사내 포털입니다. 화면의 데이터는 모두 가상입니다.

| | |
|---|---|
| **연습한 기술** | Spring Security 인증·인가, 승인 흐름, 달력 화면 |
| **기간** | 2026.12 |
| **인원** | 개인 프로젝트 |
| **기술** | Java 17, Spring Boot 4, Spring Security, Thymeleaf, MySQL |

### 🙋 담당한 부분

- 방문 일정 (월 달력, 동행 엔지니어 표시)
- 출퇴근 기록과 월간 근무표, 팀 출근 현황
- 학습 기록과 순위, 게시판
- 회원가입 승인과 권한 관리

### 💡 포인트

- 가입 후 관리자가 승인해야 로그인할 수 있습니다
- Spring Security로 관리자 화면을 보호하고, 글 삭제는 본인과 관리자만 할 수 있습니다
- 비밀번호는 BCrypt로 저장합니다

### 🖼️ 화면

| 대시보드 | 방문 일정 |
|---|---|
| ![대시보드](docs/dashboard.png) | ![방문 일정](docs/schedule.png) |

| 근태 | 회원 승인 |
|---|---|
| ![근태](docs/attendance.png) | ![회원 승인](docs/members.png) |


### 🚀 실행 방법

```bash
cd src/main/resources && cp application-local.properties.example application-local.properties && cd -
./mvnw spring-boot:run
```

실행하기 전에 설정 파일에 MySQL 비밀번호와 첫 관리자 계정을 넣습니다. 실행한 뒤 http://localhost:8200 을 엽니다. DB `connect`는 자동으로 만들어집니다.
