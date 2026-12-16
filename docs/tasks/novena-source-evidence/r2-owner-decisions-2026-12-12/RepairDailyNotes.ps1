param([switch]$Apply)
$prefix=[IO.File]::ReadAllText((Resolve-Path 'docs/tasks/novena-source-evidence/r2-owner-decisions-2026-12-12/RepairAndExtend.ps1').Path)
$prefix=$prefix.Substring($prefix.IndexOf('$ErrorActionPreference'),$prefix.IndexOf('# Repair non-null')-$prefix.IndexOf('$ErrorActionPreference'))
. ([scriptblock]::Create($prefix))
$n='122';$p="$root/$n.json";$raw=ReadText $p;$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
$short=LT 'Petición propia aportada por Jose; comunes locales. Continuación inicial y cierre íntegros en el enlace.' 'Daily petition supplied by Jose; local common prayers. Full opening continuation and closing in the linked edition.' 'Súplica própria fornecida por Jose; comuns locais. Continuação inicial e conclusão integrais no link.'
$fifth=LT ' Se distingue el folleto de Manila de 2012 de la edición de Cebú.' ' The 2012 Manila booklet is distinct from the Cebu edition.' ' O folheto de Manila de 2012 distingue-se da edição de Cebu.'
foreach($d in $b.days){foreach($l in 'es','en','pt'){if(!$d.editorialNote.$l){Note $d $l $short.$l};if($d.dayNumber -eq 5){Note $d $l ($d.editorialNote.$l+$fifth.$l)}}}
Finish $n $old $b
$n='210';$p="$root/$n.json";$raw=ReadText $p;$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
foreach($d in $b.days){if(!$d.editorialNote.pt.Contains('Verbo')){Note $d pt ($d.editorialNote.pt+' A adoração ao Coração de Jesus dirige-se à pessoa divina do Verbo encarnado (CIC 478).')}}
Finish $n $old $b
$n='096';$p="$root/$n.json";$raw=ReadText $p;$old=$raw|ConvertFrom-Json;$b=$raw|ConvertFrom-Json
$b.days[0].editorialNote.es=$b.days[0].editorialNote.es.Replace('el enlace lleva al ciclo completo','EWTN ES y Salesianos Paraguay atestiguan ese ciclo')
Finish $n $old $b
$out[$mp]=(($m|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
$out["$dir/repair-daily-notes.csv"]=(($changes.ToArray()|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
if($Apply){foreach($p in $out.Keys){[IO.File]::WriteAllText((Join-Path (Get-Location) $p),$out[$p],$u)}}
"PASS Apply=$Apply; $($out.Count) outputs"
