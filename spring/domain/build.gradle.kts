plugins {
    `java-library`
}

dependencies {
    api("com.fasterxml.jackson.core:jackson-databind")
    compileOnly("org.springframework:spring-context")
    api("org.springframework.data:spring-data-commons")
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
