param([switch]$Write)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false);$nl=[string][char]10
$parent='docs/tasks/novena-source-evidence'
$dir="$parent/lot71-2026-12-12"
$prior="$parent/lot70-2026-12-12/residual-followup.csv"
function Hash($p){(Get-FileHash -LiteralPath $p).Hash.ToLowerInvariant()}
if((Hash $prior) -cne '31d421647475fd553352ef89421b3b1594beeb9f39bb88534b13a052248823a3'){throw 'historical residual scope changed'}
if((Hash "$parent/lot68-2026-12-12/duration-coverage.csv") -cne '091cc967e0dc5f5735b0cec1ce23a792f4f4e60218d3d539281eafeda8de2707' -or (Hash "$parent/lot68-2026-12-12/outside-counter-inventory.csv") -cne 'fd7980ea73ca0fbfe9b85caccd0304ddeb5f31c619a6193712c01aafbdc4a176'){throw 'ritual inventory changed'}
$rows=@(Import-Csv $prior -Encoding UTF8)
$ref=@(Import-Csv "$dir/refrain-evidence.csv" -Encoding UTF8)
if($ref.Count -ne 3159 -or @($ref|Group-Object file,lang).Count -ne 12){throw 'evidence scope'}
foreach($group in $ref|Group-Object file,lang){
 $s=$group.Group[0];$hit=@($rows|?{$_.file -eq $s.file -and $_.lang -eq $s.lang})
 if($hit.Count -ne 1 -or $hit[0].id -cne $s.id -or @($group.Group.day|Sort-Object -Unique).Count -ne [int]$hit[0].days){throw "refrain scope $($s.file) $($s.lang)"}
}
foreach($r in $rows){
 $v=@($ref|?{$_.file -eq $r.file -and $_.lang -eq $r.lang})
 $r|Add-Member NoteProperty lot71_written_refrain_spans $v.Count
}
if($rows.Count -ne 157 -or @($rows|Group-Object file,lang|? Count -ne 1).Count -or ($rows|Measure-Object lot71_written_refrain_spans -Sum).Sum -ne 3159){throw 'residual totals'}
$path="$dir/residual-followup.csv";$content=(($rows|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Write){if(Test-Path $path){throw 'evidence exists'};[IO.File]::WriteAllText((Join-Path (Get-Location) $path),$content,$u)}
if([IO.File]::ReadAllText((Resolve-Path $path).Path,$u) -cne $content){throw 'residual reconciliation'}
$enriched=@($rows|?{[int]$_.literal_role_paragraphs -gt 0 -or [int]$_.literal_heading_paragraphs -gt 0 -or [int]$_.context_day_languages -gt 0 -or $_.lot70_heading_paragraphs -gt 0 -or $_.lot70_source_corrections -gt 0 -or $_.lot71_written_refrain_spans -gt 0}).Count
$lexical=@($rows|?{$_.lot67_status -eq 'lexical_scan_only' -and [int]$_.literal_role_paragraphs -eq 0 -and [int]$_.literal_heading_paragraphs -eq 0 -and [int]$_.context_day_languages -eq 0 -and $_.lot70_heading_paragraphs -eq 0 -and $_.lot70_source_corrections -eq 0 -and $_.lot71_written_refrain_spans -eq 0}).Count
"157 outside; $enriched with specific follow-up evidence; $lexical lexical-only without these later interventions. Not an exhaustive manual review."
"Residual follow-up SHA256=$(Hash $path)"
