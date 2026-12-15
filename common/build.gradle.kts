plugins {
    `shadow-plugin`
}

project.group = "${rootProject.group}.core"

dependencies {
    compileOnly(libs.bundles.adventure)
    compileOnly(libs.fusion.core)

    api(libs.hikari.cp)
}