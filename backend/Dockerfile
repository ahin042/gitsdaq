FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew --no-daemon dependencies --configuration runtimeClasspath
COPY src/main src/main
RUN ./gradlew --no-daemon bootJar
# 라이브러리를 풀어 두면 압축된 jar를 그대로 실행할 때보다 빨리 켜진다
RUN java -Djarmode=tools -jar build/libs/*.jar extract --destination /server --application-filename app.jar

FROM eclipse-temurin:21-jre
WORKDIR /server
COPY --from=build /server .
# 요청이 없으면 꺼졌다 다시 켜지므로, 한 번 켜 보며 읽은 클래스를 저장해 다음 시작을 줄인다
RUN java -XX:ArchiveClassesAtExit=app.jsa -XX:+UseSerialGC -Dspring.context.exit=onRefresh -jar app.jar
# Vercel은 80번으로 요청을 보낸다. 다른 곳에서는 PORT로 바꾼다
ENV PORT=80
CMD ["java", "-XX:SharedArchiveFile=app.jsa", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-jar", "app.jar"]
