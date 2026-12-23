param(
  [string]$LogoPath = "d:\HB\cars46\assets-raw\cars-46-logo.png",
  [string]$ProjectRoot = "d:\HB\cars46"
)

Add-Type -AssemblyName System.Drawing

function New-CenteredCanvas {
  param(
    [int]$Width,
    [int]$Height,
    [string]$BgHex,
    [System.Drawing.Image]$Logo,
    [double]$LogoMaxWidthRatio = 0.80,
    [double]$LogoMaxHeightRatio = 0.80,
    [bool]$Round = $false
  )

  $bmp = New-Object System.Drawing.Bitmap($Width, $Height, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
  $g = [System.Drawing.Graphics]::FromImage($bmp)
  $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
  $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
  $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
  $g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality

  $bgColor = if ($BgHex -eq "transparent") { [System.Drawing.Color]::Transparent } else { [System.Drawing.ColorTranslator]::FromHtml($BgHex) }
  $g.Clear($bgColor)

  if ($Round -and $BgHex -ne "transparent") {
    $g.Clear([System.Drawing.Color]::Transparent)
    $brush = New-Object System.Drawing.SolidBrush($bgColor)
    $g.FillEllipse($brush, 0, 0, $Width, $Height)
    $brush.Dispose()
  }

  $maxW = $Width * $LogoMaxWidthRatio
  $maxH = $Height * $LogoMaxHeightRatio
  $ratio = [Math]::Min($maxW / $Logo.Width, $maxH / $Logo.Height)
  $drawW = [int][Math]::Round($Logo.Width * $ratio)
  $drawH = [int][Math]::Round($Logo.Height * $ratio)
  $drawX = [int][Math]::Round(($Width - $drawW) / 2.0)
  $drawY = [int][Math]::Round(($Height - $drawH) / 2.0)

  $g.DrawImage($Logo, $drawX, $drawY, $drawW, $drawH)
  $g.Dispose()
  return $bmp
}

function Save-Png {
  param([System.Drawing.Bitmap]$Bmp, [string]$OutPath)
  $dir = Split-Path -Parent $OutPath
  if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
  $Bmp.Save($OutPath, [System.Drawing.Imaging.ImageFormat]::Png)
  $Bmp.Dispose()
}

$logo = [System.Drawing.Image]::FromFile($LogoPath)
$bg = "#171717"

# 1. Android legacy & round launcher icons
$androidRes = Join-Path $ProjectRoot "android\app\src\main\res"
$mipmapSizes = @{
  "mipmap-mdpi"    = @{ icon = 48;  fg = 108 }
  "mipmap-hdpi"    = @{ icon = 72;  fg = 162 }
  "mipmap-xhdpi"   = @{ icon = 96;  fg = 216 }
  "mipmap-xxhdpi"  = @{ icon = 144; fg = 324 }
  "mipmap-xxxhdpi" = @{ icon = 192; fg = 432 }
}

foreach ($entry in $mipmapSizes.GetEnumerator()) {
  $folder = Join-Path $androidRes $entry.Key
  $sz = $entry.Value.icon
  $fg = $entry.Value.fg
  Save-Png (New-CenteredCanvas -Width $sz -Height $sz -BgHex $bg -Logo $logo -LogoMaxWidthRatio 0.84 -LogoMaxHeightRatio 0.84) (Join-Path $folder "ic_launcher.png")
  Save-Png (New-CenteredCanvas -Width $sz -Height $sz -BgHex $bg -Logo $logo -LogoMaxWidthRatio 0.80 -LogoMaxHeightRatio 0.80 -Round $true) (Join-Path $folder "ic_launcher_round.png")
  Save-Png (New-CenteredCanvas -Width $fg -Height $fg -BgHex "transparent" -Logo $logo -LogoMaxWidthRatio 0.62 -LogoMaxHeightRatio 0.62) (Join-Path $folder "ic_launcher_foreground.png")
}

# 2. Android splash screens (all densities, dark theme #171717)
$splashSizes = @{
  "drawable"                = @(480, 320)
  "drawable-port-mdpi"      = @(320, 480)
  "drawable-port-hdpi"      = @(480, 800)
  "drawable-port-xhdpi"     = @(720, 1280)
  "drawable-port-xxhdpi"    = @(960, 1600)
  "drawable-port-xxxhdpi"   = @(1280, 1920)
  "drawable-land-mdpi"      = @(480, 320)
  "drawable-land-hdpi"      = @(800, 480)
  "drawable-land-xhdpi"     = @(1280, 720)
  "drawable-land-xxhdpi"    = @(1600, 960)
  "drawable-land-xxxhdpi"   = @(1920, 1280)
}
foreach ($entry in $splashSizes.GetEnumerator()) {
  $w = $entry.Value[0]
  $h = $entry.Value[1]
  $ratio = if ($w -lt $h) { 0.65 } else { 0.40 }
  Save-Png (New-CenteredCanvas -Width $w -Height $h -BgHex $bg -Logo $logo -LogoMaxWidthRatio $ratio -LogoMaxHeightRatio 0.35) (Join-Path (Join-Path $androidRes $entry.Key) "splash.png")
}

# 3. Play Store 512x512 icon
Save-Png (New-CenteredCanvas -Width 512 -Height 512 -BgHex $bg -Logo $logo -LogoMaxWidthRatio 0.84 -LogoMaxHeightRatio 0.84) (Join-Path $ProjectRoot "store-assets\playstore-icon-512x512.png")

# 4. iOS AppIcon (1024x1024 single-size Xcode 14+ format) & Splash (2732x2732)
$iosAssets = Join-Path $ProjectRoot "ios\App\App\Assets.xcassets"
if (Test-Path $iosAssets) {
  Save-Png (New-CenteredCanvas -Width 1024 -Height 1024 -BgHex $bg -Logo $logo -LogoMaxWidthRatio 0.82 -LogoMaxHeightRatio 0.82) (Join-Path $iosAssets "AppIcon.appiconset\AppIcon-512@2x.png")
  $splashDir = Join-Path $iosAssets "Splash.imageset"
  if (Test-Path $splashDir) {
    Save-Png (New-CenteredCanvas -Width 2732 -Height 2732 -BgHex $bg -Logo $logo -LogoMaxWidthRatio 0.42 -LogoMaxHeightRatio 0.28) (Join-Path $splashDir "splash-2732x2732.png")
    Save-Png (New-CenteredCanvas -Width 2732 -Height 2732 -BgHex $bg -Logo $logo -LogoMaxWidthRatio 0.42 -LogoMaxHeightRatio 0.28) (Join-Path $splashDir "splash-2732x2732-1.png")
    Save-Png (New-CenteredCanvas -Width 2732 -Height 2732 -BgHex $bg -Logo $logo -LogoMaxWidthRatio 0.42 -LogoMaxHeightRatio 0.28) (Join-Path $splashDir "splash-2732x2732-2.png")
  }
}

$logo.Dispose()
Write-Host "Assets generated successfully!"
