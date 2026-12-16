# Local, offline build for standard KAMUCL version folders. No files written to Minecraft.
[CmdletBinding()]
param(
    [string]$Root = 'D:\游戏\Minecraft\KAMUCL',
    [string]$JavaHome,
    [string[]]$Versions = @('26.3','26.4')
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
if (-not $JavaHome) {
    $JavaHome = (Get-ChildItem -LiteralPath "$Root\runtimes" -Directory -Filter 'jre-25*' |
        Where-Object { Test-Path -LiteralPath "$($_.FullName)\bin\javac.exe" } | Select-Object -First 1).FullName
}
if (-not $JavaHome) { throw 'Pass -JavaHome with the path of a JDK 25 installation.' }
$work = Join-Path $PSScriptRoot "build\compile-$([Guid]::NewGuid().ToString('N'))"
$source = (Get-ChildItem -LiteralPath "$PSScriptRoot\src" -Filter '*.java' -Recurse -File).FullName
$jarClasses = $null
foreach($version in $Versions) {
    if ($version -notin @('26.3','26.4')) { throw "Unsupported version $version" }
    $folder = Join-Path $Root "versions\$version-Fabric"
    $libraries = Join-Path $Root 'libraries'
    $api = Get-ChildItem -LiteralPath "$folder\mods" -Filter 'fabric-api-*.jar' -File | Select-Object -First 1
    $metadata = Get-Content -LiteralPath "$folder\$version-Fabric.json" -Encoding UTF8 -Raw | ConvertFrom-Json
    $jars = foreach($entry in $metadata.libraries) {
        if ($entry.name -match 'natives-|:osx-|:linux-|^ca\.weblite') {continue}
        $relative = $entry.downloads.artifact.path
        if (-not $relative) {
            $group, $artifact, $number, $tag = $entry.name.Split(':')
            $relative = $group.Replace('.','/') + "/$artifact/$number/$artifact-$number" + $(if($tag){"-$tag"}) + '.jar'
        }
        $file = Join-Path $libraries $relative
        if (Test-Path -LiteralPath $file) { $file }
    }
    $loader = $jars | Where-Object { $_ -match 'fabric-loader-' } | Select-Object -First 1
    if (-not $api -or -not $loader) {throw "Fabric API and Loader required in $folder"}
    $deps = New-Item -ItemType Directory -Path "$work\$version\deps" -Force
    $classes = New-Item -ItemType Directory -Path "$work\$version\classes" -Force
    foreach ($jarPath in @($api.FullName, $loader)) {
        $zip = [IO.Compression.ZipFile]::OpenRead($jarPath)
        try {
            foreach($e in $zip.Entries | Where-Object FullName -Match '^META-INF/jars/(fabric-api-base|fabric-command-api-v2|fabric-message-api-v1|fabric-networking-api-v1|mixinextras-fabric)-[a-zA-Z0-9.+_-]+\.jar$') {
                [IO.Compression.ZipFileExtensions]::ExtractToFile($e,(Join-Path $deps.FullName $e.Name),$true)
            }
        } finally { $zip.Dispose() }
    }
    $cp = (@("$folder\$version-Fabric.jar","$($deps.FullName)\*") + $jars) -join ';'
    & "$JavaHome\bin\javac.exe" -encoding UTF-8 -proc:none --release 25 -d $classes.FullName -cp $cp $source
    if ($LASTEXITCODE -ne 0) {throw "Failed to compile against $version"}
    Write-Output "OK $version"
    if (-not $jarClasses -or $version -eq '26.3') { $jarClasses = $classes.FullName }
}
if (-not $jarClasses) {throw 'Choose at least one version.'}
$output = Join-Path (Split-Path -Path $PSScriptRoot -Parent) 'ColorHelper-1.1.2+mc26.3-26.4.jar'
& "$JavaHome\bin\jar.exe" --create --date=2026-12-15T00:00:00Z --file $output -C $jarClasses . -C "$PSScriptRoot\resources" .
if ($LASTEXITCODE -ne 0) {throw 'Packaging failed'}
Get-FileHash -LiteralPath $output -Algorithm SHA256 | Format-List
