param(
    [string]$Jdk = $env:JAVA_HOME,
    [string]$Paper,
    [string]$Original = "$PSScriptRoot/.port/Tweakin-9.0.1.jar",
    [string]$Upstream,
    [string]$Annotations = "$PSScriptRoot/.port/annotations-26.0.2.jar"
)
$ErrorActionPreference = 'Stop'
$javac = Join-Path $Jdk 'bin/javac.exe'
$jar = Join-Path $Jdk 'bin/jar.exe'
$Original = (Resolve-Path -LiteralPath $Original).Path
if ((Get-FileHash -LiteralPath $Original).Hash -ne 'B60A0EF4B1E18B3CCB7EAC1980C202C3417E51481DA6E32DA356D2FE4567615E') {
    throw 'Expected the original Tweakin 9.0.1 distribution'
}
if ($Upstream) { $Upstream = (Resolve-Path -LiteralPath $Upstream).Path }
if ($Paper) { $Paper = (Resolve-Path -LiteralPath $Paper).Path }
Push-Location $PSScriptRoot
try {
    $cache = New-Item -Type Directory -Path .port -Force
    if ($Paper) {
        $server = Get-ChildItem -LiteralPath "$Paper/versions" -Recurse -Filter 'paper-26.3.jar'
        $deps = Get-ChildItem -LiteralPath "$Paper/libraries" -Recurse -Filter '*.jar'
        if (@($server).Count -ne 1 -or !($deps.Name -contains 'paper-api-26.3.build.258-stable.jar')) {
            throw 'Point -Paper at an initialized Paper 26.3 build 258 server directory'
        }
        $lib = New-Item -Type Directory -Path "$cache/lib" -Force
        if (!(Test-Path -LiteralPath $Annotations)) {
            Invoke-WebRequest 'https://repo.maven.apache.org/maven2/org/jetbrains/annotations/26.0.2/annotations-26.0.2.jar' -OutFile $Annotations
        }
        if ((Get-FileHash -LiteralPath $Annotations).Hash -ne '2037BE378980D3BA9333E97955F3B2CDE392AA124D04CA73CE2EEE6657199297') {
            throw 'JetBrains annotations did not match version 26.0.2'
        }
        Copy-Item -LiteralPath $server.FullName -Destination $lib -Force
        Copy-Item -LiteralPath $deps.FullName -Destination $lib -Force
        Copy-Item -LiteralPath $Annotations -Destination $lib -Force
    }
    if (!(Test-Path .port/lib/paper-26.3.jar)) { throw 'Supply -Paper on the first build' }
    $env:TWEAKIN_JAR_TOOL = $jar
    $build = if ($Upstream) { node prepare.cjs "$Upstream" } else { node prepare.cjs }
    if ($LASTEXITCODE -or !$build) { throw 'Source preparation failed' }
    $classes = New-Item -Type Directory -Path "$build/classes"
    Push-Location $classes
    try {
        $pkg = 'com/github/sachin/tweakin'
        & $jar xf $Original "$pkg/acf" "$pkg/locales" "$pkg/morepersistentdatatypes" "$pkg/compat" "$pkg/BaseFlag.class" "$pkg/WGFlagManager.class" acf-minecraft_en.properties acf-core_en.properties
        if ($LASTEXITCODE) { throw 'Dependency extraction failed' }
    } finally { Pop-Location }
    Push-Location $build
    try {
        Get-ChildItem src/main/java -Recurse -Filter *.java |
            Where-Object { $_.FullName -notmatch '\\compat\\|\\(BaseFlag|WGFlagManager|SteerBoatPacketListener|SoundPacketListener|UpdateSignListener)\.java' } |
            ForEach-Object { Resolve-Path -Relative $_.FullName } | Set-Content -Encoding ascii sources
        & $javac -encoding UTF-8 --release 25 -proc:none -cp "$classes;$cache/lib/*" -d "$classes" '@sources'
        if ($LASTEXITCODE) { throw 'Compilation failed' }
        Set-Content -Encoding ascii manifest 'paperweight-mappings-namespace: mojang'
        & $jar --create --file plugin.jar --manifest manifest -C "$classes" . -C src/main/resources .
        if ($LASTEXITCODE) { throw 'Packaging failed' }
    } finally { Pop-Location }
    $out = New-Item -Type Directory -Path target -Force
    $file = "$out/Tweakin-N-9.0.0-N.26.3-dev.1.jar"
    Copy-Item -LiteralPath "$build/plugin.jar" -Destination $file -Force
    Get-FileHash $file
} finally { Pop-Location }
