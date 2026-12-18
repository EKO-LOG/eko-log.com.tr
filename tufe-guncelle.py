#!/usr/bin/env python3
"""data/tufe-veri.json üretir: ülke bazlı aylık TÜFE endeksi (BIS WS_LONG_CPI).
Pariteler sayfası bu dosyayı bulursa reel grafikler için önce onu kullanır (45 günden eskiyse canlı BIS'e döner).
Çalıştırma:  python3 tufe-guncelle.py   (data/ klasörü yoksa oluşturur)
GitHub Actions ile günlük/haftalık çalıştırıp data/ içine commit edebilirsin."""
import csv, io, json, os, time, urllib.request
from datetime import datetime, timezone

ULKE = ["US","XM","GB","TR","JP","CH","CN","CA","AU","NZ","SE","NO","DK","PL","CZ","HU","RO","IS",
        "BR","MX","ZA","IN","KR","SG","HK","IL","ID","MY","PH","TH"]
BASE = "https://stats.bis.org/api/v1/data/WS_LONG_CPI/"
SORGU = "?startPeriod=2020-12&format=csv"

def getir(url):
    rq = urllib.request.Request(url, headers={"User-Agent": "eko-log-tufe/1.0"})
    with urllib.request.urlopen(rq, timeout=30) as r:
        return r.read().decode("utf-8")

def ayristir(metin):
    satirlar = list(csv.DictReader(io.StringIO(metin)))
    birimler = {}
    for s in satirlar:
        try:
            v = float(s["OBS_VALUE"])
        except (KeyError, ValueError):
            continue
        t = s.get("TIME_PERIOD", "")
        if len(t) == 7 and v > 0:
            birimler.setdefault(s.get("UNIT_MEASURE", "x"), {})[t] = v
    if not birimler:
        raise ValueError("bos")
    if "771" in birimler:
        return birimler["771"]
    diger = [k for k in birimler if k != "628"]
    return birimler[diger[0] if diger else next(iter(birimler))]

def main():
    cpi = {}
    for cc in ULKE:
        for anahtar in ("M.%s.771" % cc, "M.%s." % cc):
            try:
                cpi[cc] = ayristir(getir(BASE + anahtar + SORGU))
                break
            except Exception as e:
                hata = e
        else:
            print("alınamadı:", cc, hata)
        time.sleep(0.4)
    os.makedirs("data", exist_ok=True)
    with open("data/tufe-veri.json", "w", encoding="utf-8") as f:
        json.dump({"updated": datetime.now(timezone.utc).isoformat(), "cpi": cpi}, f, ensure_ascii=False)
    print(len(cpi), "ülke yazıldı")

if __name__ == "__main__":
    main()
