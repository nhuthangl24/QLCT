"""
Export toàn bộ Cloud Firestore của Cashie (project giuakydidong)
bao gồm collection gốc `users` và cả 4 subcollection (`categories`, `wallets`,
`monthly_balances`, `transactions`) ra file JSON đầy đủ và CSV giao dịch.

Cách chạy lại bất cứ lúc nào:
    python firestore_export/export_firestore.py
"""
import csv
import json
import urllib.request
from datetime import datetime
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent
GOOGLE_SERVICES = BASE_DIR.parent / "app" / "google-services.json"
SUBCOLLECTIONS = ["categories", "wallets", "monthly_balances", "transactions"]


def decode_value(val: dict):
    if "stringValue" in val:
        return val["stringValue"]
    if "integerValue" in val:
        return int(val["integerValue"])
    if "doubleValue" in val:
        return float(val["doubleValue"])
    if "booleanValue" in val:
        return bool(val["booleanValue"])
    if "nullValue" in val:
        return None
    if "timestampValue" in val:
        return val["timestampValue"]
    if "mapValue" in val:
        return {k: decode_value(v) for k, v in val["mapValue"].get("fields", {}).items()}
    if "arrayValue" in val:
        return [decode_value(v) for v in val["arrayValue"].get("values", [])]
    return val


def fetch_collection(project_id: str, path: str) -> dict:
    """Lấy toàn bộ document (hỗ trợ phân trang nextPageToken)."""
    result = {}
    page_token = None
    while True:
        url = (
            f"https://firestore.googleapis.com/v1/projects/{project_id}"
            f"/databases/(default)/documents/{path}?pageSize=300"
        )
        if page_token:
            url += f"&pageToken={page_token}"
        with urllib.request.urlopen(url, timeout=20) as resp:
            data = json.loads(resp.read().decode("utf-8"))
        for doc in data.get("documents", []):
            doc_id = doc["name"].split("/")[-1]
            fields = {k: decode_value(v) for k, v in doc.get("fields", {}).items()}
            result[doc_id] = fields
        page_token = data.get("nextPageToken")
        if not page_token:
            break
    return result


def main():
    gs = json.loads(GOOGLE_SERVICES.read_text(encoding="utf-8"))
    project_id = gs["project_info"]["project_id"]

    users = fetch_collection(project_id, "users")
    full_export = {
        "project_id": project_id,
        "exported_at": datetime.now().isoformat(timespec="seconds"),
        "collections": {
            "users": {}
        },
    }

    flat_transactions = []

    for uid, profile in users.items():
        user_entry = dict(profile)
        sub_map = {}
        for sub in SUBCOLLECTIONS:
            sub_docs = fetch_collection(project_id, f"users/{uid}/{sub}")
            sub_map[sub] = sub_docs
            if sub == "transactions":
                for tx_id, tx in sub_docs.items():
                    ts = tx.get("transactionDate")
                    date_str = (
                        datetime.fromtimestamp(ts / 1000).strftime("%Y-%m-%d %H:%M")
                        if isinstance(ts, (int, float))
                        else ""
                    )
                    flat_transactions.append(
                        {
                            "uid": uid,
                            "username": profile.get("username", ""),
                            "transactionId": tx_id,
                            "date": date_str,
                            "type": tx.get("type", ""),
                            "categoryName": tx.get("categoryName", ""),
                            "amount": tx.get("amount", 0),
                            "walletName": tx.get("walletName", ""),
                            "note": tx.get("note", ""),
                        }
                    )
        user_entry["_subcollections"] = sub_map
        full_export["collections"]["users"][uid] = user_entry

    # 1. Ghi file JSON tổng hợp đầy đủ 5 collection
    full_json_path = BASE_DIR / "cashie_firestore_full.json"
    full_json_path.write_text(
        json.dumps(full_export, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )

    # 2. Ghi file CSV giao dịch (UTF-8 BOM để mở Excel không lỗi dấu tiếng Việt)
    flat_transactions.sort(key=lambda x: x["date"], reverse=True)
    csv_path = BASE_DIR / "cashie_transactions.csv"
    with csv_path.open("w", encoding="utf-8-sig", newline="") as f:
        writer = csv.DictWriter(
            f,
            fieldnames=[
                "uid",
                "username",
                "transactionId",
                "date",
                "type",
                "categoryName",
                "amount",
                "walletName",
                "note",
            ],
        )
        writer.writeheader()
        writer.writerows(flat_transactions)

    print(f"Project: {project_id}")
    print(f"Users exported: {len(users)}")
    for uid, u in full_export["collections"]["users"].items():
        subs = u["_subcollections"]
        print(
            f"  UID={uid} ({u.get('username')}): "
            + ", ".join(f"{k}={len(v)}" for k, v in subs.items())
        )
    print(f"Saved JSON: {full_json_path}")
    print(f"Saved CSV : {csv_path} ({len(flat_transactions)} rows)")


if __name__ == "__main__":
    main()
