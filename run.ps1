$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$srcDir = Join-Path $projectRoot "src/main/java"
$resourcesStaticDir = Join-Path $projectRoot "src/main/resources/static"
$outDir = Join-Path $projectRoot "out"

if (-not (Test-Path $srcDir)) {
  throw "Source directory not found: $srcDir"
}

if (Test-Path $outDir) {
  Remove-Item -Recurse -Force $outDir
}
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$javaFiles = Get-ChildItem -Path $srcDir -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
if ($javaFiles.Count -eq 0) {
  throw "No Java files found under: $srcDir"
}

Write-Host "Compiling Java..." -ForegroundColor Cyan
& javac -encoding UTF8 -d $outDir @javaFiles
if ($LASTEXITCODE -ne 0) {
  throw "Compilation failed. Fix the Java errors above and run again."
}

Write-Host "Copying frontend resources..." -ForegroundColor Cyan
$targetStaticDir = Join-Path $outDir "static"
if (Test-Path $targetStaticDir) {
  Remove-Item -Recurse -Force $targetStaticDir
}
Copy-Item -Recurse -Force $resourcesStaticDir $targetStaticDir

Write-Host "Starting server on http://localhost:8080 ..." -ForegroundColor Green
& java -cp $outDir com.student.result.MainServer

