plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
}

dependencies {
    implementation(plugin(libs.plugins.errorprone))
    implementation(plugin(libs.plugins.nullaway))
    implementation(plugin(libs.plugins.sonatypePublish))
    implementation(plugin(libs.plugins.spotbugs))
    implementation(libs.checkstyle)
    implementation(libs.pmd)
}

fun DependencyHandlerScope.plugin(plugin: Provider<PluginDependency>) =
    plugin.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }