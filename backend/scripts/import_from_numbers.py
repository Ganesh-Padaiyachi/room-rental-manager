#!/usr/bin/env python3
"""Import rent & electricity matrix from Paying guests.numbers into the running API."""

from __future__ import annotations

import json
import re
import sys
import urllib.error
import urllib.request
from numbers_parser import Document

NUMBERS_PATH = (
    "/Users/ganeshpadaiyachi/Library/Mobile Documents/com~apple~Numbers/Documents/"
    "Paying guests.numbers"
)
API_BASE = "http://localhost:8080/api"

MONTHS = {
    "Jan": 1,
    "Feb": 2,
    "Mar": 3,
    "Apr": 4,
    "May": 5,
    "Jun": 6,
    "Jul": 7,
    "Aug": 8,
    "Sep": 9,
    "Oct": 10,
    "Nov": 11,
    "Dec": 12,
}

SKIP_VALUES = {"", "NA", "TBD", "None", 0.0}


def api_get(path: str):
    with urllib.request.urlopen(f"{API_BASE}{path}") as resp:
        return json.load(resp)


def api_put(path: str, body: dict):
    data = json.dumps(body).encode("utf-8")
    req = urllib.request.Request(
        f"{API_BASE}{path}",
        data=data,
        headers={"Content-Type": "application/json"},
        method="PUT",
    )
    with urllib.request.urlopen(req) as resp:
        return json.load(resp)


def normalize_guest(name: str) -> str:
    return re.sub(r"\s+", " ", name.strip().lower())


def parse_row_label(label: str) -> tuple[int, int, str] | None:
    label = str(label).strip()
    match = re.match(r"(\d{4})\s+(\w+)\s+-\s+(Rent|Elec bill)", label, re.I)
    if not match:
        return None
    year = int(match.group(1))
    month = MONTHS.get(match.group(2)[:3].title())
    if not month:
        return None
    charge = "RENT" if match.group(3).lower().startswith("rent") else "ELECTRICITY"
    return year, month, charge


def parse_amount(text: str) -> float | None:
    match = re.search(r"([\d.]+)\s*k\b", text, re.I)
    if match:
        return float(match.group(1)) * 1000
    match = re.search(r"(\d+(?:\.\d+)?)", text.replace(",", ""))
    if match:
        return float(match.group(1))
    return None


def parse_cell(text: str, charge_type: str) -> dict | None:
    if text in SKIP_VALUES:
        return None
    raw = str(text).strip()
    if not raw or raw.upper() == "NA":
        return None

    lower = raw.lower()
    paid = "paid" in lower or raw == "Paid"
    if raw in ("8k", "8.5k", "9k", "4.5k", "7k", "7.5k") or re.fullmatch(r"[\d.]+k", raw, re.I):
        paid = False

    sub_meter_units = None
    unit_match = re.search(r"sub meter\s*-\s*(\d+)\s*units", raw, re.I)
    if unit_match:
        sub_meter_units = int(unit_match.group(1))
    elif re.search(r"sub meter\s*-\s*$", raw, re.I):
        sub_meter_units = None

    combined_with_note = None
    if "combined with" in lower:
        combined_with_note = raw if len(raw) < 120 else raw.split("\n")[0]

    meter_reading_notes = None
    meter_lines = [
        line
        for line in raw.split("\n")
        if re.search(r"\d+\s*-\s*\d+\s*=\s*\d+\s*units|current reading|\d{1,2}/\d{1,2}/\d{4}", line, re.I)
        and "sub meter" not in line.lower()
    ]
    if meter_lines:
        meter_reading_notes = "\n".join(meter_lines)

    expected = parse_amount(raw)
    if expected is None and charge_type == "RENT":
        if raw.endswith("k") or re.search(r"\d\s*k", raw, re.I):
            expected = parse_amount(raw.split()[0])

    return {
        "expectedAmount": expected,
        "paid": paid,
        "paymentNotes": raw,
        "subMeterUnits": sub_meter_units,
        "meterReadingNotes": meter_reading_notes,
        "combinedWithNote": combined_with_note,
    }


def build_stay_lookup(stays: list[dict]) -> dict[tuple[str, str], int]:
    lookup: dict[tuple[str, str], int] = {}
    for stay in stays:
        key = (stay["roomName"].strip(), normalize_guest(stay["guestName"]))
        lookup[key] = stay["id"]
        # Numbers sheet uses short name for historical Rajesh Verma column
        short = normalize_guest(stay["guestName"].split("(")[0])
        lookup.setdefault((stay["roomName"].strip(), short), stay["id"])
    return lookup


def main() -> int:
    try:
        stays = api_get("/stays?status=ALL")
    except urllib.error.URLError as exc:
        print(f"Cannot reach API at {API_BASE}. Start the backend first.\n{exc}", file=sys.stderr)
        return 1

    doc = Document(NUMBERS_PATH)
    table = doc.sheets[0].tables[0]

    room_names = [str(table.cell(0, c).value or "").strip() for c in range(1, table.num_cols)]
    guest_names = [str(table.cell(3, c).value or "").strip() for c in range(1, table.num_cols)]

    stay_lookup = build_stay_lookup(stays)
    imported = 0
    skipped = 0
    missing_stays = set()

    for r in range(12, table.num_rows):
        label = table.cell(r, 0).value
        parsed = parse_row_label(str(label))
        if not parsed:
            continue
        year, month, charge_type = parsed

        for c in range(1, table.num_cols):
            room = room_names[c - 1]
            guest = guest_names[c - 1]
            if not room or not guest or guest.upper() == "TBD":
                continue

            cell = table.cell(r, c).value
            payload = parse_cell(cell, charge_type)
            if not payload:
                skipped += 1
                continue

            stay_id = stay_lookup.get((room, normalize_guest(guest)))
            if not stay_id:
                missing_stays.add(f"{guest} @ {room}")
                continue

            body = {
                "stayId": stay_id,
                "year": year,
                "month": month,
                "chargeType": charge_type,
                **payload,
            }
            api_put("/monthly", body)
            imported += 1

    print(f"Imported/updated {imported} monthly records ({skipped} empty cells skipped).")
    if missing_stays:
        print("No matching stay for:", ", ".join(sorted(missing_stays)))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
