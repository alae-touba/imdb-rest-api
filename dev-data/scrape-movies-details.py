import json
import re
from pathlib import Path

import bs4
import requests

# NOTE: selectors target IMDb's pre-2022 page layout. IMDb has since redesigned its pages,
# so the selectors below likely need updating before these scripts can be reused.

URLS_FILE = Path(__file__).resolve().parent / "movies-urls.json"
OUTPUT_FILE = Path(__file__).resolve().parent.parent / "src/main/resources/data/movies.json"
HEADERS = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"}

with open(URLS_FILE) as f:
    movies_urls = json.load(f)

session = requests.Session()
session.headers.update(HEADERS)

movies_details = []

movie_id = 1
for movie in movies_urls:

    movie_detail = {"id": movie_id}
    movie_id += 1

    res = session.get(movie["url"], timeout=30)
    res.raise_for_status()
    html = bs4.BeautifulSoup(res.text, features="html.parser")

    title = html.select("div.title_wrapper > h1")[0].getText().strip()
    title = re.sub(r"\([0-9]{4}\)", "", title)
    movie_detail["title"] = title.strip()

    summary = html.select("div.plot_summary > div.summary_text")
    movie_detail["summary"] = summary[0].getText().strip()

    release_year = html.select("#titleYear > a")[0].getText()
    print(f"[{movie_id - 1}/250] {movie_detail['title']} ({release_year})")
    movie_detail["releaseYear"] = int(release_year)

    rating_value = html.select(
        "#title-overview-widget > div.vital > div.title_block > div > div.ratings_wrapper > div.imdbRating > div.ratingValue > strong > span")
    movie_detail["ratingValue"] = float(rating_value[0].getText().strip())

    rating_count = html.select(
        "#title-overview-widget > div.vital > div.title_block > div > div.ratings_wrapper > div.imdbRating > a > span")
    rating_count = re.sub(",", "", rating_count[0].getText().strip())
    movie_detail["ratingCount"] = int(rating_count)

    # the last link is the release year, not a genre
    genres = html.select(
        "#title-overview-widget > div.vital > div.title_block > div > div.titleBar > div.title_wrapper > div  a")
    if genres:
        genres.pop()
    movie_detail["genres"] = [genre.getText().strip() for genre in genres]

    # the last link is the "See more" link
    stars = html.select("div.plot_summary_wrapper > div.plot_summary > div:nth-child(4) a")
    if stars:
        stars.pop()
    movie_detail["stars"] = [star.getText().strip() for star in stars]

    try:
        runtime = html.select("#titleDetails > div > time")[0].getText().strip()
        runtime = re.sub(r"[a-zA-Z]", "", runtime).strip()
        movie_detail["runtime"] = int(runtime)
    except (IndexError, ValueError):
        movie_detail["runtime"] = -1

    director = html.select(
        "div.plot_summary_wrapper > div.plot_summary > div:nth-child(2) > a")[0].getText().strip()
    movie_detail["director"] = director

    languages = html.select("#titleDetails > div:nth-child(5) a")
    languages = [language.getText().strip() for language in languages]
    movie_detail["languages"] = [] if languages == ["See more"] else languages

    movies_details.append(movie_detail)

    # save after every movie so a crash doesn't lose the whole run
    with open(OUTPUT_FILE, "w") as data_file:
        data_file.write(json.dumps(movies_details))

print(f"saved {len(movies_details)} movies to {OUTPUT_FILE}")
