$ErrorActionPreference = "Stop"

if ($env:JAVA_HOME -and $env:JAVA_HOME.EndsWith("\bin")) {
    $env:JAVA_HOME = Split-Path -Parent $env:JAVA_HOME
}
if (-not $env:JAVA_HOME -or -not (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
    $env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
}

$SdkRoot = "C:\Users\manav\AppData\Local\Android\Sdk"
$BuildTools = "$SdkRoot\build-tools\36.0.0"
$AndroidJar = "$SdkRoot\platforms\android-34\android.jar"

$AppDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$BuildDir = Join-Path $AppDir "build"
$GenDir = Join-Path $BuildDir "gen"
$ObjDir = Join-Path $BuildDir "obj"
$DexDir = Join-Path $BuildDir "dex"
$ResZip = Join-Path $BuildDir "res.zip"
$UnalignedApk = Join-Path $BuildDir "app-unaligned.apk"
$AlignedApk = Join-Path $BuildDir "app-aligned.apk"
$FinalApk = Join-Path $BuildDir "AndroidDoctor.apk"
$Keystore = Join-Path $AppDir "androiddoctor.keystore"
$IconPath = Join-Path $AppDir "res\drawable\ic_launcher.png"

if (Test-Path $BuildDir) { Remove-Item -Recurse -Force $BuildDir }
New-Item -ItemType Directory -Force -Path $GenDir, $ObjDir, $DexDir | Out-Null
New-Item -ItemType Directory -Force -Path (Split-Path -Parent $IconPath) | Out-Null

# 1. Generate clean PNG BitmapDrawable icon (works on ALL Android 5.1+ including ColorOS!)
Add-Type -AssemblyName System.Drawing
$bmp = New-Object System.Drawing.Bitmap(144, 144)
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$bgBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(13, 13, 13))
$g.FillRectangle($bgBrush, 0, 0, 144, 144)
$ringBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(29, 78, 216))
$g.FillEllipse($ringBrush, 16, 16, 112, 112)
$innerBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(25, 25, 25))
$g.FillEllipse($innerBrush, 26, 26, 92, 92)
$crossBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(255, 255, 255))
$g.FillRectangle($crossBrush, 62, 42, 20, 60)
$g.FillRectangle($crossBrush, 42, 62, 60, 20)
$g.Dispose()
$bmp.Save($IconPath, [System.Drawing.Imaging.ImageFormat]::Png)
$bmp.Dispose()

# 2. Compile resources
Write-Output "[1/6] Compiling resources..."
& "$BuildTools\aapt2.exe" compile --dir (Join-Path $AppDir "res") -o $ResZip
if ($LASTEXITCODE -ne 0) { throw "aapt2 compile failed" }

# 3. Link resources
Write-Output "[2/6] Linking resources..."
& "$BuildTools\aapt2.exe" link -o $UnalignedApk `
    -I $AndroidJar `
    --manifest (Join-Path $AppDir "AndroidManifest.xml") `
    --java $GenDir `
    --min-sdk-version 21 `
    --target-sdk-version 34 `
    $ResZip
if ($LASTEXITCODE -ne 0) { throw "aapt2 link failed" }

# 4. Compile Java
Write-Output "[3/6] Compiling Java..."
$JavaFiles = @(Get-ChildItem -Path (Join-Path $AppDir "src"), $GenDir -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName)
& javac --release 8 -classpath $AndroidJar -d $ObjDir $JavaFiles
if ($LASTEXITCODE -ne 0) { throw "javac failed" }

# 5. Package classes into a jar (avoids Windows cmd line length limit) and dex with d8
Write-Output "[4/6] Dexing with d8..."
$ClassesJar = Join-Path $BuildDir "classes.jar"
& jar cf $ClassesJar -C $ObjDir .
if ($LASTEXITCODE -ne 0) { throw "jar failed" }
& "$BuildTools\d8.bat" --min-api 21 --lib $AndroidJar --output $DexDir $ClassesJar
if ($LASTEXITCODE -ne 0) { throw "d8 failed" }

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open($UnalignedApk, [System.IO.Compression.ZipArchiveMode]::Update)
[System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, (Join-Path $DexDir "classes.dex"), "classes.dex") | Out-Null
$zip.Dispose()

# 6. Align APK
Write-Output "[5/6] Aligning APK..."
& "$BuildTools\zipalign.exe" -f -p 4 $UnalignedApk $AlignedApk
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }

if (-not (Test-Path $Keystore)) {
    & keytool -genkeypair -v -keystore $Keystore -storepass android -alias doctor -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=AndroidDoctor,O=Local,C=IN"
    if ($LASTEXITCODE -ne 0) { throw "keytool failed" }
}

# 7. Sign APK (v1 + v2 + v3 for Android 5.1 through Android 16+)
Write-Output "[6/6] Signing APK..."
& "$BuildTools\apksigner.bat" sign `
    --ks $Keystore `
    --ks-pass pass:android `
    --key-pass pass:android `
    --v1-signing-enabled true `
    --v2-signing-enabled true `
    --v3-signing-enabled true `
    --out $FinalApk `
    $AlignedApk
if ($LASTEXITCODE -ne 0) { throw "apksigner failed" }

Write-Output "BUILD SUCCESS: $FinalApk"
Get-Item $FinalApk | Select-Object Name, Length
