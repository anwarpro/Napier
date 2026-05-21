import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpackConfig

plugins {
    alias(libs.plugins.kotlin.js)
}

dependencies {
    implementation(project(":napier"))
    implementation(project(":mpp-sample"))
    implementation(libs.kotlinx.coroutines.core)
}

kotlin {
    js {
        browser {
            runTask {
                devServerProperty.set(KotlinWebpackConfig.DevServer(
                    open = true,
                    port = 8080,
                    proxy = null,
                    contentBase = mutableListOf("${projectDir}/src/main/resources")
                ))
                mainOutputFileName = "main.js"
            }
            webpackTask {
                mainOutputFileName = "main.js"
            }
        }
    }
}
