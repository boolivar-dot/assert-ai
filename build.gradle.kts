buildscript {
    dependencies {
        components {
            withModule("com.kohlschutter.junixsocket:junixsocket-core") {
                allVariants {
                    withFiles {
                        removeAllFiles()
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
