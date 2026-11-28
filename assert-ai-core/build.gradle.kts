plugins {
    id("java-library-conventions")
}

description = "assert-ai core module"

dependencies {
    api(libs.openai.java)
    testImplementation(libs.bundles.testcontainers)
}
