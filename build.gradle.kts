import org.gradle.external.javadoc.JavadocMemberLevel
import org.gradle.external.javadoc.StandardJavadocDocletOptions

plugins {
    application
}

group = "org"
version = "1.0"

repositories { mavenCentral() }

val os = System.getProperty("os.name").lowercase()
val arm = System.getProperty("os.arch") in listOf("aarch64", "arm64")
val fxPlatform = when {
    os.startsWith("mac") -> if (arm) "mac-aarch64" else "mac"
    os.startsWith("windows") -> "win"
    else -> if (arm) "linux-aarch64" else "linux"
}

dependencies {
    for (module in listOf("base", "graphics", "controls")) {
        implementation("org.openjfx:javafx-$module:17.0.10:$fxPlatform") { isTransitive = false }
    }
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application { mainClass.set("org.Main") }
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(17)
}
tasks.test { useJUnitPlatform() }

tasks.javadoc {
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        charSet = "UTF-8"
        docEncoding = "UTF-8"
        memberLevel = JavadocMemberLevel.PACKAGE
        windowTitle = "Cat Parcel API"
        docTitle = "Cat Parcel API"
        noTimestamp(true)
    }
}

tasks.jar {
    archiveFileName.set("CatParcel.jar")
    manifest { attributes["Main-Class"] = application.mainClass.get() }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    exclude("module-info.class", "META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA")
    from(configurations.runtimeClasspath.get().map { zipTree(it) })
}
