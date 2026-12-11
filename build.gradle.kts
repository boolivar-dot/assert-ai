buildscript {
    dependencies {
        components {
            withModule("pl.allegro.tech.build:axion-release-plugin") {
                allVariants {
                    withDependencies {
                        val group = "com.kohlschutter.junixsocket"
                        val core = find { it.group == group && it.name == "junixsocket-core" }
                        if (core != null) {
                            val version = core.versionConstraint.requiredVersion
                            remove(core)
                            add("$group:junixsocket-common:$version")
                            add("$group:junixsocket-native-common:$version")
                        }
                    }
                }
            }
        }
    }
}

plugins {
    alias(libs.plugins.sonarqube)
    alias(libs.plugins.versioning)
}

scmVersion {
    tag.prefix = ""
    useHighestVersion = true
    releaseOnlyOnReleaseBranches = true
    versionIncrementer("incrementMinorIfNotOnRelease", mapOf(
            "releaseBranchPattern" to "(?>release|(?>hot)?fix)/.+"
        )
    )
    branchVersionCreator = mapOf(
        "master" to "simple",
        "release/.*" to "simple",
        ".*" to "versionWithBranch"
    )
}

group = "io.github.boolivar.assertai"
version = scmVersion.version

subprojects {
    group = rootProject.group
    version = rootProject.version
}
