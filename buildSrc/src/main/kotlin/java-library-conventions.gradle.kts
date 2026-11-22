plugins {
    `java-library`
    id("java-conventions")
    id("io.github.boolivar.sonatype-portal-publish")
}

tasks.withType<Jar>().configureEach {
    metaInf {
        from(rootProject.file("LICENSE"))
    }
}

publishing {
    publications {
        register<MavenPublication>("maven") {
            from(components["java"])
            afterEvaluate {
                pom {
                    name = "$groupId:$artifactId"
                    description = "AI-powered assertions for Java tests"
                    url = "https://github.com/boolivar/assert-ai"
                    inceptionYear = "2026"
                    licenses {
                        license {
                            name = "MIT License"
                            url = "https://raw.githubusercontent.com/boolivar/assert-ai/$version/LICENSE"
                        }
                    }
                    developers {
                        developer {
                            id = "boolivar"
                            name = "Aleksey Krichevskiy"
                            email = "boolivar@gmail.com"
                            organizationUrl = "https://github.com/boolivar"
                        }
                    }
                    scm {
                        connection = "scm:git:https://github.com/boolivar/assert-ai.git"
                        developerConnection = "scm:git:ssh://git@github.com/boolivar/assert-ai.git"
                        url = "https://github.com/boolivar/assert-ai"
                    }
                }
            }
        }
    }
}

sonatypePublish {
    autoPublish = providers.gradleProperty("mavenCentralAutoPublish").orNull.toBoolean()
}
