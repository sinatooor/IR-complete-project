import type {
  AnyTextSearchRequest,
  Book,
  DeleteDocumentResponse,
} from "./types";

const BASE = "/api";

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${BASE}${path}`, {
    headers: { "Content-Type": "application/json" },
    ...init,
  });
  if (!res.ok) {
    const text = await res.text().catch(() => "");
    throw new Error(`API ${res.status} ${res.statusText}: ${text}`);
  }
  return res.json() as Promise<T>;
}

const qs = (v: string) => encodeURIComponent(v);

export const api = {
  // GET /api/books/{id}
  getBook: (id: string) => request<Book>(`/books/${qs(id)}`),

  // DELETE /api/books/{id}
  deleteBook: (id: string) =>
    request<DeleteDocumentResponse>(`/books/${qs(id)}`, { method: "DELETE" }),

  // GET /api/books/search/match/book-name?name=
  searchMatchBookName: (name: string) =>
    request<Book[]>(`/books/search/match/book-name?name=${qs(name)}`),

  // GET /api/books/search/term/book-name?name=
  searchTermBookName: (name: string) =>
    request<Book[]>(`/books/search/term/book-name?name=${qs(name)}`),

  // GET /api/books/search/wildcard/book-name?query=
  searchWildcardBookName: (query: string) =>
    request<Book[]>(`/books/search/wildcard/book-name?query=${qs(query)}`),

  // GET /api/books/search/match/author-name?name=
  searchMatchAuthorName: (name: string) =>
    request<Book[]>(`/books/search/match/author-name?name=${qs(name)}`),

  // GET /api/books/search/term/author-name?name=
  searchTermAuthorName: (name: string) =>
    request<Book[]>(`/books/search/term/author-name?name=${qs(name)}`),

  // GET /api/books/search/wildcard/author-name?query=
  searchWildcardAuthorName: (query: string) =>
    request<Book[]>(`/books/search/wildcard/author-name?query=${qs(query)}`),

  // POST /api/books/search/match/any-text-fields
  searchMatchAnyText: (body: AnyTextSearchRequest) =>
    request<Book[]>(`/books/search/match/any-text-fields`, {
      method: "POST",
      body: JSON.stringify(body),
    }),

  // POST /api/books/search/term/any-text-fields
  searchTermAnyText: (body: AnyTextSearchRequest) =>
    request<Book[]>(`/books/search/term/any-text-fields`, {
      method: "POST",
      body: JSON.stringify(body),
    }),

  // POST /api/books/search/wildcard/any-text-fields
  searchWildcardAnyText: (body: AnyTextSearchRequest) =>
    request<Book[]>(`/books/search/wildcard/any-text-fields`, {
      method: "POST",
      body: JSON.stringify(body),
    }),
};
