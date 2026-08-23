import json
from pathlib import Path

import bs4
import requests

# NOTE: selectors target IMDb's pre-2022 page layout. IMDb has since redesigned its pages,
# so the selectors below likely need updating before these scripts can be reused.

URL = "https://www.imdb.com/chart/toptv/?ref_=nv_tvv_250"
HEADERS = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"}

OUTPUT_FILE = Path(__file__).resolve().parent / "tv-shows-urls.json"

session = requests.Session()
session.headers.update(HEADERS)

res = session.get(URL, timeout=30)
res.raise_for_status()
html = bs4.BeautifulSoup(res.text, features="html.parser")

shows_links = html.select(
    "#main > div > span > div > div > div.lister > table > tbody > tr > td.titleColumn > a")

urls = [{"url": "https://www.imdb.com" + link.get("href")} for link in shows_links]

with open(OUTPUT_FILE, "w") as data_file:
    data_file.write(json.dumps(urls))

print(f"saved {len(urls)} tv show urls to {OUTPUT_FILE}")
