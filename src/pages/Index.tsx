import { useEffect, useMemo, useState } from "react";
import { Combobox, Transition } from "@headlessui/react";
import { ThumbsUp, ThumbsDown, X } from "lucide-react";
import {
  ALL_BOOKS,
  recommend,
  type Book,
  type ReadEntry,
  type Recommendation,
  type Sentiment,
} from "@/lib/mockBooks";

const STORAGE_KEY = "book-recommender:read";

const Index = () => {
  const [readEntries, setReadEntries] = useState<ReadEntry[]>([]);
  const [hydrated, setHydrated] = useState(false);
  const [selected, setSelected] = useState<Book | null>(null);
  const [bookQuery, setBookQuery] = useState("");
  const [recQuery, setRecQuery] = useState("");
  const [results, setResults] = useState<Recommendation[] | null>(null);

  // Load from localStorage on mount
  useEffect(() => {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw) as ReadEntry[];
        if (Array.isArray(parsed)) setReadEntries(parsed);
      }
    } catch {
      // ignore
    }
    setHydrated(true);
  }, []);

  // Persist when changed (after hydration)
  useEffect(() => {
    if (!hydrated) return;
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(readEntries));
    } catch {
      // ignore
    }
  }, [readEntries, hydrated]);

  const readBooks = useMemo(
    () =>
      readEntries
        .map((e) => {
          const book = ALL_BOOKS.find((b) => b.id === e.bookId);
          return book ? { book, sentiment: e.sentiment } : null;
        })
        .filter((x): x is { book: Book; sentiment: Sentiment | null } => !!x),
    [readEntries]
  );

  const filteredBooks = useMemo(() => {
    const q = bookQuery.toLowerCase();
    const readIds = new Set(readEntries.map((e) => e.bookId));
    return ALL_BOOKS.filter(
      (b) =>
        !readIds.has(b.id) &&
        (q === "" ||
          b.title.toLowerCase().includes(q) ||
          b.author.toLowerCase().includes(q))
    );
  }, [bookQuery, readEntries]);

  const addBook = (book: Book | null) => {
    if (!book) return;
    setReadEntries((entries) => [...entries, { bookId: book.id, sentiment: null }]);
    setSelected(null);
    setBookQuery("");
  };

  const removeBook = (id: string) =>
    setReadEntries((entries) => entries.filter((e) => e.bookId !== id));

  const setSentiment = (id: string, next: Sentiment) =>
    setReadEntries((entries) =>
      entries.map((e) =>
        e.bookId === id
          ? { ...e, sentiment: e.sentiment === next ? null : next }
          : e
      )
    );

  const handleRecommend = (e: React.FormEvent) => {
    e.preventDefault();
    setResults(recommend(recQuery, readEntries));
  };

  return (
    <main className="min-h-screen bg-background text-foreground">
      <div className="mx-auto max-w-2xl px-6 py-16">
        <header className="mb-10">
          <h1 className="text-3xl font-semibold tracking-tight">
            Book Recommender
          </h1>
          <p className="mt-2 text-sm text-muted-foreground">
            Tell us what you've read, then ask for something new.
          </p>
        </header>

        <section className="mb-10">
          <label className="mb-2 block text-sm font-medium">
            Books you've read
          </label>

          <Combobox value={selected} onChange={addBook}>
            <div className="relative">
              <Combobox.Input
                className="w-full rounded-md border border-input bg-background px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-ring"
                placeholder="Search a book to add..."
                displayValue={(b: Book | null) => b?.title ?? ""}
                onChange={(e) => setBookQuery(e.target.value)}
              />
              <Transition
                leave="transition ease-in duration-100"
                leaveFrom="opacity-100"
                leaveTo="opacity-0"
                afterLeave={() => setBookQuery("")}
              >
                <Combobox.Options className="absolute z-10 mt-1 max-h-60 w-full overflow-auto rounded-md border border-border bg-popover py-1 text-sm shadow-md">
                  {filteredBooks.length === 0 ? (
                    <div className="px-3 py-2 text-muted-foreground">
                      No books found.
                    </div>
                  ) : (
                    filteredBooks.map((book) => (
                      <Combobox.Option
                        key={book.id}
                        value={book}
                        className={({ active }) =>
                          `cursor-pointer px-3 py-2 ${
                            active
                              ? "bg-accent text-accent-foreground"
                              : "text-popover-foreground"
                          }`
                        }
                      >
                        <span className="font-medium">{book.title}</span>
                        <span className="text-muted-foreground">
                          {" "}
                          — {book.author}
                        </span>
                      </Combobox.Option>
                    ))
                  )}
                </Combobox.Options>
              </Transition>
            </div>
          </Combobox>

          {readBooks.length > 0 && (
            <ul className="mt-3 flex flex-wrap gap-2">
              {readBooks.map(({ book, sentiment }) => (
                <li
                  key={book.id}
                  className="flex items-center gap-2 rounded-full border border-border bg-secondary px-3 py-1 text-xs text-secondary-foreground"
                >
                  <span>{book.title}</span>
                  <button
                    type="button"
                    onClick={() => setSentiment(book.id, "liked")}
                    className={`transition-colors ${
                      sentiment === "liked"
                        ? "text-foreground"
                        : "text-muted-foreground hover:text-foreground"
                    }`}
                    aria-label={`Like ${book.title}`}
                    aria-pressed={sentiment === "liked"}
                  >
                    <ThumbsUp size={12} />
                  </button>
                  <button
                    type="button"
                    onClick={() => setSentiment(book.id, "disliked")}
                    className={`transition-colors ${
                      sentiment === "disliked"
                        ? "text-foreground"
                        : "text-muted-foreground hover:text-foreground"
                    }`}
                    aria-label={`Dislike ${book.title}`}
                    aria-pressed={sentiment === "disliked"}
                  >
                    <ThumbsDown size={12} />
                  </button>
                  <button
                    type="button"
                    onClick={() => removeBook(book.id)}
                    className="text-muted-foreground hover:text-foreground"
                    aria-label={`Remove ${book.title}`}
                  >
                    <X size={12} />
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className="mb-10">
          <form onSubmit={handleRecommend}>
            <label htmlFor="query" className="mb-2 block text-sm font-medium">
              What do you feel like reading?
            </label>
            <div className="flex gap-2">
              <input
                id="query"
                value={recQuery}
                onChange={(e) => setRecQuery(e.target.value)}
                placeholder="e.g. romance, adventure, dragons and trolls"
                className="flex-1 rounded-md border border-input bg-background px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-ring"
              />
              <button
                type="submit"
                className="rounded-md bg-primary px-4 py-2 text-sm font-medium text-primary-foreground hover:opacity-90"
              >
                Recommend
              </button>
            </div>
          </form>
        </section>

        {results && (
          <section>
            <h2 className="mb-3 text-sm font-medium">Recommendations</h2>
            {results.length === 0 ? (
              <p className="text-sm text-muted-foreground">
                No matches. Try a different query.
              </p>
            ) : (
              <ul className="space-y-3">
                {results.map(({ book, why }) => (
                  <li
                    key={book.id}
                    className="rounded-md border border-border p-4"
                  >
                    <div className="flex items-baseline justify-between gap-3">
                      <h3 className="font-medium">{book.title}</h3>
                      <span className="text-xs text-muted-foreground">
                        ★ {book.rating.toFixed(1)}
                      </span>
                    </div>
                    <p className="text-xs text-muted-foreground">{book.author}</p>
                    <p className="mt-2 text-sm">{book.description}</p>
                    <p className="mt-2 text-xs italic text-muted-foreground">
                      Why: {why}
                    </p>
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

export default Index;
