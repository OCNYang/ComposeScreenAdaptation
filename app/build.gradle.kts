plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "dev.screensuit"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.screensuit"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    val compose = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(compose)
    androidTestImplementation(compose)
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material3:material3-window-size-class")
    implementation("androidx.compose.material3:material3-adaptive-navigation-suite")
    implementation("androidx.constraintlayout:constraintlayout-compose:1.1.1")
    implementation("androidx.compose.material3.adaptive:adaptive")
    implementation("androidx.compose.material3.adaptive:adaptive-layout")
    implementation("androidx.compose.material3.adaptive:adaptive-navigation")
    implementation("androidx.compose.material3.adaptive:adaptive-navigation3")
    implementation("androidx.navigation3:navigation3-runtime:1.2.2")
    implementation("androidx.navigation3:navigation3-ui:1.2.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-navigation3:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-core:1.13.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

// 离线源码查看器只打包示例代码，索引随 Kotlin 文件自动更新。
val sampleRoot = file("src/main/java/dev/screensuit")
val sampleSources = fileTree(sampleRoot) {
    include("system/*.kt", "layout/*.kt", "panes/*.kt", "nav/*.kt")
}
val sampleAssets = layout.buildDirectory.dir("generated/sampleAssets")
val packageSamples by tasks.registering(Sync::class) {
    from(sampleSources)
    into(sampleAssets.map { it.dir("samples") })
    doLast {
        val index = sampleSources.sortedBy { it.name }.flatMap { source ->
            Regex("""fun (\w+Demo)\(""").findAll(source.readText()).map {
                it.groupValues[1] + " " + source.relativeTo(sampleRoot).invariantSeparatorsPath
            }.toList()
        }
        destinationDir.resolve("index.txt").writeText(index.joinToString("\n"))
    }
}
android.sourceSets.getByName("main").assets.directories.add(sampleAssets.get().asFile.path)
tasks.named("preBuild") { dependsOn(packageSamples) }

// 同一套界面测试也可在没有连接设备的电脑上使用 Robolectric 运行。
android {
    testOptions.unitTests.isIncludeAndroidResources = true
    sourceSets.getByName("test").kotlin.directories.add("src/androidTest/java")
}
dependencies {
    testImplementation(platform("androidx.compose:compose-bom:2026.12.00"))
    testImplementation("androidx.test.ext:junit:1.3.0")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("org.robolectric:robolectric:4.18.1")
}
tasks.withType<Test>().configureEach {
    maxHeapSize = "1024m"
    systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
}
