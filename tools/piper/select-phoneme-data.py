"""Copy only the bundled eSpeak data required by Catholic1's voice catalog."""
import sys
from zipfile import ZIP_DEFLATED, ZipFile

DATA_FILES = (
    "en_dict", "es_dict", "pt_dict", "intonations", "phondata", "phondata-manifest",
    "phonindex", "phontab", "lang/gmw/en", "lang/gmw/en-US", "lang/roa/es", "lang/roa/es-419",
    "lang/roa/pt", "lang/roa/pt-BR",
)

with ZipFile(sys.argv[1]) as upstream, ZipFile(sys.argv[2], "w", ZIP_DEFLATED) as selected:
    for name in DATA_FILES:
        meta = upstream.getinfo("assets/espeak-ng-data/" + name)
        selected.writestr(name, upstream.read(meta), compress_type=ZIP_DEFLATED)
