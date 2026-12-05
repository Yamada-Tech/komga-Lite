# GitHub Release を作成して jar をアップロードする
$ErrorActionPreference = 'Stop'

# TLS 1.2 を明示(Windows PowerShell 5.1 のデフォルトだと GitHub API と握手できない場合がある)
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

# トークン取得(GitHub 資格情報ストアから)
$credOut = "url=https://github.com`n`n" | git credential fill
if ($LASTEXITCODE -ne 0) { throw "credential fill failed" }
$token = $null
foreach ($line in $credOut -split "`n") {
    if ($line -match '^password=(.+)$') { $token = $Matches[1].Trim() }
}
if (-not $token) { throw "password not found in credential output" }

$repo = 'Yamada-Tech/komga-Lite'
$tag = '1.30.2-lite'
$jar = 'komga\build\libs\komga-1.30.2.jar'
$notesFile = 'tools\release-notes.md'

if (-not (Test-Path $jar)) { throw "jar not found: $jar" }
$jarSize = (Get-Item $jar).Length
Write-Host "jar size: $jarSize bytes"

# タグのコミットハッシュを取得
$commitSha = (git rev-list -n 1 $tag).Trim()
Write-Host "tag commit: $commitSha"

# release 本体を作成
$notes = [IO.File]::ReadAllText($notesFile)
$releaseObj = [ordered]@{
    tag_name         = $tag
    name             = 'Komga Lite 1.30.2'
    body             = $notes
    target_commitish = $commitSha
    draft            = $false
    prerelease       = $false
}
$body = ($releaseObj | ConvertTo-Json -Depth 5)
# UTF-8 バイト列として送信(日本語混入時の文字化け防止)
$bodyBytes = [Text.Encoding]::UTF8.GetBytes($body)

# 既存リリースを確認(404 なら作成対象)
$existingRelease = $null
try {
    $existingRelease = Invoke-RestMethod -Uri "https://api.github.com/repos/$repo/releases/tags/$tag" -Headers @{
        Authorization = "Bearer $token"
        Accept        = 'application/vnd.github+json'
        'X-GitHub-Api-Version' = '2022-11-28'
    }
    Write-Host "release already exists: id=$($existingRelease.id)"
} catch {
    $resp = $_.Exception.Response
    if (-not ($resp -and [int]$resp.StatusCode -eq 404)) { throw }
}

# リリース作成 or 更新
if ($existingRelease) {
    $release = Invoke-RestMethod -Uri "https://api.github.com/repos/$repo/releases/$($existingRelease.id)" -Method Patch -Headers @{
        Authorization = "Bearer $token"
        Accept        = 'application/vnd.github+json'
        'X-GitHub-Api-Version' = '2022-11-28'
    } -Body $bodyBytes -ContentType 'application/json; charset=utf-8'
} else {
    $release = Invoke-RestMethod -Uri "https://api.github.com/repos/$repo/releases" -Method Post -Headers @{
        Authorization = "Bearer $token"
        Accept        = 'application/vnd.github+json'
        'X-GitHub-Api-Version' = '2022-11-28'
    } -Body $bodyBytes -ContentType 'application/json; charset=utf-8'
}

$releaseId = $release.id
$uploadUrl = $release.upload_url -replace '\{.*\}', ''
Write-Host "release: id=$releaseId tag=$($release.tag_name) url=$($release.html_url)"

# 同名 asset があれば削除
$existing = Invoke-RestMethod -Uri "https://api.github.com/repos/$repo/releases/$releaseId/assets" -Headers @{
    Authorization = "Bearer $token"
    Accept        = 'application/vnd.github+json'
    'X-GitHub-Api-Version' = '2022-11-28'
}
foreach ($a in $existing) {
    if ($a.name -eq 'komga-1.30.2.jar') {
        Write-Host "deleting existing asset id=$($a.id)"
        Invoke-RestMethod -Uri "https://api.github.com/repos/$repo/releases/assets/$($a.id)" -Method Delete -Headers @{
            Authorization = "Bearer $token"
            'X-GitHub-Api-Version' = '2022-11-28'
        } | Out-Null
    }
}

# jar をアップロード
Write-Host 'uploading jar...'
$upload = Invoke-RestMethod -Uri "$($uploadUrl)?name=komga-1.30.2.jar&label=komga-1.30.2.jar" -Method Post -Headers @{
    Authorization = "Bearer $token"
    Accept        = 'application/json'
    'X-GitHub-Api-Version' = '2022-11-28'
} -InFile $jar -ContentType 'application/octet-stream'

Write-Host "asset uploaded: $($upload.name) size=$($upload.size) url=$($upload.browser_download_url)"