param([string]$Stage=(Get-Location).Path,[string]$StartedUtc='')
$ErrorActionPreference='Stop'
$repo=Join-Path (Split-Path (Split-Path $Stage -Parent) -Parent) 'repo'
$matrixPath=Join-Path $repo 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
function Assert($condition,[string]$message) { if (!$condition) { throw $message } }
function Hash-Text([string]$s) { $sha=[Security.Cryptography.SHA256]::Create(); try { ([BitConverter]::ToString($sha.ComputeHash([Text.Encoding]::UTF8.GetBytes($s)))).Replace('-','').ToLowerInvariant() } finally { $sha.Dispose() } }
function Hash-File([string]$p) { (Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash.ToLowerInvariant() }
function Norm([string]$s) { ([regex]::Replace($s.Normalize([Text.NormalizationForm]::FormC),'\s+',' ')).Trim() }
$selected=@(Import-Csv -LiteralPath (Join-Path $Stage 'selection.csv'))
$pages=@(Import-Csv -LiteralPath (Join-Path $Stage 'pages.csv'))
$days=@(Import-Csv -LiteralPath (Join-Path $Stage 'days.csv'))
$matrix=@(Import-Csv -LiteralPath $matrixPath)
$matrixEnd=Hash-File $matrixPath
Assert ($selected.Count -eq 90 -and $pages.Count -eq 90 -and $days.Count -eq 810) 'Expected complete CSVs'
Assert (@($selected|Group-Object id|Where-Object Count -ne 3).Count -eq 0 -and @($selected|Group-Object id).Count -eq 30) 'ID count'
Assert (@($selected|Group-Object id,lang|Where-Object Count -ne 1).Count -eq 0 -and @($pages|Group-Object id,lang|Where-Object Count -ne 1).Count -eq 0 -and @($days|Group-Object id,lang,day|Where-Object Count -ne 1).Count -eq 0) 'Duplicate evidence'
Assert (@($selected.matrix_sha256|Sort-Object -Unique).Count -eq 1 -and @($pages.sitemap_sha256|Sort-Object -Unique).Count -eq 1) 'Conflicting run hashes'
$matrixStart=$selected[0].matrix_sha256
$fullRowsVerified=($null -ne $selected[0].PSObject.Properties['matrix_row_sha256'])
foreach($group in ($selected|Group-Object id)) {
    $id=$group.Name; Assert ($id -notin @('012','262','263','267','268','269','271','276')) "Excluded ID $id"
    $base=Join-Path $repo "app/src/main/assets/novenas/$id.json"
    $hash=Hash-File $base; $j=Get-Content -LiteralPath $base -Raw -Encoding UTF8|ConvertFrom-Json
    Assert (($j.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9') "Local numbering $id"
    foreach($s in $group.Group){
        $lang=$s.lang; Assert ($hash -ceq $s.asset_sha256) "Base changed: $id"
        $m=@($matrix | Where-Object {$_.archivo -eq "$id.json" -and $_.idioma -eq $lang}); Assert ($m.Count -eq 1) "Matrix row missing $id/$lang"
        $m=$m[0]; Assert ($m.titulo -ceq $s.matrix_title -and $m.fuente_auditoria -ceq $s.matrix_source -and $m.estado_trabajo -ceq $s.state -and $m.prioridad_provisional -ceq $s.priority) "Selected matrix fields changed $id/$lang"
        if($fullRowsVerified) { Assert ((Hash-Text (ConvertTo-Json -InputObject $m -Compress)) -ceq $s.matrix_row_sha256) "Selected matrix row changed $id/$lang" }
        $p=@($pages|Where-Object {$_.id -eq $id -and $_.lang -eq $lang})[0]
        Assert ($p.url -ceq $s.discovered_url -and $p.asset_sha256 -ceq $hash) "Page link mismatch $id/$lang"
        $drows=@($days|Where-Object {$_.id -eq $id -and $_.lang -eq $lang}|Sort-Object {[int]$_.day})
        Assert (($drows.day -join ',') -ceq '1,2,3,4,5,6,7,8,9') "Evidence numbering $id/$lang"
        for($i=0;$i -lt 9;$i++){
            $r=$drows[$i];$d=$j.days[$i]
            Assert ($r.asset_sha256 -ceq $hash -and $r.url -ceq $p.url) "Day reference mismatch $id/$lang/$i"
            Assert ((Hash-Text (Norm $d.prayer.$lang)) -ceq $r.local_norm_sha256 -and (Hash-Text (Norm $d.meditation.$lang)) -ceq $r.meditation_norm_sha256) "Local body hash mismatch $id/$lang/$i"
            Assert (($d.prayer.$lang -ceq $d.meditation.$lang).ToString() -ceq $r.prayer_meditation_exact) "Parity record mismatch $id/$lang/$i"
            if($r.result -notin @('fuente_no_verificada','extraccion_revision_manual')){Assert ($r.source_norm_sha256 -cmatch '^[a-f0-9]{64}$') "Missing source hash $id/$lang/$i"}
            if($r.result -eq 'exacto_normalizado'){Assert ($r.local_norm_sha256 -ceq $r.source_norm_sha256) "Exact result hash mismatch $id/$lang/$i"}
        }
    }
}
$summary=$days|Group-Object id,lang|ForEach-Object { $g=$_.Group; [pscustomobject]@{id=$g[0].id;lang=$g[0].lang;url=$g[0].url;days=$g.Count;local_distinct=@($g.local_norm_sha256|Sort-Object -Unique).Count;source_distinct=@($g.source_norm_sha256|Where-Object {$_}|Sort-Object -Unique).Count;exact_days=@($g|Where-Object result -eq 'exacto_normalizado').Count;formula_expansion_days=@($g|Where-Object result -eq 'expansion_formulas_locales_verificada').Count;result_counts=(@($g|Group-Object result|ForEach-Object {$_.Name+':'+$_.Count}) -join '; ');manual_days=(@($g|Where-Object {$_.result -notin @('exacto_normalizado','expansion_formulas_locales_verificada')}|ForEach-Object day) -join ',');parity_errors=@($g|Where-Object {$_.prayer_meditation_exact -ne 'True'}).Count;source_title_token_match=$g[0].title_token_match} }
$summary|Export-Csv -LiteralPath (Join-Path $Stage 'summary.csv') -Encoding UTF8 -NoTypeInformation
if(!$StartedUtc){$StartedUtc=(Get-Item -LiteralPath (Join-Path $Stage 'selection.csv')).CreationTimeUtc.ToString('o')}
[pscustomobject]@{started_utc=$StartedUtc;started_utc_basis='script timestamp or first evidence file creation time';finished_utc=(Get-Date).ToUniversalTime().ToString('o');matrix_start_sha256=$matrixStart;matrix_end_sha256=$matrixEnd;matrix_global_unchanged=($matrixStart -ceq $matrixEnd);selected_fields_verified=$true;selected_full_rows_verified=$fullRowsVerified;sitemap_url='https://catholicnovenaapp.com/sitemap.xml';sitemap_sha256=$pages[0].sitemap_sha256;ids=30;pages=$pages.Count;days=$days.Count;base_hashes_verified=$true;normalization='HTML entities decoded, NFC, whitespace collapsed; exact case/punctuation preserved';rights='not certified'}|ConvertTo-Json|Set-Content -LiteralPath (Join-Path $Stage 'run.json') -Encoding UTF8
Write-Output "PASS: 30 IDs, 90 pages, 810 days; local hashes verified; selected matrix fields verified; global matrix unchanged: $($matrixStart -ceq $matrixEnd)"
