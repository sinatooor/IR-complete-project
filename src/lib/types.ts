export type Book = {
  id: string;
  book_name?: string;
  author_name?: string;
  genre?: string;
  publish_date?: string;
  number_of_pages?: number;
  number_of_books_by_author?: number;
  number_of_followers?: number;
  overall_rating?: number;
  total_num_rating?: number;
  total_num_reviews?: number;
  description?: string;
  [key: string]: unknown;
};

export type DeleteDocumentResponse = {
  id?: string;
  result?: string;
  found?: boolean;
  [key: string]: unknown;
};

export type SearchMode = "match" | "term" | "wildcard";
export type SearchTarget = "book-name" | "author-name" | "any-text-fields";

export type AnyTextSearchRequest = {
  book_name?: string;
  author_name?: string;
  publish_date?: string;
  genre?: string;
  description?: string;
  reviews?: string;
  number_of_books_by_author?: number;
  number_of_followers?: number;
  number_of_pages?: number;
  overall_rating?: number;
  total_num_rating?: number;
  total_num_reviews?: number;
};

export function getReviews(book: Book): string[] {
  const out: string[] = [];
  for (let i = 1; i <= 10; i++) {
    const v = book[`Review ${i}`];
    if (typeof v === "string" && v.trim()) out.push(v);
  }
  return out;
}
