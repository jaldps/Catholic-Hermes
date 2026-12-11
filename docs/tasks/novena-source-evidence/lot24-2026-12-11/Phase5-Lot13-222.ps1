$ErrorActionPreference='Stop'
$u=New-Object Text.UTF8Encoding($false)
function Change($p,$old,$new){
 $path=(Resolve-Path $p).Path
 $raw=[IO.File]::ReadAllText($path)
 $old=$old.Replace("`r`n","`n");$new=$new.Replace("`r`n","`n")
 $lf=$raw.Replace("`r`n","`n")
 if([regex]::Matches($lf,[regex]::Escape($old)).Count -ne 1){throw "anchor $p"}
 $out=$lf.Replace($old,$new)
 if($env:APPLY -eq '1'){[IO.File]::WriteAllText($path,$out,$u)}
 Write-Host "Validated $p"
}
$base='app/src/main/java/com/example/ui/screens'
$test='app/src/test/java/com/example'
$old=@'
        "novena-de-alguinaldos" -> if (language != AppLanguage.ES) {
'@
$new=@'
        "novena-de-alguinaldos" -> if (language == AppLanguage.ES) {
            val groups = aguinaldosSpanishRubrics.zip(listOf(threeGlory, repeated(9, hail), listOf(pn, am, gl)))
                .map { (rubric, steps) ->
                    val hits = paragraphs.indices.filter { paragraphs[it].endsWith("\n$rubric") }
                    if (hits.size != 1 || paragraphs.sumOf { Regex(Regex.escape(rubric)).findAll(it).count() } != 1)
                        return emptyList()
                    NovenaCountBlock(hits.single(), steps)
                }
            val before = listOf("Oración para todos los días", "Oración a la Santísima Virgen", "Oración a san José")
            val after = listOf("Consideración del día", "Oración a san José", "Gozos")
            if (groups.first().paragraph == 1 &&
                groups.zipWithNext().all { (a, b) -> a.paragraph < b.paragraph } &&
                groups.map { paragraphs.getOrNull(it.paragraph - 1) } == before &&
                groups.map { paragraphs.getOrNull(it.paragraph + 1) } == after &&
                groups.zip(aguinaldosSpanishRubrics).all { (block, rubric) ->
                    paragraphs[block.paragraph].removeSuffix("\n$rubric").isNotBlank()
                }) abbreviated(groups) else emptyList()
        } else {
'@
# Validate and apply both counter edits atomically within the same file.
$path="$base/NovenaPrayerCounters.kt"
$raw=[IO.File]::ReadAllText((Resolve-Path $path)).Replace("`r`n","`n")
foreach($anchor in @($old,'private val father = LocalizedText("Padre nuestro", "Our Father", "Pai-Nosso")')){
 if([regex]::Matches($raw,[regex]::Escape($anchor)).Count -ne 1){throw 'counter anchor'}
}
$raw=$raw.Replace($old,$new)
$oldEnd=@'
                groups.map { paragraphs.getOrNull(it.paragraph + 1) } == following) abbreviated(groups) else emptyList()
        } else emptyList()
        "novena-de-la-presentacion-de-la-virgen-maria" -> {
'@
$newEnd=$oldEnd.Replace('} else emptyList()', '} else emptyList()')
$newEnd=$newEnd.Replace("        } else emptyList()`n        ""novena-de-la-presentacion", "        }`n        ""novena-de-la-presentacion")
if([regex]::Matches($raw,[regex]::Escape($oldEnd)).Count -ne 1 -or $newEnd -ceq $oldEnd){throw 'counter end'}
$raw=$raw.Replace($oldEnd,$newEnd)
$defs=@'
// Exact embedded Spanish rubrics in the 1956 Aguinaldos witness.
internal val aguinaldosSpanishRubrics = listOf(
    "(Se reza tres veces el Gloria Patri).",
    "(Nueve veces el Avemaría).",
    "(Padrenuestro, Avemaría y Gloria)."
)

'@
$raw=$raw.Replace('private val father = LocalizedText("Padre nuestro", "Our Father", "Pai-Nosso")',$defs+"`n"+'private val father = LocalizedText("Padre nuestro", "Our Father", "Pai-Nosso")')
if($env:APPLY -eq '1'){[IO.File]::WriteAllText((Resolve-Path $path),$raw,$u)}
Write-Host "Validated $path"
$old=@'
        "novena-al-santo-rostro-de-jesus", "novena-de-alguinaldos" -> for (block in blocks) {
            edits[block.paragraph] = commonSteps(block) ?: return text
        }
'@
$new=@'
        "novena-al-santo-rostro-de-jesus" -> for (block in blocks) {
            edits[block.paragraph] = commonSteps(block) ?: return text
        }
        "novena-de-alguinaldos" -> for ((index, block) in blocks.withIndex()) {
            val words = commonSteps(block) ?: return text
            if (language == AppLanguage.ES) {
                val suffix = "\n" + (aguinaldosSpanishRubrics.getOrNull(index) ?: return text)
                val paragraph = paragraphs[block.paragraph]
                if (!paragraph.endsWith(suffix)) return text
                val body = paragraph.removeSuffix(suffix)
                if (body.isBlank()) return text
                edits[block.paragraph] = body + "\n\n" + words
            } else edits[block.paragraph] = words
        }
'@
Change "$base/NovenaNarration.kt" $old $new
$path="$test/NovenaPhase5Lot05Test.kt"
$raw=[IO.File]::ReadAllText((Resolve-Path $path)).Replace("`r`n","`n")
$old='Triple("novena-de-alguinaldos", enPt, listOf("GGG", "HHHHHHHHH", "FHG"))'
$new='Triple("novena-de-alguinaldos", all, listOf("GGG", "HHHHHHHHH", "FHG"))'
if([regex]::Matches($raw,[regex]::Escape($old)).Count -ne 1){throw 'test languages'}
$raw=$raw.Replace($old,$new)
$old='                    } else edits[block.paragraph] = words.joinToString("\n\n")'
$new=@'
                    } else if (id == "novena-de-alguinaldos" && language == AppLanguage.ES) {
                        edits[block.paragraph] = p[block.paragraph].substringBeforeLast('\n') + "\n\n" + words.joinToString("\n\n")
                    } else edits[block.paragraph] = words.joinToString("\n\n")
'@
if([regex]::Matches($raw,[regex]::Escape($old)).Count -ne 1){throw 'test expansion'}
$raw=$raw.Replace($old,$new)
if($env:APPLY -eq '1'){[IO.File]::WriteAllText((Resolve-Path $path),$raw,$u)}
Write-Host "Validated $path"
if($env:APPLY -ne '1'){Write-Host 'Dry run only'}else{Write-Host 'Applied Aguinaldos Spanish audio and counter support'}
