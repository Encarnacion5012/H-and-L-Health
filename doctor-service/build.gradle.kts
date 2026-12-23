plugins {
    java
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

group = "com"
version = "0.0.1-SNAPSHOT"
description = "doctor-service"

val mapstructVersion = "1.6.3"
val blazePersistenceVersion = "1.6.20"

dependencies {
    // Spring Boot Starters
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-grpc-client")
    implementation("org.springframework.boot:spring-boot-starter-grpc-server")
    implementation("org.springframework.boot:spring-boot-starter-kafka")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("io.github.resilience4j:resilience4j-spring-boot3:2.3.0")

    implementation("com.github.f4b6a3:uuid-creator:6.1.0")

    // Database & Migrations
    runtimeOnly("org.postgresql:postgresql")
    implementation("org.springframework.boot:spring-boot-starter-liquibase")

    // OpenAPI / Swagger
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.0")

    // Shared Contracts
    implementation(project(":event-contracts"))
    implementation(project(":grpc-contracts"))

    // MapStruct & Lombok
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    implementation("org.mapstruct:mapstruct:$mapstructVersion")
    annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")
    annotationProcessor("org.mapstruct:mapstruct-processor:$mapstructVersion")

    // Blaze-Persistence (Core, Hibernate 7.1, Spring Data 4 & Entity Views)
    implementation(platform("com.blazebit:blaze-persistence-bom:$blazePersistenceVersion"))
    annotationProcessor(platform("com.blazebit:blaze-persistence-bom:$blazePersistenceVersion"))

    implementation("com.blazebit:blaze-persistence-core-api-jakarta")
    runtimeOnly("com.blazebit:blaze-persistence-core-impl-jakarta")
    runtimeOnly("com.blazebit:blaze-persistence-integration-hibernate-7.1")
    implementation("com.blazebit:blaze-persistence-integration-spring-data-4.0")

    implementation("com.blazebit:blaze-persistence-entity-view-api-jakarta")
    runtimeOnly("com.blazebit:blaze-persistence-entity-view-impl-jakarta")
    implementation("com.blazebit:blaze-persistence-integration-entity-view-spring-6.0")
    annotationProcessor("com.blazebit:blaze-persistence-entity-view-processor-jakarta:$blazePersistenceVersion")

    implementation("com.blazebit:blaze-persistence-integration-spring-data-webmvc-jakarta")
    implementation("com.blazebit:blaze-persistence-integration-jackson-jakarta")


    // Testing
    testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-grpc-client-test")
    testImplementation("org.springframework.boot:spring-boot-starter-grpc-server-test")
    testImplementation("org.springframework.boot:spring-boot-starter-kafka-test")
    testImplementation("org.springframework.boot:spring-boot-starter-liquibase-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}