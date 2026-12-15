FROM eclipse-temurin:17-jdk

ADD mule/mule-standalone-4.12.0.tar.gz /opt/

ENV MULE_HOME=/opt/mule-standalone-4.12.0
WORKDIR /opt/mule-standalone-4.12.0

CMD ["/opt/mule-standalone-4.12.0/bin/mule"]
