param([switch]$Apply)
$ErrorActionPreference = 'Stop'
$utf8 = New-Object Text.UTF8Encoding($false)
$folder = 'docs/tasks/novena-restoration-r2-candidates'
$evidence = 'docs/tasks/novena-source-evidence/lot32-2026-12-11'
$sourcePath = "$folder/270-suyapa-2026-annotated.json"
$activePath = 'app/src/main/assets/novenas/270.json'
$outputPath = "$folder/270-suyapa-2026-with-2025-preparatory.json"
function ReadPinned($path,$hash) {
    if ((Get-FileHash $path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $hash) { throw "Unexpected input $path" }
    [IO.File]::ReadAllText((Resolve-Path $path).Path,$utf8) | ConvertFrom-Json
}
function Sha([string]$s) { $h=[Security.Cryptography.SHA256]::Create(); try { ([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant() } finally {$h.Dispose()} }
function Json($o) { $o | ConvertTo-Json -Depth 15 -Compress }
function ReplaceOnce([string]$s,[string]$old,[string]$new) {
    if ([regex]::Matches($s,[regex]::Escape($old)).Count -ne 1) { throw 'Note text mismatch' }
    $s.Replace($old,$new)
}
$source = ReadPinned $sourcePath '1786f54d5652cbc60e2a1f6bf953d872388360716473595b9f860d5406451cec'
$active = ReadPinned $activePath 'fdfc39b06e81fd6fda8080297532151a826ded0cfea4ebc7f01f7f899e2c6594'
$candidate = (Json $source) | ConvertFrom-Json
if ($source.days.Count -ne 9 -or $active.days.Count -ne 9) { throw 'Day count' }
$longEs = @(($active.days[0].prayer.es -split '\n\n')[5..9])
if ($longEs.Count -ne 5 -or !$longEs[0].StartsWith('Morenita de Suyapa, Reina de Honduras:') -or !$longEs[1].StartsWith('En su lecho de tierra apareciste,') -or !$longEs[2].Contains('catracha y trigueña') -or !$longEs[3].EndsWith('del Espíritu Santo que te cubrió.') -or $longEs[4] -cne 'Amén.') { throw 'Unexpected 2025 text' }
# ES is taken from the user-owned installed corpus, verified against the 2025 witness.
# EN/PT are new faithful revisions of that same ES block, not translations claimed to be official.
$long = @{
    es = $longEs
    en = @(
        'Morenita of Suyapa, Queen of Honduras: I prostrate myself before you and venerate you. With this sweet title I invoke you: Virgin of Suyapa. So little, yet so miraculous. So small that you fit in the palm of my hand, because God chose what is small to put the great to shame, and what is humble to put the proud to shame. You were found by a humble farmer who slept beneath the stars.'
        'You appeared on his bed of earth, and, not knowing who you were, he threw you far away. But your immaculate heart envelops your children in love, and the humble farmer understood that you were a visitation from God, and, prostrate before you, he venerated you.'
        'As Queen of Heaven, you chose to live with us, and you became Honduran and brown-skinned, becoming part of Honduran culture.'
        'Guide us along the path of reconciliation, lead us to Jesus, the holy fruit of your womb, cover us with your mantle of love. We ask this of you in the name of the Father who chose you, of the Son born of you, and of the Holy Spirit who overshadowed you.'
        'Amen.'
    )
    pt = @(
        'Morenita de Suyapa, Rainha de Honduras: prostro-me diante de ti e te venero. Com esta doce invocação, recorro a ti: Virgem de Suyapa. Tão pequenina, mas tão milagrosa. Tão pequena que cabes na palma da minha mão, porque Deus escolheu o que é pequeno para envergonhar o que é grande, e o que é humilde para envergonhar o que é soberbo. Foste encontrada por um humilde lavrador que dormia sob as estrelas.'
        'No seu leito de terra apareceste e, sem saber quem eras, ele te lançou longe. Mas o teu coração imaculado envolve de amor os teus filhos, e o humilde lavrador compreendeu que eras uma visitação de Deus e, prostrado diante de ti, te venerou.'
        'Sendo Rainha do Céu, decidiste viver conosco e te fizeste hondurenha e morena, tornando-te parte da cultura hondurenha.'
        'Guia-nos pelo caminho da reconciliação, conduz-nos a Jesus, o santo fruto do teu ventre, cobre-nos com o teu manto de amor. Nós te pedimos isso em nome do Pai que te escolheu, do Filho que de ti nasceu e do Espírito Santo que te cobriu.'
        'Amém.'
    )
}
$oldNote = @{
    es='La oración preparatoria aparece abreviada respecto de la edición de 2025, con una puntuación anómala. No consta si fue una abreviación deliberada o un error editorial; se conserva la versión de 2026 sin completarla.'
    en='The preparatory prayer is shorter than in the 2025 edition and has unusual punctuation. Whether the shortening was intentional or an editorial error is unknown; the 2026 wording is retained without additions.'
    pt='A oração preparatória está abreviada em relação à edição de 2025, com pontuação anômala. Não se sabe se a abreviação foi intencional ou um erro editorial; conserva-se a redação de 2026 sem acréscimos.'
}
$newNote = @{
    es='Por decisión editorial de Jose (11-12-2026), esta edición compuesta utiliza la oración preparatoria extensa atestiguada en 2025 y los demás textos de las jornadas de 2026. No se presenta la oración extensa como transcripción literal del folleto de 2026. Se conserva la versión breve de 2026 por separado; no consta si su abreviación fue deliberada.'
    en='By the editorial decision of Jose (11 December 2026), this composite edition uses the longer preparatory prayer attested in 2025 and the remaining daily texts from 2026. The longer prayer is not presented as a literal transcription of the 2026 booklet. The shorter 2026 version is preserved separately; whether it was deliberately shortened is unknown.'
    pt='Por decisão editorial de Jose (11-12-2026), esta edição composta utiliza a oração preparatória extensa atestada em 2025 e os demais textos diários de 2026. A oração extensa não é apresentada como transcrição literal do folheto de 2026. A versão breve de 2026 é conservada separadamente; não se sabe se a abreviação foi intencional.'
}
$intro = @{
    es=' La preparatoria española procede de la copia ya instalada de la edición de 2025 de la Basílica de Nuestra Señora de Suyapa, contrastada con su copia textual pública. EN/PT son traducciones propias revisadas de esa preparatoria; Morenita es una advocación afectuosa, catracha significa hondureña y trigueña alude a su tez morena.'
    en=' The Spanish preparatory prayer comes from the existing catalogue copy of the 2025 edition of the Basilica of Our Lady of Suyapa, checked against its public textual witness. Its English and Portuguese renderings are our revised translations. Morenita is an affectionate title; catracha means Honduran and trigueña refers to her brown complexion.'
    pt=' A preparatória espanhola provém da cópia já instalada da edição de 2025 da Basílica de Nossa Senhora de Suyapa, conferida com seu testemunho textual público. EN/PT são traduções próprias revisadas dessa preparatória. Morenita é uma invocação afetuosa; catracha significa hondurenha e trigueña refere-se à sua tez morena.'
}
$records = @()
for ($i=0;$i -lt 9;$i++) {
    $d=$i+1; $old=$source.days[$i]; $new=$candidate.days[$i]
    if ($old.dayNumber -ne $d -or $active.days[$i].dayNumber -ne $d) { throw 'Unexpected sequence' }
    foreach ($lang in 'es','en','pt') {
        $p=@($old.prayer.$lang -split '\n\n'); $p1=@($source.days[0].prayer.$lang -split '\n\n')
        $activeEs=@(($active.days[$i].prayer.es -split '\n\n')[5..9])
        if (($activeEs -join "`n`n") -cne ($longEs -join "`n`n")) { throw "Active 2025 prayer varies $d" }
        if (($p[0..6] -join "`n`n") -cne ($p1[0..6] -join "`n`n")) { throw "2026 opening varies $d $lang" }
        if ($p[6] -cne $long[$lang][4] -or $p.Count -lt 30 -or $long[$lang].Count -ne 5) { throw 'Unexpected boundaries' }
        $q=@($p[0..4])+@($long[$lang])+@($p[7..($p.Count-1)])
        $new.prayer.$lang=$q -join "`n`n"
        $new.editorialNote.$lang=ReplaceOnce $old.editorialNote.$lang $oldNote[$lang] $newNote[$lang]
        if ($d -eq 1) { $new.editorialNote.$lang += $intro[$lang] }
        $serialized=@($new.prayer.$lang -split '\n\n')
        if ($serialized.Count -ne $p.Count+3 -or ($serialized[0..4] -join "`n`n") -cne ($p[0..4] -join "`n`n") -or ($serialized[10..($serialized.Count-1)] -join "`n`n") -cne ($p[7..($p.Count-1)] -join "`n`n") -or ($serialized[5..9] -join "`n`n") -cne ($long[$lang] -join "`n`n")) { throw "Non-preparatory text changed $d $lang" }
        $records += [pscustomobject][ordered]@{day=$d;lang=$lang;before_sha256=(Sha $old.prayer.$lang);after_sha256=(Sha $new.prayer.$lang);preparatory_2025_sha256=(Sha ($long[$lang] -join "`n`n"));remaining_2026_sha256=(Sha ((@($p[0..4])+@($p[7..($p.Count-1)])) -join "`n`n"));paragraphs_before=$p.Count;paragraphs_after=$serialized.Count;note_sha256=(Sha $new.editorialNote.$lang)}
    }
    foreach ($key in 'dayNumber','theme','scripture','meditation','intentionGuidance','editorialNoteBeforePrayer','editorialSourceUrl') {
        if ((Json $old.$key) -cne (Json $new.$key)) { throw "Other field changed $key $d" }
    }
}
if ($records.Count -ne 27) { throw 'Evidence count' }
$out=(Json $candidate)+"`n"
if ((Json ($out | ConvertFrom-Json)) -cne (Json $candidate)) { throw 'JSON roundtrip' }
$csv=(($records | ConvertTo-Csv -NoTypeInformation) -join "`n")+"`n"
Write-Host "Composite SHA=$(Sha $out); evidence SHA=$(Sha $csv)"
foreach($lang in 'es','en','pt') { Write-Host "$lang shared preparatory SHA=$(Sha ($long[$lang] -join "`n`n"))" }
Write-Host '27/27 day-language combinations, exactly one shared 2025 preparatory block per day, all other 2026 text preserved; other fields and source link unchanged.'
if ($Apply) {
    if ((Test-Path $outputPath) -or (Test-Path "$evidence/day-hashes.csv")) { throw 'No overwrite' }
    [IO.File]::WriteAllText((Join-Path (Get-Location).Path $outputPath),$out,$utf8)
    [IO.File]::WriteAllText((Join-Path (Get-Location).Path "$evidence/day-hashes.csv"),$csv,$utf8)
}
