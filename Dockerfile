FROM bellsoft/liberica-native-image-kit-container:jdk-25-nik-25-musl AS build
WORKDIR /workspace
COPY gradlew build.gradle.kts settings.gradle.kts ./
COPY gradle/ gradle/
COPY src/ src/
RUN SPRING_PROFILES_ACTIVE=prod ./gradlew --no-daemon nativeCompile

FROM bellsoft/alpaquita-linux-base:musl
RUN apk add --no-cache zlib
WORKDIR /app
COPY --from=build /workspace/build/native/nativeCompile/backend /app/backend
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
USER 10001:10001
ENTRYPOINT ["/app/backend"]
