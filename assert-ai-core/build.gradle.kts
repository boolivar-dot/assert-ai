plugins {
    id("java-library-conventions")
}

dependencies {
    api(libs.openai.java)
    testImplementation(libs.bundles.testcontainers)
}
