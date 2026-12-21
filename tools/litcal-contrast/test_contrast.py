#!/usr/bin/env python3
"""Self-tests of contrast.py with synthetic answers (keys and grades only, written here, nothing copied from LitCal).

    python3 -I tools/litcal-contrast/test_contrast.py
"""
import datetime as dt
import json
import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import contrast  # noqa: E402

YEAR = 2026


def app_tsv(path, mm_rank="FEAST"):
    with open(path, "w", encoding="utf-8") as f:
        f.write(f"#catholic1-dump\tv1\t{YEAR}\tfalse\tfalse\tfalse\n")
        for d in contrast.civil_days(YEAR):
            iso, sunday = d.isoformat(), d.isoweekday() == 7
            if iso == f"{YEAR}-07-22":
                f.write(f"{iso}\tmary_magdalene\tGENERAL_ROMAN\tmary_magdalene\t{mm_rank}\t\t\tmary_magdalene\t0\n")
            else:
                rank = "SUNDAY" if sunday else "FERIAL"
                f.write(f"{iso}\tday_{iso}\tSEASON\t\t{rank}\t\t\tday_{iso}\t{int(sunday)}\n")


def litcal(mm_grade=3, **over):
    events = [{"event_key": "SyntheticVigil", "grade": 6, "year": YEAR - 1, "month": 12, "day": 31, "is_vigil_mass": True}]
    for d in contrast.civil_days(YEAR):
        if d.isoformat() == f"{YEAR}-07-22":
            events.append({"event_key": "StMaryMagdalene", "grade": mm_grade, "year": YEAR, "month": 7, "day": 22})
        else:
            events.append({"event_key": "SyntheticDay", "grade": 0, "year": d.year, "month": d.month, "day": d.day})
    data = {"litcal": events, "metadata": {"version": "5.7"},
            "settings": {"year": YEAR, "year_type": "CIVIL", "epiphany": "JAN6", "ascension": "THURSDAY",
                         "corpus_christi": "THURSDAY", "locale": "la"}}
    for k, v in over.items():
        sect, key = k.split("__")
        data[sect][key] = v
    return json.dumps(data).encode()


class ContrastTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.mkdtemp()
        self.app = os.path.join(self.tmp, "app.tsv")
        app_tsv(self.app)

    def run_tool(self, body, *extra):
        j = os.path.join(self.tmp, "l.json")
        with open(j, "wb") as f:
            f.write(body)
        out = os.path.join(self.tmp, "r.md")
        code = contrast.main(["--anio", str(YEAR), "--app-tsv", self.app, "--litcal-json", j, "--salida", out, *extra])
        with open(out, encoding="utf-8") as f:
            return code, f.read()

    def parse(self, status=200, ctype="application/json", body=None):
        return contrast.parse_litcal(status, ctype, body if body is not None else litcal(), YEAR, (False, False, False), {"5.7"})

    def test_sunday_grade_five_requires_matching_ordinary_week(self):
        a = contrast.AppDay("2027-01-17", "ot_2_sunday", "SEASON", "", "SUNDAY", [], "", "ot_2_sunday", True)
        def same(key):
            return contrast.compatible(a, contrast.LitDay(a.date, [{"key": key, "grade": 5}]))
        self.assertTrue(same("OrdSunday2"))
        self.assertFalse(same("OrdSunday3"))
        self.assertFalse(same("Presentation"))
        self.assertFalse(same("Christmas2"))
        a.sunday = False
        self.assertFalse(same("OrdSunday2"))

    def test_christmas_second_sunday_is_not_epiphany(self):
        a = contrast.AppDay("2027-01-03", "christmas_0_sunday", "SEASON", "", "SUNDAY", [], "", "christmas_0_sunday", True)
        self.assertTrue(contrast.sunday_matches(a, {"key": "Christmas2", "grade": 5}))
        a.lectionary = "epiphany"
        self.assertFalse(contrast.sunday_matches(a, {"key": "Christmas2", "grade": 5}))

    def test_http_503_is_unverified(self):
        with self.assertRaisesRegex(contrast.Unverified, "HTTP 503"):
            self.parse(status=503, body=b"")

    def test_http_200_with_html_is_unverified(self):
        with self.assertRaisesRegex(contrast.Unverified, "tipo de contenido"):
            self.parse(ctype="text/html")

    def test_truncated_json_is_unverified(self):
        code, text = self.run_tool(litcal()[:-200])
        self.assertEqual(2, code)
        self.assertIn("«sin verificar»", text)
        self.assertIn("truncado", text)
        self.assertNotIn("| Fecha |", text)

    def test_unknown_version_is_unverified(self):
        code, text = self.run_tool(litcal(metadata__version="5.9"))
        self.assertEqual(2, code)
        self.assertIn("versión desconocida", text)

    def test_reviewed_version_can_be_accepted_explicitly(self):
        code, _ = self.run_tool(litcal(metadata__version="5.9"), "--version-conocida", "5.9")
        self.assertEqual(1, code)

    def test_liturgical_year_type_is_unverified(self):
        code, text = self.run_tool(litcal(settings__year_type="LITURGICAL"))
        self.assertEqual(2, code)
        self.assertIn("año litúrgico incorrecto", text)

    def test_wrong_year_is_unverified(self):
        code, text = self.run_tool(litcal(settings__year=YEAR + 1))
        self.assertEqual(2, code)
        self.assertIn("año litúrgico incorrecto", text)

    def test_national_calendar_is_unverified(self):
        with self.assertRaisesRegex(contrast.Unverified, "national_calendar"):
            self.parse(body=litcal(settings__national_calendar="IT"))

    def test_other_transfer_option_is_unverified(self):
        with self.assertRaisesRegex(contrast.Unverified, "ascension"):
            self.parse(body=litcal(settings__ascension="SUNDAY"))

    def test_missing_date_is_unverified(self):
        data = json.loads(litcal())
        data["litcal"] = [e for e in data["litcal"] if not (e["month"] == 3 and e["day"] == 3)]
        with self.assertRaisesRegex(contrast.Unverified, "incompleta"):
            self.parse(body=json.dumps(data).encode())

    def test_non_vigil_event_outside_the_year_is_unverified(self):
        data = json.loads(litcal())
        data["litcal"][0]["is_vigil_mass"] = False
        with self.assertRaisesRegex(contrast.Unverified, "año litúrgico incorrecto"):
            self.parse(body=json.dumps(data).encode())

    def test_mary_magdalene_memorial_is_detected(self):
        code, text = self.run_tool(litcal(mm_grade=3))
        self.assertEqual(1, code)
        self.assertIn("**María Magdalena** · presente", text)
        row = next(l for l in text.splitlines() if l.startswith(f"| {YEAR}-07-22"))
        self.assertIn("defecto real", row)
        self.assertIn("se aparta LitCal", row)
        self.assertIn("3-VI-2016", row)
        self.assertIn("mantener Catholic1", row)

    def test_mary_magdalene_detected_by_date_without_mapping(self):
        mapa = os.path.join(self.tmp, "vacio.tsv")
        with open(mapa, "w") as f:
            f.write("litcal_key\tcatholic1_id\tfuente\n")
        code, text = self.run_tool(litcal(mm_grade=3), "--mapa", mapa)
        self.assertIn("presente (por fecha", text)

    def test_mary_magdalene_feast_in_litcal_is_resolved(self):
        code, text = self.run_tool(litcal(mm_grade=4))
        self.assertEqual(0, code)
        self.assertIn("resuelta en LitCal", text)

    def test_catholic1_departing_from_the_decree_is_named(self):
        app_tsv(self.app, mm_rank="MEMORIAL")
        _, text = self.run_tool(litcal(mm_grade=4))
        row = next(l for l in text.splitlines() if l.startswith(f"| {YEAR}-07-22"))
        self.assertIn("se aparta Catholic1", row)

    def test_vigils_are_listed_apart(self):
        _, text = self.run_tool(litcal())
        self.assertIn("## Vigilias (separadas, no comparadas) · 0", text)  # the only vigil falls before the year

    def test_report_holds_no_names(self):
        _, text = self.run_tool(litcal())
        for field in ("grade_lcl", "\"name\""):
            self.assertNotIn(field, text)

    def test_url_has_no_national_or_diocesan_parameter(self):
        url = contrast.litcal_url(YEAR, False, False, False)
        self.assertEqual(f"https://litcal.johnromanodorazio.com/api/v5/calendar/{YEAR}?year_type=CIVIL", url)
        self.assertNotIn("national", contrast.litcal_url(YEAR, True, True, True))

    def test_year_is_mandatory(self):
        with self.assertRaises(SystemExit):
            contrast.main(["--app-tsv", self.app])


if __name__ == "__main__":
    unittest.main()
