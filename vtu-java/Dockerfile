FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY src src
COPY web web
RUN javac --release 17 -d out -sourcepath src src/portal/Main.java
EXPOSE 8080
CMD ["java","-cp","out","portal.Main"]
