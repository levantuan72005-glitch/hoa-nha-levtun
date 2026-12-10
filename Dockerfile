# Hoa nhà LevTun — Dockerfile deploy lên Render (hoặc bất kỳ host Docker nào)
# Build WAR bằng JDK 21, chạy bằng Tomcat 10.1 ở context path / (ROOT.war)

# ---------- Stage 1: build ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /build

# Tải các thư viện cần thiết từ Maven Central
RUN mkdir -p lib && cd lib && \
    curl -fsSL -O https://repo1.maven.org/maven2/jakarta/servlet/jakarta.servlet-api/6.0.0/jakarta.servlet-api-6.0.0.jar && \
    curl -fsSL -O https://repo1.maven.org/maven2/jakarta/servlet/jsp/jakarta.servlet.jsp-api/3.1.1/jakarta.servlet.jsp-api-3.1.1.jar && \
    curl -fsSL -O https://repo1.maven.org/maven2/jakarta/servlet/jsp/jstl/jakarta.servlet.jsp.jstl-api/3.0.1/jakarta.servlet.jsp.jstl-api-3.0.1.jar && \
    curl -fsSL -O https://repo1.maven.org/maven2/org/glassfish/web/jakarta.servlet.jsp.jstl/3.0.1/jakarta.servlet.jsp.jstl-3.0.1.jar && \
    curl -fsSL -O https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar

COPY src ./src
COPY web ./web

# Biên dịch toàn bộ Java
RUN mkdir -p classes && \
    find src/java -name "*.java" > sources.txt && \
    javac -encoding UTF-8 -cp "lib/*" -d classes @sources.txt

# Đóng WAR: web/ + WEB-INF/classes + WEB-INF/lib
# (chỉ JSTL + MySQL driver; servlet/jsp API do Tomcat cung cấp, không đóng vào)
RUN mkdir -p war/WEB-INF/classes war/WEB-INF/lib && \
    cp -r web/. war/ && \
    rm -f war/META-INF/context.xml && \
    cp -r classes/. war/WEB-INF/classes/ && \
    cp lib/jakarta.servlet.jsp.jstl-api-3.0.1.jar \
       lib/jakarta.servlet.jsp.jstl-3.0.1.jar \
       lib/mysql-connector-j-8.4.0.jar \
       war/WEB-INF/lib/ && \
    cd war && jar -cf ../ROOT.war . && cd .. && ls -lh ROOT.war

# ---------- Stage 2: runtime ----------
FROM tomcat:10.1-jdk21
WORKDIR /usr/local/tomcat

# Xóa webapp mặc định, deploy app ở context path /
RUN rm -rf webapps/ROOT webapps/docs webapps/examples webapps/host-manager webapps/manager
COPY --from=build /build/ROOT.war webapps/ROOT.war

# Render cấp cổng qua biến môi trường PORT (mặc định 8080 khi chạy local)
EXPOSE 8080
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" conf/server.xml && exec catalina.sh run"]
