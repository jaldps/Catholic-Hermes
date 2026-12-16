param([switch]$Apply)
$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
$nl=[string][char]10
$dir='docs/tasks/novena-source-evidence/lot49-2026-12-11'
$matrix='docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv'
$qpath='docs/tasks/novena-source-evidence/lot48-2026-12-11/acciones-32.csv'
function ReadText($p){[IO.File]::ReadAllText((Resolve-Path $p).Path,$u)}
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($u.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Json($x){$x|ConvertTo-Json -Compress -Depth 20}
function Once($s,$a,$b){if([regex]::Matches($s,[regex]::Escape($a)).Count -ne 1){throw 'nonunique replacement'};$s.Replace($a,$b)}
$spec=@{
 '033.json'=@{langs=@('es','en','pt');urls='https://archivesspace.library.nd.edu/repositories/2/top_containers/59223 ; https://cbi.pcpbooks.net/books.php'; finding='Registro archivístico Notre Dame: edición 1997, PCHE 89/41; catálogo de librería: ediciones 1956/1960. Pistas bibliográficas sin página D4 inspeccionada ni permiso.'}
 '122.json'=@{langs=@('es','en','pt');urls='https://pdfcoffee.com/novena-pedro-calungsod-pdf-free.html ; https://www.iberlibro.com/9789715390385/SAN-PEDRO-CALUNGSOD-Canonization-Album-9715390382/plp';finding='Transcripción HTML secundaria de folleto Manila 2012, no facsímil: p. 6 acredita traducción inglesa del folleto a Ildebrando Jesus Alino Leyson, no la del activo; D5 p.14-15 tema paz, D8 p.17-18 cierre con punto y variante your joy. Distinguir de coma y our joy del testigo basílica/SMC. Catálogo álbum Cebu 2012 ISBN 9789715390385 señala novena, no se inspeccionó el libro. No permiso ni adopción.'}
 '189.json'=@{langs=@('en');urls='https://www.casciahall.com/list-detail?pk=163370 ; https://www.casciahall.com/list-detail?pk=163079';finding='Testigo escolar agustiniano Cascia Hall D8 corrobora petición de apertura a los demás, intención personal y Amén; D2 contiene adaptación explícita sobre violencia doméstica, no usar como edición literal de toda la novena. Autoría y permiso no acreditados; sin restitución.'}
 '195.json'=@{langs=@('en');urls='https://www.ccjc3.org/all-about-the-st-therese-novena-prayer/ ; https://archives.carmeldelisieux.fr/en/naissance-dune-sainte/la-beatification-et-la-canonisation/bulle-de-la-canonisation/';finding='Jennings County documenta uso diferenciado de oración de fiesta en 2022, no se inspeccionó tarjeta Canva. Archivo del Carmelo conserva bula de 1925 que menciona una novena histórica sin fórmula; no identifica la segunda oración local. No prueba de autoría, antigüedad de la fórmula ni permiso.'}
}
$m=ReadText $matrix
if((Sha $m) -ne 'e8ac76d8f015d2c8bfd5507bd61af585ecd1d801fdd77b251c44314b48990438'){throw 'matrix baseline'}
$rows=@($m|ConvertFrom-Csv);$m2=$m;$target=@()
foreach($r0 in $rows){
 $s=$spec[$r0.archivo]
 if(!$s -or $r0.idioma -notin $s.langs){continue}
 $r=(Json $r0)|ConvertFrom-Json
 $r.fuentes_registradas+=' ; '+$s.urls
 $r.accion_siguiente+=' | Lote 49: '+$s.finding
 $prefix='"'+$r.archivo+'","'+$r.id+'","'+$r.idioma+'",'
 $re='(?m)^'+[regex]::Escape($prefix)+'(?:(?:"(?:[^"]|"")*")(?:,|(?=\r?$)))+'
 $hit=[regex]::Match($m2,$re)
 if(!$hit.Success){throw 'row'}
 $m2=Once $m2 $hit.Value (@($r|ConvertTo-Csv -NoTypeInformation)[1])
 $target+=($r.archivo+'|'+$r.idioma)
}
$rows2=@($m2|ConvertFrom-Csv)
if($target.Count -ne 8 -or $rows2.Count -ne 792 -or @($rows2|Where-Object {$_.permiso_documental_previo -ne 'no_inspeccionado' -or $_.verificado_integral -ne 'no_certificado'}).Count){throw 'matrix invariants'}
if((Json @($rows|Where-Object {($_.archivo+'|'+$_.idioma) -notin $target})) -cne (Json @($rows2|Where-Object {($_.archivo+'|'+$_.idioma) -notin $target}))){throw 'other matrix rows'}
$q=Import-Csv $qpath -Encoding UTF8
$qb=Json $q
foreach($r in $q){
 $s=$spec[$r.archivo]
 if(!$s -or $r.idioma -notin $s.langs){continue}
 $r.testigos+=' ; '+$s.urls
 $r.accion+=' | Lote 49: '+$s.finding
 $r.evidencia+=' ; lot49/README.md'
}
$qo=$qb|ConvertFrom-Json
if($q.Count -ne 32 -or (Json @($q|Select-Object archivo,idioma,sha256,estado,permiso)) -cne (Json @($qo|Select-Object archivo,idioma,sha256,estado,permiso))){throw 'queue invariant'}
$csv=(($q|ConvertTo-Csv -NoTypeInformation)-join $nl)+$nl
"matrix $(Sha $m2), queue $(Sha $csv), $($target.Count) rows updated; 32 pending unchanged"
if($Apply){[IO.File]::WriteAllText((Resolve-Path $matrix).Path,$m2,$u);[IO.File]::WriteAllText((Join-Path (Get-Location) "$dir/acciones-32.csv"),$csv,$u)}
