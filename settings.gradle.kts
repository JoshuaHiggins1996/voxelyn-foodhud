// Builds against a checkout of the Voxelyn loader repo. Set voxelynDir in gradle.properties (or -PvoxelynDir=...)
// to where that checkout is; the default is the folder next to this one.
pluginManagement {
    val platform = providers.gradleProperty("voxelynDir").getOrElse("../inecraft-modapi")
    includeBuild("$platform/gradle-plugin")
}

rootProject.name = "voxelyn-foodhud"

includeBuild(providers.gradleProperty("voxelynDir").getOrElse("../inecraft-modapi"))
