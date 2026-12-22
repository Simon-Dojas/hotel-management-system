FROM eclipse-temurin:25-jdk AS build
WORKDIR /build
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
RUN sh mvnw -B -ntp verify

FROM eclipse-temurin:25-jre
COPY --from=build /build/target/hotel-management-system.jar /hotel.jar
USER 10001
ENTRYPOINT ["java", "-Duser.timezone=America/Argentina/Buenos_Aires", "-jar", "/hotel.jar"]
