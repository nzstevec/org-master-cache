FROM 716279406662.dkr.ecr.ap-southeast-2.amazonaws.com/amazoncorretto:21-alpine-jdk
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring
ARG DEPENDENCY=application/build/dependency
COPY ${DEPENDENCY}/BOOT-INF/lib /app/lib
COPY ${DEPENDENCY}/META-INF /app/META-INF
COPY ${DEPENDENCY}/BOOT-INF/classes /app
ENTRYPOINT ["java","-Dorg.apache.commons.logging.Log=org.apache.commons.logging.impl.NoOpLog","-cp","app:app/lib/*","nz.govt.nzqa.orgmastercache.application.OrgMasterCacheApplication"]
