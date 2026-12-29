param([string]$Jdk = $env:JAVA_HOME)
$ErrorActionPreference = "Stop"
Push-Location "$PSScriptRoot/.."
try {
    $plugin = (Resolve-Path "target/Tweakin-N-9.0.0-N.26.3-dev.2.jar").Path
    $classes = New-Item -Type Directory -Path ".port/qa-$([guid]::NewGuid())"
    & "$Jdk/bin/javac.exe" -encoding UTF-8 --release 25 -proc:none -cp "$plugin;.port/lib/*" -d "$classes" lab-tests/LanguageCheck.java
    if ($LASTEXITCODE) { throw "Language check compilation failed" }
    & "$Jdk/bin/java.exe" -cp "$classes;$plugin;.port/lib/*" com.github.sachin.tweakin.LanguageCheck
    if ($LASTEXITCODE) { throw "Language checks failed" }
    & "$Jdk/bin/javac.exe" -encoding UTF-8 --release 25 -proc:none -cp "$plugin;.port/lib/*" -d "$classes" lab-tests/Lab.java
    if ($LASTEXITCODE) { throw "Lab test compilation failed" }
    & "$Jdk/bin/jar.exe" --create --file .port/TweakinLab.jar -C "$classes" lab -C lab-tests plugin.yml
    if ($LASTEXITCODE) { throw "Lab test packaging failed" }
} finally { Pop-Location }
