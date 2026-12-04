
@echo off
setlocal

REM ==========================================
REM PROOFCHAIN - EXPORTACAO DO CODIGO-FONTE
REM ==========================================

set "ROOT=%~dp0"
set "OUTPUT=%ROOT%proofchain_codigo_completo.txt"

echo.
echo ==========================================
echo   EXPORTANDO CODIGO-FONTE PROOFCHAIN
echo ==========================================
echo.

powershell -NoProfile -ExecutionPolicy Bypass -Command ^
"$root = (Resolve-Path -LiteralPath '%ROOT%').Path; ^
$out = '%OUTPUT%'; ^
$excludedDirs = @('.git','.idea','.vscode','.vs','node_modules','target','dist','build','coverage','.gradle','.next','.nuxt','.output','vendor','out','bin','obj'); ^
$excludedNames = @('.env','.env.local','.env.production','.env.development'); ^
$extensions = @('.java','.kt','.groovy','.scala','.xml','.yml','.yaml','.properties','.sql','.json','.md','.txt','.js','.jsx','.ts','.tsx','.vue','.html','.css','.scss','.sass','.less','.bat','.cmd','.ps1','.sh','.gradle','.toml','.ini','.conf','.config','.properties','.gitignore','.dockerignore','.prisma','.graphql','.proto','.tf','.hcl','.dockerfile','.c','.cpp','.h','.cs','.go','.rs','.php','.py'); ^
$specialNames = @('Dockerfile','docker-compose.yml','docker-compose.yaml','pom.xml','mvnw','mvnw.cmd','gradlew','gradlew.bat','Makefile','Jenkinsfile','.gitignore','.dockerignore','.editorconfig','vite.config.js','vite.config.ts','tsconfig.json'); ^
$files = Get-ChildItem -LiteralPath $root -Recurse -File | Where-Object { ^
    $relative = $_.FullName.Substring($root.Length).TrimStart('\'); ^
    $parts = $relative -split '\\'; ^
    $skip = $false; ^
    foreach ($part in $parts) { if ($excludedDirs -contains $part) { $skip = $true } }; ^
    -not $skip -and ^
    ($extensions -contains $_.Extension.ToLower() -or $specialNames -contains $_.Name) -and ^
    ($excludedNames -notcontains $_.Name) -and ^
    $_.Name -notmatch '(^\.env|\.pem$|\.key$|\.p12$|\.pfx$|\.jks$|secret|credential|password)' -and ^
    $_.Length -lt 2MB ^
} | Sort-Object FullName; ^
$utf8 = New-Object System.Text.UTF8Encoding($true); ^
$writer = New-Object System.IO.StreamWriter($out, $false, $utf8); ^
$count = 0; ^
try { ^
    foreach ($file in $files) { ^
        $relative = $file.FullName.Substring($root.Length).TrimStart('\'); ^
        $writer.WriteLine(''); ^
        $writer.WriteLine('============================================================'); ^
        $writer.WriteLine('ARQUIVO: ' + $relative); ^
        $writer.WriteLine('============================================================'); ^
        $writer.WriteLine([System.IO.File]::ReadAllText($file.FullName)); ^
        $count++; ^
    } ^
} finally { $writer.Close() }; ^
Write-Host ''; ^
Write-Host ('Arquivos exportados: ' + $count); ^
Write-Host ('Resultado: ' + $out)"

if errorlevel 1 (
    echo.
    echo ERRO NA EXPORTACAO.
) else (
    echo.
    echo EXPORTACAO CONCLUIDA!
    echo Arquivo: %OUTPUT%
)

pause
