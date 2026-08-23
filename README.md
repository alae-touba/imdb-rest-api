# Table of content

- [Table of content](#table-of-content)
- [About](#about)
- [Data form](#data-form)
- [Api Features](#api-features)
    - [1. selecting fields](#1-selecting-fields)
    - [2. pagination](#2-pagination)
    - [3. sorting](#3-sorting)
    - [=> combine them all](#-combine-them-all)
- [Api Endpoints](#api-endpoints)
- [Choosing The Media Type](#choosing-the-media-type)
    - [method1 of choosing the media type:](#method1-of-choosing-the-media-type)
    - [method2 of choosing the media type:](#method2-of-choosing-the-media-type)
- [Handling Exceptions](#handling-exceptions)
    - [example1](#example1)
    - [example2](#example2)
    - [example3](#example3)
    - [example4](#example4)
- [Use it locally](#use-it-locally)

# About

This is a read-only RESTful api for the top 250 movies & top 250 tv shows of all time.\
The data is extracted from [IMDb.com](https://www.imdb.com/) using python and its libraries BeautifulSoup and requests.
The api is written in java using spring(boot/rest) framework.

![top movies](images/top-movies.png)

![top tv shows](images/top-tvshows.png)

example of a GET request:
![GET request](images/test.png)

The data is a snapshot extracted in 2020: it ships inside the app (in `src/main/resources/data`)
and is loaded into memory at startup. The python scripts that produced it live in `dev-data`.

# Data form

data form:

```
Movie:
    id          :int
    title       :string
    summary     :string
    releaseYear :int
    ratingValue :float
    ratingCount :int
    genres      :[string]
    stars       :[string]
    runtime     :int (minutes)
    director    :string
    languages   :[string]
```

```
Tv Show:
    id          :int
    title       :string
    summary     :string
    releaseYear :int
    ratingValue :float
    ratingCount :int
    episodes    :int
    genres      :[string]
    stars       :[string]
    creator     :string
    languages   :[string]
    countries   :[string]
    runtime     :int (minutes)
```


# Api Features

### 1. selecting fields

we can specify the fields to be returned from the server in the response using the _fields_ query param.
unknown field names are silently ignored.

**syntax** : ?fields=field1,field2,field3...\
**example** : GET http://localhost:8080/api/movies?fields=title,summary,genres

![selecting fields](images/1.png)

### 2. pagination

This api returns 250 results for both resources (250 movies & 250 tv shows).\
This is quite a lot to return, so we paginate the result to make sure the results are easier to handle.
we make use of 2 query params: page & limit. both must be positive integers.

<pre>
	page: page number (starts at 1)
	limit: number of results per page
</pre>

a page beyond the last one returns an empty list.

**syntax**: page=[page-number]&limit=[limit-value]\
**example**: GET http://localhost:8080/api/shows?page=2&limit=4&fields=id,title,ratingValue
![pagination](images/2.png)

### 3. sorting

we can sort the returned results based on multiple fields(only desc).

sortable fields for movies: `id, title, summary, releaseYear, ratingValue, ratingCount, runtime, director`\
sortable fields for tv shows: the same as movies, plus `episodes` and `creator` (no `director`)

using a field that is not sortable returns a `400` error listing the allowed fields.

**syntax**: ?sort=field1,field2\
**example**: _GET http://localhost:8080/api/movies?sort=releaseYear,ratingValue&fields=title,releaseYear,ratingValue_

![sorting](images/3.png)

### => combine them all

**example**: _GET http://localhost:8080/api/shows?sort=releaseYear,ratingValue,episodes&fields=title,releaseYear,ratingValue,episodes&page=3&limit=3_

![combined features](images/4.png)


# Api Endpoints

the api is read-only:

```
GET     /api/movies
GET     /api/movies/:id
```

```
GET     /api/shows
GET     /api/shows/:id
```


# Choosing The Media Type

we can choose the media type(format) of the response. It can be JSON or XML.

### method1 of choosing the media type:

using a query param named mediaType (by default its json)\
**syntax**: _?mediaType=[xml|json]_\
**example**: _GET http://localhost:8080/api/movies?mediaType=xml_

![xml via query param](images/5.png)

### method2 of choosing the media type:

setting the _accept_ param in the headers to be "application/json" or "application/xml"

![xml via accept header](images/6.png)


# Handling Exceptions

I handle many exceptions that may occur when a client is trying to consume the api.\
The response is a custom class named ResponseError that gets converted to JSON(or XML) when returned:

```
{
    "statusCode": 404,
    "errors": { ... },
    "timestamp": "..."
}
```

#### example1

| **exception**     | **cause**                                  |
| ----------------- | ------------------------------------------ |
| NotFoundException | request to a resource that does not exist. |

GET http://localhost:8080/api/movies/99999999 ![not found](images/7.png)

#### example2

| **exception**                | **cause**                                |
| ---------------------------- | ---------------------------------------- |
| ConstraintViolationException | a constraint violation for request param |

for example, the _**movieId**_ path variable must be a positive integer,
and the client is providing a negative one:

GET http://localhost:8080/api/movies/-1
![constraint violation](images/9.png)

the same applies to the _page_ and _limit_ query params.

#### example3

| **exception**                          | **cause**                                      |
| -------------------------------------- | ---------------------------------------------- |
| HttpRequestMethodNotSupportedException | request to a not supported/allowed HTTP method |

COPY http://localhost:8080/api/movies ![method not supported](images/10.png)

#### example4

| **exception**                       | **cause**                                                                                   |
| ----------------------------------- | ------------------------------------------------------------------------------------------- |
| MethodArgumentTypeMismatchException | request with a bad type for a request param (for ex _**movieId**_ is expected to be an int) |

GET http://localhost:8080/api/movies/not_an_int
![type mismatch](images/11.png)


# Use it locally

* Make sure you have Java 17+ installed (along with the JAVA_HOME env variable)
* Download the project as a zip file
* Unzip it
* Open the terminal & run

    ```
    ./mvnw spring-boot:run
    ```

  (the maven wrapper downloads everything needed, no local maven install required)
* Head to http://localhost:8080/api/movies?mediaType=json

## Regenerating the data

the python scripts used to scrape IMDb live in `dev-data`. They were written against the IMDb page
layout of 2020, which has since been redesigned, so they likely need updated selectors before reuse:

```
cd dev-data
python scrape-movies-urls.py && python scrape-movies-details.py
python scrape-tv-shows-urls.py && python scrape-tv-shows-details.py
```

they require `requests` and `beautifulsoup4` (`pip install requests beautifulsoup4`).
the details scripts write directly into `src/main/resources/data/`.
