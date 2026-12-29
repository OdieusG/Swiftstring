plugins {
    base
}

allprojects {
    group = rootProject.providers.gradleProperty("mod_group").get()
}
