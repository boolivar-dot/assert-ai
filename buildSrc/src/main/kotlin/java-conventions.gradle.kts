plugins {
    java
    id("jacoco")
    id("pmd")
    id("checkstyle")
    id("com.github.spotbugs")
}

java {
    withJavadocJar()
    withSourcesJar()
}

tasks {
    named<JavaCompile>("compileJava") {
        options.release = 8
    }
    named<Test>("test") {
        providers.systemProperty("assert-ai.model").orNull?.let {
            systemProperty("assert-ai.model", it)
        }
        useJUnitPlatform() {
            providers.gradleProperty("testTags").orNull?.let {
                includeTags(it)
            }
        }
        finalizedBy("jacocoTestReport")
    }
    withType<Javadoc>().configureEach {
        options {
            this as CoreJavadocOptions
            addBooleanOption("Xdoclint:none", true)
        }
    }
    named<JacocoReport>("jacocoTestReport") {
        reports {
            xml.required = true
        }
    }
    named("jar") {
        dependsOn("check")
    }
}

checkstyle {
    configDirectory = file("$rootDir/gradle/config/checkstyle")
    toolVersion = com.puppycrawl.tools.checkstyle.Checker::class.java.`package`.implementationVersion
}

pmd {
    isConsoleOutput = true
    ruleSets = listOf("ruleset.xml")
    toolVersion = net.sourceforge.pmd.PMDVersion.VERSION
}

tasks.named<Pmd>("pmdTest") {
    ruleSets = listOf("test-ruleset.xml")
}

tasks.withType<Pmd>().configureEach {
    pmdClasspath += files("$rootDir/gradle/config/pmd")
}

spotbugs {
    omitVisitors = listOf("FindReturnRef")
    excludeFilter = file("$rootDir/gradle/config/spotbugs/exclude.xml")
}

repositories {
    mavenCentral()
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    testImplementation(platform(libs.findLibrary("mockito.bom").get()))
    testImplementation(libs.findBundle("testing").get())
    testRuntimeOnly(libs.findBundle("testing.runtime").get())
}
