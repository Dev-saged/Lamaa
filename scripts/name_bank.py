#!/usr/bin/env python3
"""يولّد NameBank.kt من voice/lines.json: الاسم كما يُنطق ومفتاح مقطعه."""
import json
import pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
names = [n for n in json.loads((ROOT / "voice/lines.json").read_text(encoding="utf-8"))["names"] if n["text"]]
rows = "\n".join("        " + "|".join(f"{n['text']}:{n['key']}" for n in names[i:i + 6]) for i in range(0, len(names), 6))
(ROOT / "app/src/main/java/com/lamma/app/domain/commentary/NameBank.kt").write_text(
    "package com.lamma.app.domain.commentary\n\n"
    "/** مولّد من voice/lines.json عبر scripts/name_bank.py، ولا يُعدَّل باليد. */\n"
    f'internal const val NAME_BANK = """\n{rows}\n"""\n', encoding="utf-8")
print(len(names))
