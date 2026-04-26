# IR Complete Project

Information Retrieval course project — a book search engine over the
[UCSD Goodreads dataset](https://cseweb.ucsd.edu/~jmcauley/datasets/goodreads.html).
Three previously-separate repos consolidated here via `git subtree`, with full
history preserved.

| Folder | Role | Stack |
|---|---|---|
| [`frontend/`](frontend) | User-facing search UI | React + TypeScript + Vite + React Query + Tailwind / shadcn |
| [`Book-search-backend/`](Book-search-backend) | REST API in front of Elasticsearch | Java 17 + Spring Boot 3.3 + elasticsearch-java client |
| [`data-set/`](data-set) | Offline ETL: raw `.json.gz` → Elasticsearch-ready NDJSON | Java + Jackson |

---

## Architecture

```mermaid
flowchart LR
    subgraph offline[Offline ETL]
        raw["Goodreads .json.gz<br/>(UCSD dataset)"]
        transformer["data-set<br/>GoodreadsTransformer.java"]
        ndjson["books.ndjson<br/>(bulk index format)"]
        raw --> transformer --> ndjson
    end

    subgraph runtime[Runtime]
        user(("User<br/>browser"))
        fe["frontend<br/>React + Vite<br/>:5173"]
        be["Book-search-backend<br/>Spring Boot<br/>:8080"]
        es[("Elasticsearch<br/>:9200<br/>index: books")]

        user -->|HTTP| fe
        fe -->|/api proxy| be
        be -->|REST<br/>elasticsearch-java| es
    end

    ndjson -.->|"_bulk index<br/>(one-time load)"| es
```

The three pieces only meet at two seams:

1. **Disk → ES.** The `data-set` ETL runs once to flatten `.json.gz` records
   into one JSON object per line, then those are pushed to Elasticsearch via
   the Bulk API.
2. **Browser → ES.** Every browser interaction goes through the Spring Boot
   REST layer, which translates HTTP into Elasticsearch DSL.

---

## Running it locally

You need three things up at the same time:

```bash
# 1. Elasticsearch (any 8.x / 9.x) on :9200, with the `books` index populated
#    Easiest: docker run -p 9200:9200 -e discovery.type=single-node \
#             -e xpack.security.enabled=false elasticsearch:9.0.0
#    Then bulk-index the NDJSON produced by data-set/.

# 2. Backend
cd Book-search-backend
./mvnw spring-boot:run                # serves on :8080

# 3. Frontend
cd frontend
npm install
npm run dev                            # serves on :5173, proxies /api -> :8080
```

Open <http://localhost:5173>.

---

## API surface

All under `/api/books`. Frontend wraps every one in
[`frontend/src/lib/api.ts`](frontend/src/lib/api.ts).

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/books/{id}` | Look up by document id |
| DELETE | `/api/books/{id}` | Remove a book |
| GET | `/api/books/search/match/book-name?name=` | Full-text match on title |
| GET | `/api/books/search/term/book-name?name=` | Exact term on title |
| GET | `/api/books/search/wildcard/book-name?query=` | Wildcard on title |
| GET | `/api/books/search/match/author-name?name=` | Match on author |
| GET | `/api/books/search/term/author-name?name=` | Exact term on author |
| GET | `/api/books/search/wildcard/author-name?query=` | Wildcard on author |
| POST | `/api/books/search/match/any-text-fields` | Multi-field match |
| POST | `/api/books/search/term/any-text-fields` | Multi-field term |
| POST | `/api/books/search/wildcard/any-text-fields` | Multi-field wildcard |

The 3 `/any-text-fields` endpoints take a JSON body whose keys are the field
names (`book_name`, `author_name`, `genre`, `description`, `reviews`, …) and
combine them with a boolean `must`.

---

## Ranking formula

Synthesizing the team chat from 2026-04-26 (BM25 + More Like This +
function_score on rating, with Bayesian smoothing for sparse-rating books):

For a candidate document `d`, query `q`, and the user's read history split into
liked books `U⁺` and disliked books `U⁻`, the final score is:

```
                                           ┌──── personalization ────┐
score(d, q, U) = α · BM25(d, q | F) + β · MLT(d, U⁺) − γ · MLT(d, U⁻) + δ · BayesAvg(d)
                 └── relevance ──┘                                      └─ quality prior ─┘
```

with

```
                v(d) · R(d)  +  m · C
BayesAvg(d) =  ───────────────────────
                    v(d) + m
```

| Symbol | Meaning | Source field |
|---|---|---|
| `F` | Searched fields, weighted | `book_name^3, description^1.5, author_name^2, genre, reviews` |
| `BM25(d, q \| F)` | Elasticsearch's default text relevance over `F` | computed by ES |
| `MLT(d, U±)` | "More Like This" score against liked / disliked sets | ES `more_like_this` query, `like` ⇐ U⁺, `unlike` ⇐ U⁻ |
| `R(d)` | Average rating | `overall_rating` |
| `v(d)` | Number of ratings | `total_num_rating` |
| `C` | Global mean rating across the index | precomputed once at index time |
| `m` | Smoothing constant (≈ 25th-percentile of `v` across the corpus) | tunable |

**Suggested weights** to start: `α = 1.0, β = 2.0, γ = 2.0, δ = 0.5`. Tune
empirically — they're knobs, not laws.

### Why these pieces

- **BM25** handles the basic "did the user's words appear in the book?" — ES
  gives it for free.
- **More Like This** uses the liked/disliked set as a content profile. ES's
  `like`/`unlike` fields handle the dual signal natively, so we don't need a
  separate recommender model.
- **Bayesian average** addresses Nora's concern: a book with one 5★ rating
  shouldn't beat one with a thousand 4.6★ ratings. The prior `C` pulls
  low-`v(d)` books toward the global mean; high-`v(d)` books are essentially
  unaffected.
- **`function_score` wrapper** is what ties it all together server-side: BM25
  is the base score, MLT is added via `boost_mode: sum`, and `BayesAvg` is
  injected as a `field_value_factor` (or a precomputed `bayes_avg` field for
  speed).

### Pseudocode (Elasticsearch query DSL, sketch)

```jsonc
{
  "query": {
    "function_score": {
      "query": {
        "bool": {
          "should": [
            { "multi_match": { "query": "<q>", "fields": ["book_name^3", "description^1.5", "author_name^2", "genre", "reviews"] } },
            { "more_like_this": {
                "fields": ["book_name", "description", "author_name", "genre"],
                "like":   [ /* {_index, _id} for each book in U+ */ ],
                "unlike": [ /* {_index, _id} for each book in U-  */ ],
                "min_term_freq": 1, "min_doc_freq": 2, "boost": 2.0
            } }
          ]
        }
      },
      "functions": [
        { "field_value_factor": { "field": "bayes_avg", "factor": 0.5, "missing": 0 } }
      ],
      "score_mode": "sum",
      "boost_mode": "sum"
    }
  }
}
```

`bayes_avg` is computed once per indexed doc:
`bayes_avg = (v · R + m · C) / (v + m)`.

If we don't want to precompute, ES `script_score` can do it inline using
`doc['total_num_rating'].value` and `doc['overall_rating'].value`, with `m`
and `C` as script params — at the cost of a per-query computation.

---

## Repo history

This repo was created by consolidating three previously-separate gits:

- `frontend/` was at `github.com:sinatooor/information-retrieval-project`
- `Book-search-backend/` was at `gits-15.sys.kth.se:azee/Book-search-backend`
- `data-set/` was at `gits-15.sys.kth.se:malmus/book-search-engine-data`

All three histories were merged in via `git subtree add` (no squash), so
`git log` here contains every commit from every original repo.
