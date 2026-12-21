param([switch]$Publish, [string]$Notes)
$ErrorActionPreference = 'Stop'
function Invoke-Checked {
    param($Program)
    & $Program @args
    if ($LASTEXITCODE -ne 0) { throw "$Program failed ($LASTEXITCODE)" }
}

Push-Location $PSScriptRoot
try {
    $repo = 'dmon2023/theThreeLegacies'
    $properties = Get-Content gradle.properties | Where-Object { $_ -match '^(mod_version|archives_base_name|minecraft_version)=' } | ConvertFrom-StringData
    $config = @{}
    foreach ($entry in $properties) { $config += $entry }
    if ($config.mod_version -notmatch '^\d+\.\d+\.\d+$') { throw 'Invalid mod_version' }
    $tag = "v$($config.mod_version)"
    $file = "$($config.archives_base_name)-$($config.mod_version).jar"
    $jar = Join-Path $PSScriptRoot "build/libs/$file"
    $gradle = (Get-Command gradle.bat -ErrorAction SilentlyContinue).Source
    if (!$gradle) {
        $gradle = (Get-Item "$HOME\.gradle\wrapper\dists\gradle-9.9.4-bin\*\gradle-9.9.4\bin\gradle.bat" | Select-Object -First 1).FullName
    }
    if (!$gradle) { throw 'Gradle 9.9.4 missing' }
    if ($Publish) {
        if ([string]::IsNullOrWhiteSpace($Notes)) { throw 'Bitte deutsche und englische Release-Notizen mit -Notes angeben.' }
        $gh = (Get-Command gh.exe -ErrorAction SilentlyContinue).Source
        if (!$gh) { $gh = "$env:ProgramFiles\GitHub CLI\gh.exe" }
        if ((Invoke-Checked git remote get-url origin) -notmatch '^https://github\.com/dmon2023/theThreeLegacies(\.git)?$') { throw 'Unexpected origin' }
        if ((Invoke-Checked git branch --show-current) -ne 'main' -or (Invoke-Checked git status --porcelain)) { throw 'Bitte zuerst alle Aenderungen auf main committen.' }
        $commit = Invoke-Checked git rev-parse HEAD
        if (Invoke-Checked git ls-remote origin "refs/tags/$tag") { throw "$tag existiert bereits." }
        Invoke-Checked $gh repo view $repo --json viewerPermission
    }
    Invoke-Checked $gradle build runGameTest
    $hash = (Get-FileHash -LiteralPath $jar -Algorithm SHA256).Hash
    Write-Host "$file SHA256 $hash"
    if (!$Publish) { Write-Host 'Probelauf abgeschlossen. Keine Veroeffentlichung.'; return }
    if ((Invoke-Checked git status --porcelain) -or (Invoke-Checked git rev-parse HEAD) -ne $commit) { throw 'Projekt wurde beim Build geaendert.' }
    $dest = Join-Path '\\192.168.178.1\fritz.nas\Dokumente' $file
    if (!(Test-Path -LiteralPath $dest)) { [IO.File]::Copy($jar, $dest, $false) }
    if ((Get-FileHash -LiteralPath $dest -Algorithm SHA256).Hash -ne $hash) { throw 'NAS SHA256 mismatch' }
    Invoke-Checked git push origin "${commit}:refs/heads/main"
    $body = "Minecraft $($config.minecraft_version) | Fabric`n`n$Notes`n`nSHA-256: $hash"
    Invoke-Checked $gh release create $tag $jar --repo $repo --target $commit --title "The Three Legacies $tag" --notes $body
} finally {
    Pop-Location
}
