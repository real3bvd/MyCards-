$ErrorActionPreference = "Stop"

$javafxVersion = "17.0.6"
$openJfxRoot = Join-Path $env:USERPROFILE ".m2\repository\org\openjfx"
$javafxJars = @(
    Join-Path $openJfxRoot "javafx-base\$javafxVersion\javafx-base-$javafxVersion-win.jar"
    Join-Path $openJfxRoot "javafx-graphics\$javafxVersion\javafx-graphics-$javafxVersion-win.jar"
    Join-Path $openJfxRoot "javafx-controls\$javafxVersion\javafx-controls-$javafxVersion-win.jar"
)

foreach ($jar in $javafxJars) {
    if (-not (Test-Path -LiteralPath $jar)) {
        throw "Missing JavaFX jar: $jar. Run 'mvn clean javafx:run' once after installing Maven, or download JavaFX $javafxVersion."
    }
}

$classesDir = Join-Path $PSScriptRoot "target\classes"
$resourcesDir = Join-Path $PSScriptRoot "src\main\resources"
New-Item -ItemType Directory -Force -Path $classesDir | Out-Null

$sources = Get-ChildItem -Path (Join-Path $PSScriptRoot "src\main\java\com\mycards\flashcards") -Filter "*.java" -Recurse
$classpath = ($javafxJars -join [IO.Path]::PathSeparator)

javac -cp $classpath -d $classesDir @($sources.FullName)
Copy-Item -Path (Join-Path $resourcesDir "*") -Destination $classesDir -Recurse -Force

$runtimeClasspath = ((@($classesDir) + $javafxJars) -join [IO.Path]::PathSeparator)
java -cp $runtimeClasspath com.mycards.flashcards.FlashcardApp
