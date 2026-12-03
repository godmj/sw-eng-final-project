# 설계문서 (최신: v0.4, 2026-12-03)

> v0.3 대비 변경: 실행(Main)과 그래픽 화면(ReplayRecorder, WebServer, WebChooser, replay.html), 자동 플레이(AutoPlayer), 밸런스 측정 도구(tools/)를 추가했고 캐릭터·스킬 구현이 합쳐졌다. 3절·4절·6절·7절·8절 갱신.

## 1. 개요
- 주제: Java 콘솔 턴제 RPG (카테고리 1). 플레이어 파티 vs 적 그룹, 3라운드, 마지막 적은 왕(드래곤).
- 분담: 신민지 = 게임 흐름·턴 순서·입출력·상태이상 진행·api/ / 정찬호 = 캐릭터(전사, 드래곤)·전투 규칙(데미지·치명타·명중·무기·스킬·상태이상 내용)
- 저장소: godmj/sw-eng-final-project (폴더: api/, game/, characters/, docs/)

## 2. 구조 (폴리모피즘 플랫폼 = Combatant)
- 게임은 `Combatant` 타입만 안다. 플레이어/적 구분 없이 `List<Combatant>` 하나를 한 루프로 돈다.
- 캐릭터는 화면에 출력하지 않는다. 결과는 `ActionResult` 값으로 돌려주고, 출력은 게임이 한다.

## 3. api/ (두 사람이 합의한 뒤에만 수정)
| 파일 | 역할 |
|---|---|
| Combatant | 조회(이름·HP·속도·선공등급), onTurnStart, attack, defend, getSkills, useSkill, takeDamage, takeTrueDamage, heal |
| ActionContext | 행동마다 넘기는 정보: hitModifier(명중 보정 %), Random(시드 고정용) |
| ActionResult | 행동 결과 값: 행동자, 대상, 행동명, 수치, 회복 여부, 명중, 치명타, 걸린 상태이상 |
| SkillInfo, TargetType | 스킬 메뉴용 정보(이름, 대상 ENEMY/ALLY/SELF, 사용 가능 여부) |
| StatusEffect | 상태이상. 내용은 캐릭터가 정의, 보관·적용은 게임이 한다 |

## 4. game/ (신민지)
| 파일 | 역할 |
|---|---|
| BattleEngine | 전투 한 판 진행. 턴 순서 정렬, 턴 루프, 상태이상 적용, 종료 판정 |
| ActionChooser, Decision | 행동 선택을 엔진에서 분리(콘솔 입력 / 적 AI / 자동 테스트) |
| BattleListener | 진행 상황을 알리는 출력 쪽 인터페이스 |
| BattleOutcome | PLAYER_WIN / ENEMY_WIN / DRAW |
| FakeCombatant | 엔진 테스트용 가짜 캐릭터 |
| ConsoleChooser | 플레이어 입력(1 공격 / 2 방어 / 3 스킬, 대상 선택). 잘못된 입력은 재질문, 스킬 메뉴에서 0으로 뒤로, 입력 종료 시 자동 방어 |
| ConsolePrinter | BattleListener 콘솔 구현. 모든 화면 출력은 여기서만 |
| SimpleEnemyAI | 적 행동: 살아 있는 상대 중 무작위 대상, 쓸 수 있는 공격 스킬이 있으면 스킬, 없으면 기본 공격 |
| AutoPlayer | 자동 플레이(프리뷰·밸런스 측정용): 힐·버프·스킬을 쿨다운마다 쓰는 합리적 선택 |
| Setup | 파티(전사·궁수·사제)와 스테이지 3개(고블린 2, 드래곤)를 한곳에서 만든다 |
| Main | 콘솔 실행. 시드 인자 지원 |
| ReplayRecorder | ConsolePrinter를 상속해 진행을 JSON 이벤트(체력 스냅샷 포함)로 기록 |
| ReplayMain | 자동 플레이를 돌려 `docs/replay-data.js` 생성(프리뷰용) |
| WebServer, WebChooser | 브라우저에서 실제 엔진으로 플레이: 선택지를 서버가 내려보내고 버튼 입력을 받는다(`run-game.bat`) |
| docs/replay.html | 그래픽 화면: 메인 메뉴(게임 시작, 프리뷰, 방법), 전투 연출, 결과 팝업 |
| tools/BalanceSim | 자동 플레이 N판 통계(클리어율, 스테이지별 승률, 행동 횟수) |
| Game | 스테이지 3개를 이어서 진행. 파티 HP는 스테이지 간 유지, 패배 시 GAME OVER, 마지막 스테이지 적 = 왕 |

## 5. 합의한 규칙
- 턴 순서: priority 내림차순 → speed 내림차순 → 파티 순서. 전투 시작 때 한 번만 정렬.
- 방어: 다음 자기 턴 시작(onTurnStart)에 해제.
- 상태이상: 같은 이름이면 중첩 없이 지속시간만 갱신. 속도를 바꾸는 효과는 두지 않음(재정렬 방지). 독·화상은 takeTrueDamage(방어 무시).
- 라운드 상한 도달 시 양 팀 HP 합 비율로 승패, 같으면 무승부.
- 난수는 ActionContext의 Random만 사용.
- 전투 규칙(수치, 스킬, 피해 계산 순서, 상태이상 보관 분담)은 `docs/rules.md`를 기준으로 한다.
- 파티 3인(전사·궁수·사제), 스테이지 사이 HP 유지, 적은 방어하지 않음(2026-11-25 확정).

## 6. 검증 현황
- FakeCombatant로 선공 순서, 전멸 승패, 라운드 상한 판정, 사망 알림 확인.
- 3스테이지 전체 흐름(클리어), 잘못된 입력 재질문, 스킬 메뉴 뒤로, 입력 종료 시 자동 방어 확인.
- 실제 캐릭터 5종과 스킬 10개를 합친 뒤 전체 컴파일과 자동 플레이 300판을 확인했다. 독·화상·실명·버프·무기막기가 모두 화면에 나타난다.
- 난이도 측정 결과는 `docs/rules.md` 7절 참고.

## 7. 알려진 불일치
- (해결됨) 초기 characters/가 구 ActionResult를 써서 컴파일되지 않던 문제는 수정돼 전체 컴파일이 된다.
- 버프는 실제로 2번 적용되므로 문서에는 "2턴"으로 표기하기로 했다(2026-12-03 결정, 코드 변경 없음).
- 스킬 이름 "조준 사격"(코드)과 "조준사격"(초기 문서) 표기를 문서를 코드에 맞춰 통일했다.

## 8. 다음 작업
- SRS 최신화(구현 반영) 후 재업로드.
- 발표 자료 제작과 리허설(발표 12/9, 자료 제출 12/8).
- 시연용 시드 고정과 예비 화면 준비.
