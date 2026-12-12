param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot51-2026-12-12'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($x){$x|ConvertTo-Json -Compress -Depth 30}
$m='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$m0=ReadText $m
if((Sha $m0) -ne '34872f03eee7e8e8a83638e9d1a6d4fa12c97477ac4bdc81567778cb1b09b6a3'){throw 'matrix baseline'}
$q0=ReadText 'docs/tasks/novena-source-evidence/lot50-2026-12-11/acciones-32.csv'
if((Sha $q0) -ne '7c3a522b53ab7090e444f38ab3bda4f6393f5da6fb1795b5020cad5700ecefaa'){throw 'queue baseline'}
$rows=@($m0|ConvertFrom-Csv);$q=@($q0|ConvertFrom-Csv);$m2=$m0
$spec=@(
 @{file='033.json';langs=@('es','en','pt');urls='https://hsms-banani.org/library/books/erthronement-of-sacred-heart-of-jesus-1/';note='Catálogo institucional: Larkin, edición 1956, Catechetical Guild Educational Society, acceso 2514, 384 páginas. Nueva vía bibliográfica, no facsímil D4 ni derecho acreditado.'},
 @{file='195.json';langs=@('en');urls='https://ca.littleflower.org/prayers-sharing/prayers-to-st-therese/ ; https://zenit.org/2018/10/01/remembering-st-therese-the-little-flower-feast-day-is-oct-1/';note='Society of Little Flower Canada y reproducción ZENIT fechada 01-X-2018 con crédito a LittleFlower.org: corroboran invocación inicial ausente de segunda oración, distinguen formulario de rosa y oración de fiesta con intención silenciosa; variantes garden/gardens. Familia relacionada, no dos testigos independientes de autoría o permiso. No adopción.'}
)
foreach($s in $spec){foreach($l in $s.langs){
 $r0=@($rows|? {$_.archivo -eq $s.file -and $_.idioma -eq $l})
 $qr=@($q|? {$_.archivo -eq $s.file -and $_.idioma -eq $l})
 if($r0.Count -ne 1 -or $qr.Count -ne 1){throw 'identity'}
 $r=(Json $r0[0])|ConvertFrom-Json
 $r.fuentes_registradas+=' ; '+$s.urls
 $r.accion_siguiente+=' | Lote 51: '+$s.note
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $hit=[regex]::Match($m2,'(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+')
 if(!$hit.Success){throw 'matrix row'}
 $m2=$m2.Replace($hit.Value,(@($r|ConvertTo-Csv -NoTypeInformation)[1]))
 $qr[0].testigos+=' ; '+$s.urls
 $qr[0].accion+=' | Lote 51: '+$s.note
 $qr[0].evidencia+=' ; lote 51, consulta 12-12-2026'
}}
$rows2=@($m2|ConvertFrom-Csv)
$before=@($q0|ConvertFrom-Csv)
if($rows2.Count -ne 792 -or @($rows2|? {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw 'matrix invariant'}
for($i=0;$i -lt $rows.Count;$i++){foreach($k in $rows[$i].PSObject.Properties.Name){if($k -notin @('fuentes_registradas','accion_siguiente') -and $rows[$i].$k -cne $rows2[$i].$k){throw 'unrelated matrix field'}}}
for($i=0;$i -lt $q.Count;$i++){foreach($k in $q[$i].PSObject.Properties.Name){if($k -notin @('testigos','accion','evidencia') -and $q[$i].$k -cne $before[$i].$k){throw 'unrelated queue field'}}}
if(@($q|? estado -eq 'omision_documentada_pendiente_fuente_reutilizable').Count -ne 18 -or @($q|? estado -eq 'enlace_completo_texto_local_abreviado').Count -ne 14){throw 'queue count'}
$q2=(($q|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
"Matrix $(Sha $m2); queue $(Sha $q2); 4 source rows; 18+14 unchanged"
if($Apply){[IO.File]::WriteAllText((Resolve-Path $m).Path,$m2,$u);[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/acciones-32.csv"),$q2,$u)}
