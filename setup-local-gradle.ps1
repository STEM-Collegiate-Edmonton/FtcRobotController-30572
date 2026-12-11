$ErrorActionPreference = 'Stop'

$templateRoot = Join-Path $PSScriptRoot 'gradle-templates'
foreach ($template in Get-ChildItem -LiteralPath $templateRoot -File -Recurse) {
    $relativePath = $template.FullName.Substring($templateRoot.Length + 1)
    $destination = Join-Path $PSScriptRoot $relativePath
    if (Test-Path -LiteralPath $destination) {
        continue
    }

    [System.IO.File]::Copy($template.FullName, $destination)
    Write-Output "Created $relativePath"
}
