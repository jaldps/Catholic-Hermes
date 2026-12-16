$ErrorActionPreference = 'Stop'
$stage = $PSScriptRoot
if (!$stage) { $stage = (Get-Location).Path }
$repo = Join-Path (Split-Path (Split-Path $stage -Parent) -Parent) 'repo'
$assets = Join-Path $repo 'app/src/main/assets/novenas'
$baseHashes = @{'055'='9277800261E936388739045E645FCC9C7E84BB7CCD63E31EBB79DD5D647541DC';'074'='438433D5380CE25F5C9EA7DCD360E066F87652A84570A068711FB61F3C9B84A9';'015'='267BFDC6D8DF029E58A557CE35B7609B5B5EE62AA0D8A316B3648F0CF68F439A';'195'='7AE1D22DE517E7DC7FDC2B70852AD23C397BCAF1806FE54457DC686FC9D45684'}
$specs = @(
    @{id='055';lang='en';url='https://catholicnovenaapp.com/novenas/st-benedict-novena/';note='This repeated English prayer agrees with all nine days of the Intercede edition. No daily proper is established as missing in this form. The author, historical edition and reuse permission are still unverified.'},
    @{id='055';lang='pt';url='https://catholicnovenaapp.com/pt/novenas/novena-a-sao-benedito/';rubric='Pai-Nosso e Ave-Maria e Glória ao Pai.';count=1;note='A forma comum dos nove dias coincide com Intercede, dedicada ali a São Bento de Núrsia. O mesmo texto circula também para São Benedito, o Mouro; a atribuição original permanece incerta. Desenvolvem-se somente as três fórmulas indicadas e corrige-se a acentuação de glória. Autor, edição histórica e licença não confirmados.'},
    @{id='074';lang='es';url='https://catholicnovenaapp.com/es/novenas/novena-a-san-francisco-de-asis/';rubric='Padrenuestro, Avemaría y Gloria';count=1;note='La forma breve coincide con Intercede D1–D9. En Devocionario Católico (https://www.devocionario.com/santos/asis_2.html), las comunes pertenecen a una familia más extensa con nueve propias y un ciclo de rezos antes de la oración final. Se conserva el orden del testigo breve y se desarrollan las fórmulas indicadas. Las propias de la familia extensa siguen ausentes; sin edición histórica o licencia no se incorporan.'},
    @{id='074';lang='pt';url='https://catholicnovenaapp.com/pt/novenas/novena-a-sao-francisco-de-assis/';rubric='Rezar 3 Pai-Nossos, 3 Ave-Marias, 3 Glórias ao Pai.';count=3;note='A forma breve coincide com Intercede D1–D9. A edição mais extensa publicada por Canção Nova (https://formacao.cancaonova.com/novena/reze-e-medite-novena-sao-francisco-de-assis/), atribuída ao livro Pedi e recebereis, inclui nove orações próprias, leituras sugeridas e outra ordem de rezos. Não se acrescentam sem licença. Desenvolvem-se os três Pai-Nossos, três Ave-Marias e três Glórias na ordem enumerada pela rubrica breve. A oração pela paz é de atribuição tradicional, não autoria comprovada de Francisco. Morrer por amor significa entrega espiritual, jamais procurar a morte ou ferir-se.'},
    @{id='015';lang='en';url='https://catholicnovenaapp.com/novenas/our-lady-of-mt-carmel-novena/';rubric="Our Father`n Hail Mary`n Glory Be";count=1;note='The nine distinct daily prayers agree with the Intercede edition. The three traditional prayers prescribed after the daily prayer are written out; the intention stays in its witnessed place. The scapular is a sacramental and a commitment to Christian life, not immunity from physical harm or an automatic guarantee of salvation or a shorter purgatory. Author and reuse permission remain unverified.'},
    @{id='195';lang='en';url='https://catholicnovenaapp.com/novenas/st-therese-of-lisieux-novena/';note='The repeated English form combines two prayers published separately by the Society of the Little Flower (https://ca.littleflower.org/prayers-sharing/prayers-to-st-therese/). The opening invocation of the second prayer is absent after the rose prayer in all nine days compared with Intercede. It has not been restored because reuse rights are unverified. No evidence of nine missing daily propers for this family. Roses are devotional imagery, not a guarantee of a sign, grace or particular result.'}
)
foreach($s in $specs) {
    if($s.id -eq '055' -and $s.lang -eq 'pt') { $s.note += ' A Arquidiocese de Belo Horizonte (https://arquidiocesebh.org.br/para-sua-fe/o-santo-do-dia/sao-benedito/) atesta o núcleo da oração para São Benedito de Palermo, franciscano. A aprovação mencionada naquela página não se transfere a esta versão. Candidato condicionado: não ativar sem resolver a identidade do santo.' }
    if($s.id -eq '055' -and $s.lang -eq 'en') { $s.note += ' A near-identical prayer is also published by EWTN (https://www.ewtn.com/catholicism/library/jubilee-medal-of-st-benedict-5415), credited to Benedictine Mission House.' }
    if($s.id -eq '074' -and $s.lang -eq 'pt') { $s.note += ' Corrigem-se duas gralhas do Absorbeat conforme a OFS (https://ofs.org.br/prologo-da-regra-da-ofs-dos-que-nao-fazem-penitencia/) e os Franciscanos (https://franciscanos.org.br/carisma/especiais/via-sacra-com-francisco).' }
}
function Assert($condition,[string]$message) { if (!$condition) { throw $message } }
function Norm([string]$s) { ([regex]::Replace($s,'\s+',' ')).Trim() }
function Read-Base($id) {
    $p=Join-Path $assets "$id.json"
    Assert ((Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash -ceq $baseHashes[$id]) "Base hash changed: $id"
    Get-Content -LiteralPath $p -Raw -Encoding UTF8 | ConvertFrom-Json
}
function Extract-Formulas {
    $kt=Get-Content -LiteralPath (Join-Path $repo 'app/src/main/java/com/example/ui/screens/RosaryScreen.kt') -Raw -Encoding UTF8
    $all=@{es=@();en=@();pt=@()}
    foreach($name in @('ourFather','hailMary','gloryBe')) {
        $m=[regex]::Match($kt,"(?s)private fun $name\(lang: AppLanguage\) = Said\((.*?)\r?\n\)")
        Assert $m.Success "Missing $name"
        $q=[regex]::Matches($m.Groups[1].Value,'"([^"\r\n]+)"')
        Assert ($q.Count -eq 6) "Unexpected formula shape $name"
        $i=0; foreach($l in @('es','en','pt')) { $all[$l]+=($q[$i].Groups[1].Value+' '+$q[$i+3].Groups[1].Value); $i++ }
    }
    return $all
}
function Extract-WebDay([string]$html,[int]$n) {
    $h=[regex]::Match($html,"(?s)<h2[^>]*id=`"(?:day|dia|día)-$n`"[^>]*>.*?</h2>")
    Assert $h.Success "Missing web day $n (HTML length $($html.Length))"
    $section=$html.Substring($h.Index+$h.Length)
    $end=$section.IndexOf("<div id=`"social-share-$n`"")
    Assert ($end -gt 0) "Missing end marker for web day $n"
    $section=$section.Substring(0,$end)
    $paragraphs=[regex]::Matches($section,'(?s)<p(?:\s[^>]*)?>(.*?)</p>')
    Assert ($paragraphs.Count -gt 0) "Missing web body for $n"
    $txt=($paragraphs | ForEach-Object { [regex]::Replace($_.Groups[1].Value,'<[^>]*>',' ') }) -join ' '
    Norm ([System.Net.WebUtility]::HtmlDecode($txt))
}
$forms=Extract-Formulas
$audit=@()
$candidates=@{}
foreach($id in $baseHashes.Keys) { $candidates[$id]=Read-Base $id }
foreach($s in $specs) {
    $id=$s.id; $l=$s.lang; $j=$candidates[$id]
    $response=Invoke-WebRequest -UseBasicParsing -Uri $s.url -TimeoutSec 25
    $html=$response.Content
    Write-Output "Checking $id/$l $($s.url) HTTP $($response.StatusCode) length $($html.Length)"
    foreach($d in $j.days) {
        $n=$d.dayNumber; $old=$d.prayer.$l
        Assert ($old -ceq $d.meditation.$l) "$id/$l/$n base parity"
        $web=Extract-WebDay $html $n
        $local=Norm $old
        $comparison='exact normalized whitespace'
        if($id -eq '195') {
            $anchor='As we approach and celebrate your feast day'
            $p=$local.IndexOf($anchor); $q=$web.IndexOf($anchor)
            Assert ($p -gt 0 -and $q -gt $p) "$id/$l/$n no gap"
            Assert ($web.StartsWith($local.Substring(0,$p),[StringComparison]::Ordinal) -and $web.Substring($q) -ceq $local.Substring($p)) "$id/$l/$n gap not isolated"
            $comparison='one source invocation omitted; surrounding text exact; not imported'
        } else {
            Assert ($local -ceq $web) "$id/$l/$n web mismatch; lengths local=$($local.Length) web=$($web.Length)"
        }
        $new=$old
        if($s.rubric) {
            Assert ([regex]::Matches($old,[regex]::Escape($s.rubric)).Count -eq 1) "$id/$l/$n rubric anchor"
            $expanded=@(); foreach($f in $forms[$l]) { for($k=0;$k -lt $s.count;$k++){ $expanded+=$f } }
            $new=$old.Replace($s.rubric,($expanded -join "`n`n"))
            foreach($f in $forms[$l]) { Assert ([regex]::Matches($new,[regex]::Escape($f)).Count -eq $s.count) "$id/$l/$n count" }
        }
        if($id -eq '055' -and $l -eq 'pt') { Assert ([regex]::Matches($new,'maior gloria de Deus').Count -eq 1) '055 PT accent anchor'; $new=$new.Replace('maior gloria de Deus','maior glória de Deus') }
        if($id -eq '074' -and $l -eq 'pt') {
            foreach($err in @(@{old='Absolvei, Senhor';new='Absorvei, Senhor'},@{old='desfeiçoai-me';new='desafeiçoai-me'})) {
                Assert ([regex]::Matches($new,[regex]::Escape($err.old)).Count -eq 1) "074 PT errata anchor $n"
                $new=$new.Replace($err.old,$err.new)
            }
        }
        $d.prayer.$l=$new; $d.meditation.$l=$new
        $note=$s.note+' Source/testemunho/fuente: '+$s.url
        $prior=$d.editorialNote.$l
        $d.editorialNote.$l=if([string]::IsNullOrWhiteSpace($prior)){$note}else{$prior+"`n`n"+$note}
        $audit+=[pscustomobject]@{id=$id;lang=$l;day=$n;source=$s.url;comparison=$comparison;traditional_cycles=if($s.rubric){$s.count}else{0};body_changed=($new -cne $old);parity=($d.prayer.$l -ceq $d.meditation.$l)}
    }
}
function Canon($o) { ConvertTo-Json -InputObject $o -Depth 100 -Compress }
foreach($id in ($baseHashes.Keys | Sort-Object)) {
    $base=Read-Base $id; $j=$candidates[$id]
    $targets=@($specs | Where-Object id -eq $id | ForEach-Object lang)
    Assert ($j.days.Count -eq 9 -and (($j.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9')) "$id days"
    for($i=0;$i -lt 9;$i++) {
        $b=$base.days[$i];$d=$j.days[$i]
        foreach($l in @('es','en','pt')) {
            Assert ($d.prayer.$l -ceq $d.meditation.$l) "$id/$l/$i parity"
            if($l -notin $targets) {
                foreach($f in @('prayer','meditation','editorialNote')) { Assert ($d.$f.$l -ceq $b.$f.$l) "$id/$l/$f/$i unexpected change" }
            }
        }
        foreach($prop in $b.PSObject.Properties.Name) { if($prop -notin @('prayer','meditation','editorialNote')) { Assert ((Canon $b.$prop) -ceq (Canon $d.$prop)) "$id/$prop/$i changed" } }
    }
    $out=Join-Path $stage "$id.json"
    [IO.File]::WriteAllText($out,((ConvertTo-Json -InputObject $j -Depth 100)+"`n"),[Text.UTF8Encoding]::new($false))
    Write-Output "$id BASE $($baseHashes[$id]) CANDIDATE $((Get-FileHash -LiteralPath $out -Algorithm SHA256).Hash)"
}
Assert ($audit.Count -eq 54) 'Expected 54 day-language comparisons'
$audit | Export-Csv -LiteralPath (Join-Path $stage 'day-evidence.csv') -NoTypeInformation -Encoding UTF8
foreach($id in $baseHashes.Keys){ $null=Read-Base $id }
Write-Output 'PASS: 54 source comparisons, 108 prayer/meditation pairs, nine days per file, protected languages/fields and base hashes intact.'
