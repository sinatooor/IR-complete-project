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
{"book_id":1234,"title":"The Girl with the Dragon Tattoo","average_rating":4.1,"tags":["thriller","mystery","crime"]}
```

This format is compatible with the [Elasticsearch Bulk API](https://www.elastic.co/guide/en/elasticsearch/reference/current/docs-bulk.html).