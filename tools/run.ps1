param([Parameter(Mandatory=$true)][string]$Example, [string]$Main = 'Server', [string[]]$ProgramArgs = @())
$ErrorActionPreference = 'Stop'
$repo = Split-Path $PSScriptRoot -Parent
$source = Join-Path $repo $Example
if (!(Test-Path -LiteralPath $source -PathType Container)) { throw "Không thấy bài: $Example" }
$output = Join-Path $repo ('build/' + ($Example -replace '[/\\]', '_'))
New-Item -ItemType Directory -Force -Path $output | Out-Null
$files = @(Get-ChildItem -LiteralPath $source -Filter '*.java' | Select-Object -ExpandProperty FullName)
# Bài TCP/UDP tự chứa code. Chỉ tra source bổ trợ nếu bài nâng cao cần đến.
$sourcePath = $source + ';' + (Join-Path $repo '03_ham_xu_ly_dung_chung') + ';' + (Join-Path $repo '05_he_thong_MVC/03_hang_doi_worker_jobId')
& javac -encoding UTF-8 --release 17 -sourcepath $sourcePath -d $output @files
if ($LASTEXITCODE -ne 0) { throw 'Biên dịch thất bại' }
& java -cp $output $Main @ProgramArgs
exit $LASTEXITCODE
