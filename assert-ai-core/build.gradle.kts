plugins {
    id("java-conventions")
    `java-library`
}

dependencies {
    implementation(libs.openai.java)
    testImplementation(libs.bundles.testing)
    testRuntimeOnly(libs.bundles.testing.runtime)
}