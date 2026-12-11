$ErrorActionPreference='Stop'
$repo=(Resolve-Path '../../repo').Path
. ([scriptblock]::Create((Get-Content '../intercede-expanded-worker9/Compare-Helpers.ps1' -Raw -Encoding UTF8)))
$formulas=Extract-Formulas
$m=Import-Csv (Join-Path $repo 'docs/tasks/NOVENA-PHASE2-SOURCE-MATRIX.csv')
$sitemap=Get-Content '../intercede-expanded-worker9/sitemap-urls.txt' -Encoding UTF8
$spec=@(@('128','st-raphael-novena','en','pt'),@('173','st-jane-frances-de-chantal-novena','en','pt'),@('189','st-rita-novena','en','pt'),@('212','holy-spirit-novena','es','en'))
$rows=@();$pages=@();$hashes=@()
foreach($sp in $spec){$id=$sp[0];$enUrl='https://catholicnovenaapp.com/novenas/'+$sp[1]+'/';$p=Join-Path $repo "app/src/main/assets/novenas/$id.json";$bh=Hash-File $p;$j=Get-Content $p -Raw -Encoding UTF8|ConvertFrom-Json;Assert (($j.days.dayNumber -join ',') -ceq '1,2,3,4,5,6,7,8,9') 'Days';$en=Fetch $enUrl;$alt=Alt-Links $en
 foreach($l in $sp[2..3]){$url=$alt[$l];Assert ($url -in $sitemap) "Sitemap $id/$l";$h=if($l -eq 'en'){$en}else{Fetch $url};$info=Page-Info $h $url $l $enUrl;$matrix=$m|Where-Object {$_.archivo -eq "$id.json" -and $_.idioma -eq $l};$titleMatch=((Tokens $info.title)-join ' ') -ceq ((Tokens $matrix.titulo)-join ' ')
 $pages+=[pscustomobject]@{id=$id;lang=$l;url=$url;title=$info.title;matrix_title=$matrix.titulo;title_tokens_equal=$titleMatch;canonical_lang_reciprocal_verified=$true;days=9;decoded_html_sha256=Hash-Text $h;base_sha256=$bh}
 foreach($d in $j.days){$raw=$d.prayer.$l;$local=Norm $raw;$w=Extract-WebDay $h $d.dayNumber;$stats=Compare-Body $local $w.body $l;$rows+=[pscustomobject]@{id=$id;lang=$l;day=$d.dayNumber;url=$url;base_sha256=$bh;local_raw_sha256=Hash-Text $raw;local_norm_sha256=Hash-Text $local;source_norm_sha256=Hash-Text $w.body;meditation_sha256=Hash-Text $d.meditation.$l;parity=($raw -ceq $d.meditation.$l);result=$stats.result;local_tokens=$stats.local_tokens;source_tokens=$stats.source_tokens;prefix_tokens=$stats.prefix_tokens;suffix_tokens=$stats.suffix_tokens;local_delta_tokens=$stats.local_delta_tokens;source_delta_tokens=$stats.source_delta_tokens;title_tokens_equal=$titleMatch};if($stats.result -ne 'exacto_normalizado'){$a=@(Tokens $local);$b=@(Tokens $w.body);$i=$stats.prefix_tokens;$ac=$stats.local_delta_tokens;$bc=$stats.source_delta_tokens;"$id/$l D$($d.dayNumber): $($stats.result) at $i local $ac source $bc";if($d.dayNumber -eq 1 -or $id -eq '189' -or $id -eq '212'){if($ac -le 20 -and $ac -gt 0){'local delta '+($a[$i..($i+$ac-1)] -join ' ')};if($bc -le 8 -and $bc -gt 0){'source delta '+($b[$i..($i+$bc-1)] -join ' ')}}}}
 }
 Assert ((Hash-File $p) -ceq $bh) "Base changed $id";$hashes+=[pscustomobject]@{id=$id;base_sha256=$bh};$rows|Export-Csv './days.csv' -NoTypeInformation -Encoding UTF8;$pages|Export-Csv './pages.csv' -NoTypeInformation -Encoding UTF8
}
$hashes|Export-Csv './base-hashes.csv' -NoTypeInformation -Encoding UTF8
Assert ($rows.Count -eq 72 -and $pages.Count -eq 8) 'Expected count'
$rows|Group-Object id,lang,result|Select-Object Count,Name|Format-Table -AutoSize
