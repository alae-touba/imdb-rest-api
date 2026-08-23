import json
import re
from pathlib import Path

import bs4
import requests

# NOTE: selectors target IMDb's pre-2022 page layout. IMDb has since redesigned its pages,
# so the selectors below likely need updating before these scripts can be reused.

URLS_FILE = Path(__file__).resolve().parent / "tv-shows-urls.json"
OUTPUT_FILE = Path(__file__).resolve().parent.parent / "src/main/resources/data/tv-shows.json"
HEADERS = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"}

with open(URLS_FILE) as f:
    shows_urls = json.load(f)

session = requests.Session()
session.headers.update(HEADERS)

shows_details = []

show_id = 1
for show in shows_urls:

    show_detail = {"id": show_id}
    show_id += 1

    res = session.get(show["url"], timeout=30)
    res.raise_for_status()
    html = bs4.BeautifulSoup(res.text, features="html.parser")

    title = html.select_one(
        "#title-overview-widget > div.vital > div.title_block > div > div.titleBar > div.title_wrapper > h1")
    show_detail["title"] = title.text.strip()

    summary = html.select_one("div.plot_summary > div.summary_text")
    show_detail["summary"] = summary.getText().strip()

    release_year = html.select(
        "div.title_bar_wrapper > div.titleBar > div.title_wrapper > div.subtext > a")[-1].text.strip()
    release_year = re.search(r"[0-9]{4}", release_year).group(0)
    print(f"[{show_id - 1}/250] {show_detail['title']} ({release_year})")
    show_detail["releaseYear"] = int(release_year)

    rating_value = html.select_one("div.ratingValue span[itemprop='ratingValue']")
    show_detail["ratingValue"] = float(rating_value.text.strip())

    rating_count = html.select_one("div.imdbRating > a > span.small ")
    rating_count = re.sub(",", "", rating_count.getText().strip())
    show_detail["ratingCount"] = int(rating_count)

    number_of_episodes = html.select_one(
        "div[class='button_panel navigation_panel'] > a > div.bp_content > div.bp_description > span.bp_sub_heading")
    number_of_episodes = re.sub(r" episodes", "", number_of_episodes.getText().strip())
    show_detail["episodes"] = int(number_of_episodes)

    # the last link is the release year, not a genre
    genres = html.select("div.titleBar > div.title_wrapper > div.subtext > a")
    if genres:
        genres.pop()
    show_detail["genres"] = [genre.getText().strip() for genre in genres]

    # the last link is the "See more" link; the stars block can be the 3rd or the 2nd child
    stars = html.select("div.plot_summary > div:nth-child(3) > a")
    if not stars:
        stars = html.select("div.plot_summary > div:nth-child(2) > a")
    if stars:
        stars.pop()
    show_detail["stars"] = [star.text.strip() for star in stars]

    creator = html.select_one("div.plot_summary > div.credit_summary_item > a").getText().strip()
    show_detail["creator"] = creator

    languages = html.select("#titleDetails > div:nth-child(5) > a")
    show_detail["languages"] = [language.text.strip() for language in languages]

    countries = html.select("#titleDetails > div:nth-child(4) > a")
    show_detail["countries"] = [country.text.strip() for country in countries]

    shows_details.append(show_detail)

    # save after every show so a crash doesn't lose the whole run
    with open(OUTPUT_FILE, "w") as data_file:
        data_file.write(json.dumps(shows_details))

print(f"saved {len(shows_details)} tv shows to {OUTPUT_FILE}")
