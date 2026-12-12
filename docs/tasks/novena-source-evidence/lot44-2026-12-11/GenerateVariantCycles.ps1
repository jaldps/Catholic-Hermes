param([switch]$Apply)
$ErrorActionPreference='Stop'
$utf8=New-Object Text.UTF8Encoding($false)
function Sha($s){$h=[Security.Cryptography.SHA256]::Create();try{([BitConverter]::ToString($h.ComputeHash($utf8.GetBytes($s)))).Replace('-','').ToLowerInvariant()}finally{$h.Dispose()}}
function Rule($file,$lang,$start,$size,$labels,$hashes){[pscustomobject]@{file=$file+'.json';lang=$lang;start=$start;size=$size;labels=$labels;hashes=$hashes}}
$en=@('Our Father','Hail Mary','Glory be')
$pt=@('Pai-Nosso','Ave-Maria','Glória ao Pai')
$rules=@(
 (Rule '084' 'es' 14 19 @('Padre Nuestro','Dios te salve, María','Gloria al Padre') @('6fa81058bab7af3905aa021c6200db103779f5b7d8e63d31c147e54088164837'))
 (Rule '085' 'en' 13 18 $en @('be1c2110b65ce5a32bc0a1c63bd0e6a1eac66c86d37dd7a7def6378cdc1a931f'))
 (Rule '111' 'es' 70 80 @('Padre nuestro.','Ave María.','Gloria al Padre.') @('37d0b9613eec68f732ef96ca8c6db89f90dd1f6e8841dfaab75446ff675a02c8'))
 (Rule '125' 'en' 6 14 $en @('7bb22b082e45b1504d676e6af929840cf55973ecc0ed5ae81fd3111b1a779059'))
 (Rule '139' 'en' 7 13 @('Our Father','Hail Mary','Glory be to the Father') @(
  '7483190c99670e44acbd86f373e2b682c661b3b2daf09397ad91755ac0451126',
  '1c076ac31094310159e2ab29d74fe60ff09ce634449526e7eea24927a1173843',
  '3279bbb042a4c2d33328d9e0c9f59c406abe6c0351aeadea68284e0c32066732',
  'ba1ad6c466c3ba15e03206f11958e20b7412ec9721050f43671d029ffe4a9577',
  '5166d2e13e96844392b7863f3407c66dc27a740c41210338a32227c918b37442',
  '36a6c6aa4df0af190df5062c030c1a239550bbd458c44e3ffda84c57d1f5ea30',
  '71aef698dea006c8a18fd5fed2f59cc96fdb9d8421e461394ff8eecacdd68a61',
  'aac348641e9620cd408d10fdca4248e50ca30fbecffb5e58770859896b53834c',
  'd14dae1856e0137990fc4299bbbee7bdbdf96e883333c62c2b6d2d9ff9a40225'))
 (Rule '139' 'pt' 7 13 $pt @(
  '47cf7edb8bfe7962bdcdfee0215d137f27c205a9a55bd10112dd9d573629c599',
  '193187f277025f23b802ccd524c667b6c8e7f425b6f7e20b0d34c8995193ae78',
  '4c28a312447d36fd337f9ce66372074c9acb0b3ad00db3fea8476d173a02cce8',
  'a6c91e331a70944f9c1d67916a39590d763525024ded9d870f7d7601b0056e9c',
  '9352ee8be6754a6eb818911156335514c4ad18ed896ad2d75079b43f168761d1',
  'aa6ffcef8ef4b0c1333c8c4c350ae650b23506beba71921dd38fff8fa6b600d8',
  'c64c78ec95ba961f14ff44c8d98bf7fc00e3cb72ff1985607c68c293f43c85d1',
  '871383e049d058d4968d30528f8ff5b7d8da9d9b93698dc4ef145112544934a3',
  'af8fbc5d0124483477b6d724c64f3f48985bd0df07eccf7e0218ee55731dad69'))
 (Rule '177' 'pt' 8 17 $pt @('84923b4f6d3643a0721fc3592892a20ae3c722de37bbb019d2540724ab1b5900'))
 (Rule '233' 'en' 22 27 $en @('2c12c9ea4aec0f040e35c85e233c3e2759989507ef83a1083683b5d9b8e6c0f6'))
)
$root='app/src/main/assets/novenas'
$idx=Get-Content "$root/index.json" -Raw -Encoding UTF8|ConvertFrom-Json
$rows=@();$entries=@()
foreach($r in $rules){
 $path="$root/$($r.file)"
 $e=@($idx|Where-Object bodyFile -ceq $r.file)
 if($e.Count -ne 1){throw 'Index'}
 $id=$e[0].id;$l=$r.lang;$at=[int]$r.start
 $n=Get-Content $path -Raw -Encoding UTF8|ConvertFrom-Json
 $assetSha=(Get-FileHash $path).Hash.ToLowerInvariant()
 if(($n.days.dayNumber -join ',') -cne '1,2,3,4,5,6,7,8,9'){throw 'Day sequence'}
 foreach($d in $n.days){
  $p=@($d.prayer.$l -split '\n\s*\n'|ForEach-Object {$_.Trim()}|Where-Object {$_})
  $h=Sha ($p -join "`n`n")
  $expected=if($r.hashes.Count -eq 1){$r.hashes[0]}else{$r.hashes[$d.dayNumber-1]}
  if($p.Count -ne $r.size -or $d.prayer.$l -cne $d.meditation.$l -or ($p[$at..($at+2)]-join '|') -cne ($r.labels-join '|') -or @($p|Where-Object {$_ -cin $r.labels}).Count -ne 3 -or $h -cne $expected){throw "Body changed $id $l D$($d.dayNumber)"}
  $rows+=[pscustomobject][ordered]@{file=$r.file;id=$id;lang=$l;day=$d.dayNumber;start=$at;labels=$r.labels-join '|';size=$p.Count;body_sha256=$h;asset_sha256=$assetSha;previous=$p[$at-1];tail=$p[($at+3)..($p.Count-1)]-join ' | '}
 }
 $labels=($r.labels|ForEach-Object {'"'+$_+'"'})-join ', '
 $hashes=($r.hashes|ForEach-Object {'"'+$_+'"'})-join ",`n            "
 $entries+='    "'+$id+'|'+$l+'" to VariantCycle('+$at+', listOf('+$labels+'), setOf('+"`n            "+$hashes+"`n    )),"
}
if($rows.Count -ne 72 -or $rules.Count -ne 8){throw 'Scope'}
$source=@'
package com.example.ui.screens

import com.example.data.models.AppLanguage

/** Lot 44: literal label variants and reviewed, distinct daily bodies. */
private data class VariantCycle(val start: Int, val labels: List<String>, val bodySha256s: Set<String>)

private val reviewedVariantCycles = mapOf(
'@
$source+="`n"+($entries-join "`n")+"`n"+@'
)

internal fun hasReviewedVariantCycle(id: String, language: AppLanguage): Boolean =
    "$id|${language.code}" in reviewedVariantCycles

internal fun reviewedVariantCycleStart(id: String, language: AppLanguage, paragraphs: List<String>): Int? {
    val rule = reviewedVariantCycles["$id|${language.code}"] ?: return null
    if (!hasExactUniqueCycleLabels(rule.start, rule.labels, paragraphs)) return null
    return rule.start.takeIf { reviewedBodyFingerprint(paragraphs) in rule.bodySha256s }
}
'@+"`n"
$csv=($rows|ConvertTo-Csv -NoTypeInformation)-join "`n";$csv+="`n"
Write-Host "8 pairs, 72 day-language bodies; CSV SHA $(Sha $csv); Kotlin SHA $(Sha $source); Apply=$Apply"
if($Apply){
 $dest='app/src/main/java/com/example/ui/screens/NovenaReviewedVariantCycles.kt'
 if(Test-Path $dest){throw 'Already generated'}
 [IO.File]::WriteAllText((Join-Path (Get-Location) $dest),$source,$utf8)
 [IO.File]::WriteAllText((Join-Path (Get-Location) 'docs/tasks/novena-source-evidence/lot44-2026-12-11/variant-cycles.csv'),$csv,$utf8)
}
