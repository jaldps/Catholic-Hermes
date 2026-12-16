param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$parent='docs/tasks/novena-source-evidence'
$dir="$parent/lot69-2026-12-12"
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
$prev="$parent/lot68-2026-12-12"
if((Hash "$prev/duration-coverage.csv") -cne '091cc967e0dc5f5735b0cec1ce23a792f4f4e60218d3d539281eafeda8de2707' -or (Hash "$prev/outside-counter-inventory.csv") -cne 'fd7980ea73ca0fbfe9b85caccd0304ddeb5f31c619a6193712c01aafbdc4a176'){throw 'ritual inventory changed'}
$outside=@(Import-Csv "$prev/outside-counter-inventory.csv" -Encoding UTF8)
$prior=@(Import-Csv "$parent/lot67-2026-12-12/residual-scope-reconciliation.csv" -Encoding UTF8)
$roles=@(Import-Csv "$prev/reading-evidence.csv" -Encoding UTF8)
$heads=@(Import-Csv "$dir/heading-evidence.csv" -Encoding UTF8)
$pastoral=@(Import-Csv "$dir/pastoral-evidence.csv" -Encoding UTF8)+@(Import-Csv "$prev/pastoral-evidence.csv" -Encoding UTF8)
$rows=@()
foreach($x in $outside){
 $old=@($prior|?{$_.file -eq $x.file -and $_.lang -eq $x.lang})
 if($old.Count -ne 1 -or $old[0].days -ne $x.actual_days){throw 'residual identity'}
 $r=@($roles|?{$_.file -eq $x.file -and $_.lang -eq $x.lang})
 $h=@($heads|?{$_.file -eq $x.file -and $_.lang -eq $x.lang})
 $p=@($pastoral|?{$_.file -eq $x.file -and $_.lang -eq $x.lang})
 $rows+=[pscustomobject][ordered]@{file=$x.file;id=$x.id;lang=$x.lang;days=$x.actual_days;ritual_status=$x.status;lot67_status=$old[0].status;literal_role_paragraphs=$r.Count;literal_heading_paragraphs=$h.Count;context_day_languages=@($p|Select-Object -ExpandProperty day -Unique).Count;lot67_decision=$old[0].decision}
}
if($rows.Count -ne 157 -or @($rows|Group-Object file,lang|? Count -ne 1).Count){throw 'residual scope'}
$path="$dir/residual-followup.csv";$content=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Write){if(Test-Path $path){throw 'evidence exists'};[IO.File]::WriteAllText((Join-Path (Get-Location) $path),$content,$u)}
if([IO.File]::ReadAllText((Resolve-Path $path).Path,$u) -cne $content){throw 'residual reconciliation'}
$rows|Group-Object lot67_status|Select-Object Name,Count|Format-Table -AutoSize
$enriched=@($rows|?{$_.literal_role_paragraphs -gt 0 -or $_.literal_heading_paragraphs -gt 0 -or $_.context_day_languages -gt 0}).Count
$lexical=@($rows|?{$_.lot67_status -eq 'lexical_scan_only' -and $_.literal_role_paragraphs -eq 0 -and $_.literal_heading_paragraphs -eq 0 -and $_.context_day_languages -eq 0}).Count
"157 outside; $enriched with specific follow-up evidence; $lexical lexical-only without these later interventions. Not an exhaustive manual review."
"Residual follow-up SHA256=$(Hash $path)"
