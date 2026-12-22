set -euo pipefail
RUNNER_TEMP=${RUNNER_TEMP:-/tmp}
mkdir -p "$RUNNER_TEMP/rfetch"
cat > "$RUNNER_TEMP/rfetch/settings.gradle" <<'G'
rootProject.name = 'rfetch'
G
cat > "$RUNNER_TEMP/rfetch/build.gradle" <<'G'
repositories { mavenCentral() }
configurations { aa { transitive = false } }
dependencies {
  ['14-robolectric-10818077-i7', '16-robolectric-13921718-i7', '9-robolectric-4913185-2-i7'].each {
    aa "org.robolectric:android-all-instrumented:$it"
  }
}
tasks.register('place') {
  doLast {
    def lenient = configurations.aa.resolvedConfiguration.lenientConfiguration
    lenient.unresolvedModuleDependencies.each { println "unresolved ${it.selector}" }
    lenient.artifacts.each { a ->
      def v = a.moduleVersion.id.version
      def dir = new File(System.getProperty('user.home'), ".m2/repository/org/robolectric/android-all-instrumented/$v")
      dir.mkdirs()
      def jar = new File(dir, "android-all-instrumented-${v}.jar")
      if (!jar.exists()) { java.nio.file.Files.copy(a.file.toPath(), jar.toPath()) }
      new File(dir, "android-all-instrumented-${v}.pom").text = """<project><modelVersion>4.0.0</modelVersion><groupId>org.robolectric</groupId><artifactId>android-all-instrumented</artifactId><version>${v}</version></project>"""
      println "placed ${jar} ${jar.length()}"
    }
  }
}
G
./gradlew --no-daemon --no-configuration-cache -p "$RUNNER_TEMP/rfetch" place
