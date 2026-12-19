"""Genera backend/data/brawler_stats.json desde los CSV crudos de BrawlAPI.

Uso:
    python -m scripts.build_brawler_stats

Fuente: https://api.brawlapi.com/v2/raw/csv_logic/{characters,skills}
Los nombres son los INTERNOS del juego (ej. ShotgunGirl = Shelly). El mapeo a
nombre visible se hace aparte; aquí no se adivina.

Nivel 11: se calcula con un multiplicador POR BRAWLER. Por defecto usa 2.0
(regla +10% por nivel, ver docs). Es una ESTIMACIÓN: marcada con
`level11_source = "estimate_10pct_per_level"`. No es dato oficial.
"""

from __future__ import annotations

import json
import re
from pathlib import Path
from typing import Any

import httpx

RAW_BASE = "https://api.brawlapi.com/v2/raw/csv_logic"
PUBLIC_BASE = "https://api.brawlapi.com/v1"
OUT_PATH = Path(__file__).resolve().parent.parent / "data" / "brawler_stats.json"
DEFAULT_LEVEL11_MULTIPLIER = 2.0  # +10% por nivel desde nivel 1 => 1 + 10 * 0.10
LEVEL11_SOURCE = "estimate_10pct_per_level"


def _unwrap(payload: Any) -> list[dict[str, Any]]:
    """La API devuelve {"metadata":..., "data": ...} con data como lista u objeto."""
    data = payload.get("data", payload) if isinstance(payload, dict) else payload
    if isinstance(data, dict):
        return list(data.values())
    return list(data)


def fetch_raw(client: httpx.Client, path: str) -> list[dict[str, Any]]:
    resp = client.get(f"{RAW_BASE}/{path}")
    resp.raise_for_status()
    return _unwrap(resp.json())


def _norm(s: str | None) -> str:
    return re.sub(r"[^a-z0-9]", "", (s or "").lower())


# ItemName del CSV que NO coincide con el nombre visible, verificado a mano.
ITEM_ALIASES: dict[str, str] = {
    "jae": "Jae-Yong",
    "buzz": "Buzz Lightyear",
    "melody": "Melodie",
    "lolla": "Lola",
    "ricochet": "Rico",
}


def fetch_public_names(client: httpx.Client) -> dict[str, str]:
    """Mapa normalizado (ItemName) -> nombre visible de BrawlAPI v1."""
    resp = client.get(f"{PUBLIC_BASE}/brawlers")
    resp.raise_for_status()
    names = {_norm(b["name"]): b["name"] for b in resp.json().get("list", []) if b.get("name")}
    for item, display in ITEM_ALIASES.items():
        names[_norm(item)] = display
    return names


def build_entries(
    characters: list[dict[str, Any]],
    skills: list[dict[str, Any]],
    public_names: dict[str, str] | None = None,
    level11_multiplier: float = DEFAULT_LEVEL11_MULTIPLIER,
) -> list[dict[str, Any]]:
    skills_by_name = {s.get("Name"): s for s in skills if s.get("Name")}
    public_names = public_names or {}
    entries: list[dict[str, Any]] = []
    for c in characters:
        name = c.get("Name")
        hp = c.get("Hitpoints")
        # Solo brawlers jugables: sin Disabled, con vida > 0 y con arma.
        if not name or c.get("Disabled") or not hp or not c.get("WeaponSkill"):
            continue
        weapon = skills_by_name.get(c["WeaponSkill"], {})
        dmg = weapon.get("Damage")
        entries.append(
            {
                "internal_name": name,
                # None si el brawler no aparece en BrawlAPI v1 (no mapeado, no inventado).
                "display_name": public_names.get(_norm(c.get("ItemName"))),
                "item_name": c.get("ItemName"),
                "hitpoints_base": hp,
                "hitpoints_level11_estimate": round(hp * level11_multiplier),
                "speed": c.get("Speed"),
                "weapon_skill": c["WeaponSkill"],
                "damage_per_bullet_base": dmg,
                "damage_per_bullet_level11_estimate": (
                    round(dmg * level11_multiplier) if isinstance(dmg, (int, float)) and dmg > 0 else None
                ),
                "bullets_per_attack": weapon.get("NumBulletsInOneAttack"),
                "attack_range": c.get("AutoAttackRange"),
                "level11_source": LEVEL11_SOURCE,
                "level11_multiplier": level11_multiplier,
            }
        )
    entries.sort(key=lambda e: e["internal_name"])
    return entries


def main() -> None:
    with httpx.Client(timeout=60.0) as client:
        characters = fetch_raw(client, "characters")
        skills = fetch_raw(client, "skills")
        public_names = fetch_public_names(client)
    entries = build_entries(characters, skills, public_names)
    OUT_PATH.parent.mkdir(parents=True, exist_ok=True)
    OUT_PATH.write_text(
        json.dumps(
            {
                "source": "https://api.brawlapi.com/v2/raw/csv_logic",
                "level11_note": "Estimación. Multiplicador por brawler pendiente de validar.",
                "count": len(entries),
                "brawlers": entries,
            },
            ensure_ascii=False,
            indent=2,
        ),
        encoding="utf-8",
    )
    print(f"{len(entries)} brawlers -> {OUT_PATH}")


if __name__ == "__main__":
    main()
