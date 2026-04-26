import { useState } from "react";
import { Trash2, Search } from "lucide-react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { api } from "@/lib/api";
import type {
  AnyTextSearchRequest,
  Book,
  SearchMode,
  SearchTarget,
} from "@/lib/types";
import { getReviews } from "@/lib/types";

const MODES: SearchMode[] = ["match", "term", "wildcard"];
const TARGETS: SearchTarget[] = ["book-name", "author-name", "any-text-fields"];

const TARGET_LABEL: Record<SearchTarget, string> = {
  "book-name": "Book name",
  "author-name": "Author name",
  "any-text-fields": "Any text fields",
};

function searchEndpoint(
  mode: SearchMode,
  target: SearchTarget,
  query: string,
  anyTextBody: AnyTextSearchRequest
): Promise<Book[]> {
  if (target === "book-name") {
    if (mode === "match") return api.searchMatchBookName(query);
    if (mode === "term") return api.searchTermBookName(query);
    return api.searchWildcardBookName(query);
  }
  if (target === "author-name") {
    if (mode === "match") return api.searchMatchAuthorName(query);
    if (mode === "term") return api.searchTermAuthorName(query);
    return api.searchWildcardAuthorName(query);
  }
  if (mode === "match") return api.searchMatchAnyText(anyTextBody);
  if (mode === "term") return api.searchTermAnyText(anyTextBody);
  return api.searchWildcardAnyText(anyTextBody);
}

const Index = () => {
  const queryClient = useQueryClient();
  const [mode, setMode] = useState<SearchMode>("match");
  const [target, setTarget] = useState<SearchTarget>("book-name");
  const [query, setQuery] = useState("");
  const [advanced, setAdvanced] = useState<AnyTextSearchRequest>({});
  const [results, setResults] = useState<Book[] | null>(null);

  const [lookupId, setLookupId] = useState("");
  const [lookupResult, setLookupResult] = useState<Book | null>(null);

  const search = useMutation({
    mutationFn: () => {
      const body: AnyTextSearchRequest =
        target === "any-text-fields"
          ? Object.keys(advanced).length
            ? advanced
            : { book_name: query, author_name: query }
          : {};
      return searchEndpoint(mode, target, query, body);
    },
    onSuccess: (data) => setResults(data),
  });

  const lookup = useMutation({
    mutationFn: (id: string) => api.getBook(id),
    onSuccess: (data) => setLookupResult(data),
    onError: () => setLookupResult(null),
  });

  const del = useMutation({
    mutationFn: (id: string) => api.deleteBook(id),
    onSuccess: (_, id) => {
      setResults((prev) => prev?.filter((b) => b.id !== id) ?? prev);
      if (lookupResult?.id === id) setLookupResult(null);
      queryClient.invalidateQueries();
    },
  });

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    search.mutate();
  };

  const handleLookup = (e: React.FormEvent) => {
    e.preventDefault();
    if (!lookupId.trim()) return;
    lookup.mutate(lookupId.trim());
  };

  const handleDelete = (id: string, name?: string) => {
    if (!window.confirm(`Delete "${name ?? id}"? This cannot be undone.`)) return;
    del.mutate(id);
  };

  return (
    <main className="min-h-screen bg-background text-foreground">
      <div className="mx-auto max-w-3xl px-6 py-12">
        <header className="mb-8">
          <h1 className="text-3xl font-semibold tracking-tight">Book Search</h1>
          <p className="mt-2 text-sm text-muted-foreground">
            Powered by the Spring Boot + Elasticsearch backend.
          </p>
        </header>

        <section className="mb-8 rounded-md border border-border p-4">
          <form onSubmit={handleSearch} className="space-y-3">
            <div className="flex flex-wrap gap-2">
              <select
                value={mode}
                onChange={(e) => setMode(e.target.value as SearchMode)}
                className="rounded-md border border-input bg-background px-3 py-2 text-sm"
              >
                {MODES.map((m) => (
                  <option key={m} value={m}>
                    {m}
                  </option>
                ))}
              </select>
              <select
                value={target}
                onChange={(e) => setTarget(e.target.value as SearchTarget)}
                className="rounded-md border border-input bg-background px-3 py-2 text-sm"
              >
                {TARGETS.map((t) => (
                  <option key={t} value={t}>
                    {TARGET_LABEL[t]}
                  </option>
                ))}
              </select>
              <input
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder={
                  target === "any-text-fields"
                    ? "Query (used for book_name + author_name)"
                    : `Search by ${TARGET_LABEL[target].toLowerCase()}`
                }
                className="flex-1 min-w-[200px] rounded-md border border-input bg-background px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-ring"
              />
              <button
                type="submit"
                disabled={search.isPending || (!query && target !== "any-text-fields")}
                className="inline-flex items-center gap-1 rounded-md bg-primary px-4 py-2 text-sm font-medium text-primary-foreground hover:opacity-90 disabled:opacity-50"
              >
                <Search size={14} />
                {search.isPending ? "Searching..." : "Search"}
              </button>
            </div>

            {target === "any-text-fields" && (
              <details className="rounded-md border border-border bg-muted/30 p-3">
                <summary className="cursor-pointer text-xs font-medium text-muted-foreground">
                  Advanced multi-field search (overrides query)
                </summary>
                <div className="mt-3 grid grid-cols-1 gap-2 sm:grid-cols-2">
                  {(
                    [
                      "book_name",
                      "author_name",
                      "genre",
                      "description",
                      "reviews",
                      "publish_date",
                    ] as const
                  ).map((f) => (
                    <input
                      key={f}
                      placeholder={f}
                      value={(advanced[f] as string | undefined) ?? ""}
                      onChange={(e) =>
                        setAdvanced((prev) => ({
                          ...prev,
                          [f]: e.target.value || undefined,
                        }))
                      }
                      className="rounded-md border border-input bg-background px-2 py-1.5 text-xs"
                    />
                  ))}
                </div>
              </details>
            )}
          </form>

          {search.isError && (
            <p className="mt-2 text-xs text-destructive">
              Search failed. Is the backend running on port 8080 and Elasticsearch on 9200?
            </p>
          )}
        </section>

        <section className="mb-8 rounded-md border border-border p-4">
          <form onSubmit={handleLookup} className="flex flex-wrap gap-2">
            <input
              value={lookupId}
              onChange={(e) => setLookupId(e.target.value)}
              placeholder="Get book by ID"
              className="flex-1 min-w-[200px] rounded-md border border-input bg-background px-3 py-2 text-sm"
            />
            <button
              type="submit"
              disabled={lookup.isPending || !lookupId.trim()}
              className="rounded-md border border-input bg-background px-4 py-2 text-sm hover:bg-accent disabled:opacity-50"
            >
              {lookup.isPending ? "Loading..." : "Get by ID"}
            </button>
          </form>
          {lookup.isError && (
            <p className="mt-2 text-xs text-destructive">
              Not found (or backend unreachable).
            </p>
          )}
          {lookupResult && (
            <div className="mt-3">
              <BookCard book={lookupResult} onDelete={handleDelete} />
            </div>
          )}
        </section>

        {results && (
          <section>
            <h2 className="mb-3 text-sm font-medium">
              Results ({results.length})
            </h2>
            {results.length === 0 ? (
              <p className="text-sm text-muted-foreground">
                No matches.
              </p>
            ) : (
              <ul className="space-y-3">
                {results.map((book) => (
                  <li key={book.id}>
                    <BookCard book={book} onDelete={handleDelete} />
                  </li>
                ))}
              </ul>
            )}
          </section>
        )}
      </div>
    </main>
  );
};

function BookCard({
  book,
  onDelete,
}: {
  book: Book;
  onDelete: (id: string, name?: string) => void;
}) {
  const reviews = getReviews(book);
  return (
    <div className="rounded-md border border-border p-4">
      <div className="flex items-baseline justify-between gap-3">
        <h3 className="font-medium">{book.book_name ?? "(no title)"}</h3>
        <div className="flex items-center gap-2">
          {typeof book.overall_rating === "number" && (
            <span className="text-xs text-muted-foreground">
              ★ {book.overall_rating.toFixed(2)}
            </span>
          )}
          <button
            type="button"
            onClick={() => onDelete(book.id, book.book_name)}
            className="text-muted-foreground hover:text-destructive"
            aria-label="Delete book"
            title="Delete"
          >
            <Trash2 size={14} />
          </button>
        </div>
      </div>
      <p className="text-xs text-muted-foreground">
        {book.author_name}
        {book.genre ? ` • ${book.genre}` : ""}
        {book.publish_date ? ` • ${book.publish_date}` : ""}
        {book.number_of_pages ? ` • ${book.number_of_pages} pages` : ""}
      </p>
      {book.description && (
        <p className="mt-2 text-sm">{book.description}</p>
      )}
      {reviews.length > 0 && (
        <details className="mt-2 text-xs text-muted-foreground">
          <summary className="cursor-pointer">
            {reviews.length} review{reviews.length === 1 ? "" : "s"}
          </summary>
          <ul className="mt-2 space-y-2">
            {reviews.slice(0, 3).map((r, i) => (
              <li key={i} className="line-clamp-3">
                {r}
              </li>
            ))}
          </ul>
        </details>
      )}
      <p className="mt-2 text-[10px] text-muted-foreground">id: {book.id}</p>
    </div>
  );
}

export default Index;
