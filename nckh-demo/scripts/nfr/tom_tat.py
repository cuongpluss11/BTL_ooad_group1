"""In kết quả của một lượt đo lên trang GitHub Actions (bảng tóm tắt và chú thích)."""
import json
import os
from pathlib import Path
import re
import sys

out = Path(sys.argv[1])
CHUNK = 1200  # GitHub cắt chú thích dài và chỉ hiện 10 chú thích mỗi loại


def annotate(kind, title, text):
    for i in range(0, min(len(text), CHUNK * 9), CHUNK):
        part = text[i:i + CHUNK].replace("%", "%25").replace("\r", "").replace("\n", "%0A")
        print(f"::{kind} title={title} {i // CHUNK + 1}::{part}")


result = out / "ket-qua.json"
if not result.exists():
    sys.exit("Không có ket-qua.json")
data = json.loads(result.read_text(encoding="utf-8"))
rows = data.pop("ket_qua")
annotate("notice", "Ket qua", "\n".join([json.dumps(data, ensure_ascii=False)] + [
    f"[{r['danh_gia']}] {r['ca']} | {r['ket_qua']} | {r['nguong']}" for r in rows]))

if data["buoc_loi"]:
    logs = []
    for path in sorted(out.glob("*.log")):
        lines = path.read_text(encoding="utf-8", errors="replace").splitlines()
        if path.name == "backend.log":
            lines = [line for line in lines if re.search(r" (ERROR|WARN) |Exception", line)]
        logs.append(f"--- {path.name}\n" + "\n".join(line[:300] for line in lines[-12:]))
    annotate("warning", "Log", "\n".join(logs))

with open(os.environ.get("GITHUB_STEP_SUMMARY", os.devnull), "a", encoding="utf-8") as summary:
    summary.write("| Đánh giá | Ca | Kết quả | Ngưỡng |\n| --- | --- | --- | --- |\n")
    summary.writelines(f"| {r['danh_gia']} | {r['ca']} | {r['ket_qua']} | {r['nguong']} |\n" for r in rows)
