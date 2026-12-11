$ErrorActionPreference='Stop'
$stage=(Get-Location).Path
$repo=Join-Path (Split-Path (Split-Path $stage -Parent) -Parent) 'repo'
. ([scriptblock]::Create((Get-Content -LiteralPath './Compare-Helpers.ps1' -Raw -Encoding UTF8)))
$manifest=@(Import-Csv './manifest.csv');$selected=@(Import-Csv './matrix-selection.csv');$run=Get-Content './manifest-run.json' -Raw -Encoding UTF8|ConvertFrom-Json
$previous=@((Import-Csv '../intercede-ordinary-worker9/selection.csv').id|Sort-Object -Unique)
$excluded=$previous+@('012','262','263','267','268','269','271','276','055','074','015','195','210','213','202','033','215','005')
Assert (@($manifest|Where-Object {$_.id -in $excluded}).Count -eq 0) 'Excluded ID present'
Assert (@($manifest|Group-Object id|Where-Object Count -ne 1).Count -eq 0) 'Duplicate manifest ID'
$markers=@(Get-ChildItem -Recurse -Filter '*.done.json'|Sort-Object Name)
Assert (@($markers|Group-Object Name|Where-Object Count -ne 1).Count -eq 0) 'Duplicate ID evidence'
$currentMatrix=Import-Csv (Join-Path $repo 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv')
$pages=@();$days=@();$validation=@()
foreach($entry in $manifest){
    $id=$entry.id;$marker=@($markers|Where-Object Name -eq "$id.done.json")
    if(!$marker.Count){$validation+=[pscustomobject]@{id=$id;status='incomplete';base_unchanged='';matrix_rows_unchanged='';page_count=0;day_count=0;reason='No completion marker'};continue}
    $marker=$marker[0];$meta=Get-Content -LiteralPath $marker.FullName -Raw -Encoding UTF8|ConvertFrom-Json
    $pfile=Join-Path $marker.DirectoryName "$id.pages.csv";$dfile=Join-Path $marker.DirectoryName "$id.days.csv"
    Assert ((Hash-File $pfile) -ceq $meta.pages_sha256 -and (Hash-File $dfile) -ceq $meta.days_sha256) "Corrupt evidence $id"
    $p=@(Import-Csv -LiteralPath $pfile);$d=@(Import-Csv -LiteralPath $dfile)
    $sel=@($selected|Where-Object id -eq $id);$expected=[int]$entry.days
    Assert ($p.Count -eq $sel.Count -and $d.Count -eq $sel.Count*$expected -and $meta.page_count -eq $p.Count -and $meta.day_count -eq $d.Count) "Evidence counts $id"
    Assert (@($p|Group-Object lang|Where-Object Count -ne 1).Count -eq 0 -and @($d|Group-Object lang,day|Where-Object Count -ne 1).Count -eq 0) "Duplicate evidence $id"
    $path=Join-Path $repo "app/src/main/assets/novenas/$id.json";$baseOk=(Hash-File $path) -ceq $entry.asset_sha256
    $j=if($baseOk){Get-Content -LiteralPath $path -Raw -Encoding UTF8|ConvertFrom-Json}else{$null}
    $rowsOk=$true
    foreach($s in $sel){
        $lang=$s.lang;$m=@($currentMatrix|Where-Object {$_.archivo -eq "$id.json" -and $_.idioma -eq $lang})
        if($m.Count -ne 1 -or (Hash-Text (ConvertTo-Json -InputObject $m[0] -Compress)) -cne $s.matrix_row_sha256){$rowsOk=$false}
        $page=@($p|Where-Object lang -eq $lang)[0];$records=@($d|Where-Object lang -eq $lang|Sort-Object {[int]$_.day})
        Assert (($records.day -join ',') -ceq ((1..$expected) -join ',') -and $page.asset_sha256 -ceq $entry.asset_sha256 -and $page.matrix_row_sha256 -ceq $s.matrix_row_sha256) "Reference $id/$lang"
        foreach($r in $records){
            Assert ($r.id -ceq $id -and $r.url -ceq $page.url -and $r.asset_sha256 -ceq $entry.asset_sha256) "Day reference $id/$lang/$($r.day)"
            if($baseOk){$day=$j.days[[int]$r.day-1];Assert ((Hash-Text (Norm $day.prayer.$lang)) -ceq $r.local_norm_sha256 -and (Hash-Text (Norm $day.meditation.$lang)) -ceq $r.meditation_norm_sha256) "Local hash $id/$lang/$($r.day)";Assert (($day.prayer.$lang -ceq $day.meditation.$lang).ToString() -ceq $r.prayer_meditation_exact) "Parity $id/$lang/$($r.day)"}
            if($r.result -notin @('fuente_no_verificada','extraccion_revision_manual')){Assert ($page.status -eq 'pagina_verificada' -and $page.title_token_match -eq 'True' -and $r.source_norm_sha256 -cmatch '^[a-f0-9]{64}$') "Invalid source evidence $id/$lang/$($r.day)"}
            if($r.result -eq 'exacto_normalizado'){Assert ($r.source_norm_sha256 -ceq $r.local_norm_sha256) "Exact result hash $id/$lang/$($r.day)"}
        }
    }
    $pages+=$p;$days+=$d
    $validation+=[pscustomobject]@{id=$id;status='complete';base_unchanged=$baseOk;matrix_rows_unchanged=$rowsOk;page_count=$p.Count;day_count=$d.Count;reason=if(!$baseOk){'Asset changed after capture; evidence historical'}elseif(!$rowsOk){'Matrix row changed after capture'}else{''}}
}
$pages|Export-Csv './all-pages.csv' -Encoding UTF8 -NoTypeInformation
$days|Export-Csv './all-days.csv' -Encoding UTF8 -NoTypeInformation
$validation|Export-Csv './validation.csv' -Encoding UTF8 -NoTypeInformation
$summary=$days|Group-Object id,lang|ForEach-Object {$g=$_.Group;[pscustomobject]@{id=$g[0].id;lang=$g[0].lang;url=$g[0].url;days=$g.Count;local_distinct=@($g.local_norm_sha256|Sort-Object -Unique).Count;source_distinct=@($g.source_norm_sha256|Where-Object {$_}|Sort-Object -Unique).Count;exact_days=@($g|Where-Object result -eq 'exacto_normalizado').Count;results=(@($g|Group-Object result|ForEach-Object {$_.Name+':'+$_.Count}) -join '; ');manual_days=(@($g|Where-Object {$_.result -notin @('exacto_normalizado','expansion_formulas_locales_verificada')}|ForEach-Object day) -join ',');parity_errors=@($g|Where-Object prayer_meditation_exact -ne 'True').Count}}
$summary|Export-Csv './all-summary.csv' -Encoding UTF8 -NoTypeInformation
$manual=$days|Where-Object {$_.result -notin @('exacto_normalizado','expansion_formulas_locales_verificada')}|Group-Object id,lang,result,local_norm_sha256,source_norm_sha256|ForEach-Object {
    $g=$_.Group;$r=$g[0];$kind=switch($r.result){'fuente_no_verificada'{'source_identity_or_sequence_unresolved'};'extraccion_revision_manual'{'source_structure_unresolved'};'solo_puntuacion_mayusculas_revisar'{'same_tokens_typographic_variant'};'posible_faltante_local_revisar'{if([int]$r.local_delta_tokens -eq 0){'contiguous_gap_against_current_source_not_cause'}else{'local_subsequence_noncontiguous_review'}};'adicion_local_revisar'{'local_addition_not_missing'};'diferencia_mixta_revisar'{if(([int]$r.prefix_tokens+[int]$r.suffix_tokens) -ge .75*[Math]::Min([int]$r.local_tokens,[int]$r.source_tokens)){'localized_rewording_not_missing'}else{'broader_variant_or_family_unresolved'}};default{'manual_review'}}
    [pscustomobject]@{id=$r.id;lang=$r.lang;days=($g.day -join ',');url=$r.url;result=$r.result;classification=$kind;local_tokens=$r.local_tokens;source_tokens=$r.source_tokens;prefix_tokens=$r.prefix_tokens;suffix_tokens=$r.suffix_tokens;local_delta_tokens=$r.local_delta_tokens;source_delta_tokens=$r.source_delta_tokens;local_sha256=$r.local_norm_sha256;source_sha256=$r.source_norm_sha256;reason=$r.manual_reason}
}
$manual|Export-Csv './manual-groups.csv' -Encoding UTF8 -NoTypeInformation
$totals=[pscustomobject]@{manifest_ids=$manifest.Count;manifest_rows=$selected.Count;completed_ids=$markers.Count;pages=$pages.Count;days=$days.Count;verified_pages=@($pages|Where-Object status -eq 'pagina_verificada').Count;source_compared=@($days|Where-Object {$_.source_norm_sha256}).Count;parity_errors=@($days|Where-Object prayer_meditation_exact -ne 'True').Count;matrix_start_sha256=$run.matrix_sha256;matrix_end_sha256=Hash-File (Join-Path $repo 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv');sitemap_sha256=$run.sitemap_sha256;stale_bases=@($validation|Where-Object {$_.status -eq 'complete' -and $_.base_unchanged -ne $true}).Count;changed_selected_matrix_ids=@($validation|Where-Object {$_.status -eq 'complete' -and $_.matrix_rows_unchanged -ne $true}).Count;results=@($days|Group-Object result|ForEach-Object {[pscustomobject]@{result=$_.Name;count=$_.Count}});validated_utc=(Get-Date).ToUniversalTime().ToString('o');rights='not certified'}
$totals|ConvertTo-Json -Depth 6|Set-Content './totals.json' -Encoding UTF8
$totals|ConvertTo-Json -Depth 6
