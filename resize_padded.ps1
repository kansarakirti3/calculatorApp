Add-Type -AssemblyName System.Drawing
$imgPath = 'C:\Users\kansa\.gemini\antigravity-ide\brain\d2821a05-6d2d-4335-8a75-5293e48c84e4\media__1784988539816.png'
$baseDir = 'c:\Users\kansa\.gemini\antigravity-ide\scratch\CalculatorApp\app\src\main\res'

if (-not (Test-Path $imgPath)) {
    Write-Host 'Image not found'
    exit 1
}

$img = [System.Drawing.Bitmap]::FromFile($imgPath)
$edgeColor = $img.GetPixel($img.Width / 2, 2) # Get color near the top edge center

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

foreach ($dpi in $sizes.Keys) {
    $size = $sizes[$dpi]
    $folder = Join-Path $baseDir "mipmap-$dpi"
    if (-not (Test-Path $folder)) { New-Item -ItemType Directory -Path $folder | Out-Null }
    
    $bmp = New-Object System.Drawing.Bitmap $size, $size
    $graph = [System.Drawing.Graphics]::FromImage($bmp)
    $graph.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $graph.DrawImage($img, 0, 0, $size, $size)
    $graph.Dispose()
    
    $dest = Join-Path $folder "ic_launcher.png"
    $bmp.Save($dest, [System.Drawing.Imaging.ImageFormat]::Png)
    $destRound = Join-Path $folder "ic_launcher_round.png"
    $bmp.Save($destRound, [System.Drawing.Imaging.ImageFormat]::Png)
}

foreach ($dpi in $fgSizes.Keys) {
    $size = $fgSizes[$dpi]
    $folder = Join-Path $baseDir "mipmap-$dpi"
    if (-not (Test-Path $folder)) { New-Item -ItemType Directory -Path $folder | Out-Null }
    
    $bmp = New-Object System.Drawing.Bitmap $size, $size
    $graph = [System.Drawing.Graphics]::FromImage($bmp)
    $graph.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $graph.Clear($edgeColor)
    
    # Scale image to 75% of the canvas size
    $imgSize = [int]($size * 0.75)
    $offset = [int](($size - $imgSize) / 2)
    $graph.DrawImage($img, $offset, $offset, $imgSize, $imgSize)
    $graph.Dispose()
    
    $dest = Join-Path $folder "ic_launcher_foreground.png"
    $bmp.Save($dest, [System.Drawing.Imaging.ImageFormat]::Png)
}
