// Voxelyn Food HUD. The plugin sets up Java, the API, Minecraft, the manifest check and runServer/runClient.
plugins {
    id("net.voxelyn.mod")
}

version = providers.gradleProperty("modVersion").get()
group = "net.voxelyn.foodhud"

tasks.jar {
    archiveBaseName.set("voxelyn-foodhud")
    from("LICENSE", "NOTICE.md")
}
