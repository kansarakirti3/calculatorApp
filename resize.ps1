Add-Type -AssemblyName System.Drawing
$imgPath = 'C:\Users\kansa\.gemini\antigravity-ide\brain\d2821a05-6d2d-4335-8a75-5293e48c84e4\media__1784988780603.png'
$baseDir = 'c:\Users\kansa\.gemini\antigravity-ide\scratch\CalculatorApp\app\src\main\res'

if (-not (Test-Path $imgPath)) {
    Write-Host 'Image not found'
    exit 1
}

$img = [System.Drawing.Image]::FromFile($imgPath)

$sizes = @{
    'mdpi' = 48
    'hdpi' = 72
    'xhdpi' = 96
    'xxhdpi' = 144
    'xxxhdpi' = 192
}

$fgSizes = @{
    'mdpi' = 108
    'hdpi' = 162
    'xhdpi' = 216
    'xxhdpi' = 324
    'xxxhdpi' = 432
}

function Resize-Image {
    param([System.Drawing.Image]$Image, [int]$Size)
    $bmp = New-Object System.Drawing.Bitmap $Size, $Size
    $graph = [System.Drawing.Graphics]::FromImage($bmp)
    $graph.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $graph.DrawImage($Image, 0, 0, $Size, $Size)
    $graph.Dispose()
    return $bmp
}

foreach ($dpi in $sizes.Keys) {
    $size = $sizes[$dpi]
    $folder = Join-Path $baseDir "mipmap-$dpi"
    if (-not (Test-Path $folder)) { New-Item -ItemType Directory -Path $folder | Out-Null }
    
    $resized = Resize-Image -Image $img -Size $size
    $dest = Join-Path $folder "ic_launcher.png"
    $resized.Save($dest, [System.Drawing.Imaging.ImageFormat]::Png)
    
    # Just use same image for round for now
    $destRound = Join-Path $folder "ic_launcher_round.png"
    $resized.Save($destRound, [System.Drawing.Imaging.ImageFormat]::Png)
}

foreach ($dpi in $fgSizes.Keys) {
    $size = $fgSizes[$dpi]
    $folder = Join-Path $baseDir "mipmap-$dpi"
    if (-not (Test-Path $folder)) { New-Item -ItemType Directory -Path $folder | Out-Null }
    
    $resized = Resize-Image -Image $img -Size $size
    $dest = Join-Path $folder "ic_launcher_foreground.png"
    $resized.Save($dest, [System.Drawing.Imaging.ImageFormat]::Png)
}
