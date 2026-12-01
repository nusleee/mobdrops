MobDrops - Paper 1.20.4 / MythicMobs 5.x 연동 드랍 테이블 GUI 플러그인

[빌드]
1. JDK 17 이상 설치
2. IntelliJ IDEA 로 이 폴더 Open -> Gradle 탭 -> Tasks > build > jar
3. build/libs/MobDrops.jar

[설치]
plugins/ 에 MobDrops.jar 를 넣고 서버 재시작 (MythicMobs 가 있으면 자동 연동)

[사용]
/mobdrops                     GUI 열기 (OP 전용, 권한: mobdrops.admin)
/mobdrops edit <몹>           특정 몹 편집 화면 바로 열기 (예: mythic:SkeletonKing, vanilla:ZOMBIE)
/mobdrops list                등록된 테이블 목록
/mobdrops copy <원본> <대상>  드랍 테이블 복사
/mobdrops multiplier [값]     전역 확률 배율 (이벤트용)
/mobdrops reload              설정 다시 불러오기

데이터: plugins/MobDrops/drops.yml  (서버 시작 시 backups/ 폴더에 자동 백업)
