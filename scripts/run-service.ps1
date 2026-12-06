
param(
    [Parameter(Mandatory = $true)]
    [ValidateSet(
        "user-service",
        "product-service",
        "order-service",
        "api-gateway"
    )]
    [string]$Service
)

$ErrorActionPreference = "Stop"

# Locate the project root
$projectRoot = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $projectRoot ".env"

if (-not (Test-Path $envFile)) {
    throw ".env file not found: $envFile"
}

# JWT key paths for User Service
if ($Service -eq "user-service") {
    $env:JWT_PRIVATE_KEY_PATH = Join-Path `
        $projectRoot "secrets\jwt\private.pem"

    $env:JWT_PUBLIC_KEY_PATH = Join-Path `
        $projectRoot "secrets\jwt\public.pem"
}


# Load environment variables
foreach ($line in Get-Content $envFile) {
    $line = $line.Trim()

    if (-not $line -or $line.StartsWith("#")) {
        continue
    }

    $parts = $line -split "=", 2

    if ($parts.Count -ne 2) {
        throw "Invalid .env entry"
    }

    $name = $parts[0].Trim()
    $value = $parts[1].Trim()

    if ($name -notmatch '^[A-Za-z_][A-Za-z0-9_]*$') {
        throw "Invalid environment variable name: $name"
    }

    [Environment]::SetEnvironmentVariable(
        $name,
        $value,
        "Process"
    )
}

Write-Host "Environment variables loaded."

# Start the selected service
Push-Location $projectRoot

try {
    & ".\mvnw.cmd" -pl $Service spring-boot:run

    if ($LASTEXITCODE -ne 0) {
        throw "Service '$Service' failed with exit code $LASTEXITCODE"
    }
}
finally {
    Pop-Location
}
