# Goodreads → NDJSON Transformer

Transforms raw Goodreads dataset files (`.json.gz`) into NDJSON format ready for Elasticsearch bulk indexing. Each output line is a flat JSON document containing curated book metadata. The below commands are for Mac and might need to be adjusted for Windows/Linux.

---

## Project Structure
book-search-engine-data/
├── GoodreadsTransformer.java
├── lib/                    # Jackson dependencies (not committed)
├── data/
│   ├── input/              # Raw .json.gz dataset file
│   └── output/             # Generated .ndjson file
├── .gitignore
└── README.md

---

## Setup

### 1. Download the dataset

Go to the [UCSD Book Graph](https://cseweb.ucsd.edu/~jmcauley/datasets/goodreads.html) and download your desired genre file, for example: goodreads_books_mystery_thriller_crime.json.gz

Place it in `data/input/`.

### 2. Download Jackson dependencies

```bash
mkdir -p lib

curl -L -o lib/jackson-core.jar \
  https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-core/2.17.3/jackson-core-2.17.3.jar

curl -L -o lib/jackson-annotations.jar \
  https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.17.3/jackson-annotations-2.17.3.jar

curl -L -o lib/jackson-databind.jar \
  https://repo1.maven.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.17.3/jackson-databind-2.17.3.jar
```

---

## Usage

### 1. Compile

```bash
javac -cp "lib/*" GoodreadsTransformer.java
```

### 2. Run

```bash
java -cp ".:lib/*" GoodreadsTransformer
```

The output will be written to: data/output/goodreads_books_mystery_thriller_crime.ndjson

---

## 3. Output Format

Each line in the output file is a standalone JSON document, for example:

```json
{"book_id":6066814,
"title":"Crowner Royal (Crowner John Mystery, #13)",
"isbn":"184737297X",
"isbn13":"9781847372970",
"asin":"",
"kindle_asin":"B007YLTG5I",
"average_rating":3.93,
"ratings_count":186,
"text_reviews_count":15,
"num_pages":400,
"publication_year":2009,
"publication_month":4,
"publication_day":6,
"publisher":"Simon & Schuster UK",
"format":"Hardcover",
"country_code":"US",
"language_code":"",
"is_ebook":false,
"description":"London, 1196. At the command of Richard the Lionheart, Sir John de Wolfe has left his beloved West Country for the Palace of Westminster, where he has been appointed Coroner of the Verge. But with the king overseas, embroiled in a costly war against King Philip of France, Sir John is dismayed to discover that the English court is a hotbed of greed, corruption and petty in-fighting.The murder of one of the palace clerks, stabbed in broad daylight and thrown into the River Thames, leads John to suspect that there's a conspiracy underway to overthrow King Richard. And with the visit of the dowager Queen Eleanor fast approaching, the new Coroner must risk his life to prove his suspicions are right, root out the traitors within and prevent a national catastrophe.",
"image_url":"https://images.gr-assets.com/books/1328724803m/6066814.jpg",
"authors":["Bernard Knight"],
"tags":["to-read","historical-fiction","mystery","historical-mystery","medieval","historical","crime","series","ebook","fiction","crowner-john","default","books","owned","mystery-thrillers","c","library","wish-list","england","medieval-england","mystery-historical","audiobook","recs-not-interested","available","public-library","boulder","fiction-historical","fiction-crime","downloadable-audio","detectives","need-to-obtain","read-2017","r-f","hist-myst","currently-reading","historic","e-reader-suspense","historical-murder-mystery","historic-fiction","crowner-john-mystery","mideaval-mystery","crime-historical","on-my-shelf","need-to-buy","zenigma-crowner-john","warehouse-sinc","a-missing-piece","library-audiobooks","physical-currently-owned","no-loan","tbr-busting-2015","spring-2015","plantagenet-1154-1485","medieval5c-16c","forensics","zscribd","tbr-2014","pub-simon-schuster","pc-400-499","e-book","c-green","author-k","murder-mystery","knight-b","british","tbr-busting-2014","fraudio","under-500-ratings","winter-20142015","published-2009","historcal-mysteries","in-library","tbr","one-click-dig","dropped","e-library","library-book","read-prior-to-2014","historical-crime-fiction","historical-who-dunnit","lcpl-eaudio","pinossa","b-cher-2012","purchasesaug2013","histmyst","books-i-own","historical-novels","should-read","mystery-historical-all","peter","books-to-get-list","knight-bernard","mp3","needed-mysteries","historical-hoodunits","detective-crowner-john","books-in-english","to","need","1100s-ad"],
"series":["169353"],
"similar_books":["439108","522621","116770","1275927","6202655","8409638","386777","11284834","1041348"]}

```

This format is compatible with the [Elasticsearch Bulk API](https://www.elastic.co/guide/en/elasticsearch/reference/current/docs-bulk.html).