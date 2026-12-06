# ---- 1단계: 빌드 ----
# 컴파일에는 JDK가 필요하다. 이 단계의 결과물(app.jar)만 다음 단계로 넘어가고 나머지는 버려진다.
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace

# 잘 안 바뀌는 빌드 설정을 먼저 복사한다. 이 파일들이 그대로면 아래 의존성 레이어는 캐시를 쓴다.
COPY gradlew settings.gradle.kts build.gradle.kts ./
# 폴더는 내용물만 복사되므로 대상에 폴더 이름을 적어 gradle/wrapper 구조를 유지한다.
COPY gradle gradle
# 의존성(와 Gradle 배포본)만 미리 받아 레이어로 남긴다. 소스만 바뀌면 이 단계는 CACHED.
RUN ./gradlew dependencies --no-daemon

# 자주 바뀌는 소스는 마지막에 복사한다.
COPY src src
RUN ./gradlew bootJar --no-daemon

# ---- 2단계: 실행 ----
# 실행에는 JRE면 충분하다. 컴파일러, Gradle, 소스 코드가 없어 이미지가 작고 공격 면도 줄어든다.
FROM eclipse-temurin:25-jre
WORKDIR /app

# non-root 사용자. k8s의 runAsNonRoot는 이름이 아니라 숫자 UID로 root 여부를 검사하므로 숫자로 만든다.
RUN groupadd --system --gid 10001 appgroup \
 && useradd --system --uid 10001 --gid appgroup --no-create-home appuser

# 소유자를 바꾸지 않아 jar는 root 소유로 남는다. 앱 사용자는 읽기만 하고 덮어쓸 수 없다.
COPY --from=build /workspace/build/libs/app.jar app.jar

USER 10001
EXPOSE 8080
# exec 형식(JSON 배열)이라 java가 PID 1이 되어 k8s가 보내는 SIGTERM을 직접 받는다.
ENTRYPOINT ["java", "-jar", "app.jar"]
