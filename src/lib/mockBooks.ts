export type Review = {
  rating: number;
  body: string;
};

export type Book = {
  id: string;
  title: string;
  author: string;
  genres: string[];
  description: string;
  rating: number;
  reviews: Review[];
};

export type Sentiment = "liked" | "disliked";

export type ReadEntry = {
  bookId: string;
  sentiment: Sentiment | null;
};

export const ALL_BOOKS: Book[] = [
  {
    id: "1",
    title: "The Name of the Wind",
    author: "Patrick Rothfuss",
    genres: ["fantasy", "adventure", "dragons and trolls"],
    description:
      "A gifted young man grows up to become the most notorious wizard his world has ever seen.",
    rating: 4.6,
    reviews: [
      { rating: 5, body: "Lyrical prose and a hero you root for from page one." },
      { rating: 5, body: "The magic system feels genuinely new and earned." },
      { rating: 4, body: "A slow burn, but the payoff in the second half is huge." },
    ],
  },
  {
    id: "2",
    title: "Pride and Prejudice",
    author: "Jane Austen",
    genres: ["romance", "classic"],
    description:
      "Elizabeth Bennet navigates manners, morality, and marriage in 19th-century England.",
    rating: 4.5,
    reviews: [
      { rating: 5, body: "Witty, sharp, and surprisingly modern in its humor." },
      { rating: 5, body: "Darcy's letter still gives me chills every reread." },
      { rating: 4, body: "A romance that earns every beat through character growth." },
    ],
  },
  {
    id: "3",
    title: "The Hobbit",
    author: "J.R.R. Tolkien",
    genres: ["fantasy", "adventure", "dragons and trolls"],
    description:
      "Bilbo Baggins is swept into a quest to reclaim a treasure guarded by a dragon.",
    rating: 4.7,
    reviews: [
      { rating: 5, body: "The riddles in the dark scene is pure storytelling magic." },
      { rating: 5, body: "Cozy adventure that opens into something much grander." },
      { rating: 4, body: "Smaug remains the gold standard for fantasy dragons." },
    ],
  },
  {
    id: "4",
    title: "Project Hail Mary",
    author: "Andy Weir",
    genres: ["sci-fi", "adventure"],
    description:
      "A lone astronaut wakes up on a mission to save humanity, with no memory of how he got there.",
    rating: 4.8,
    reviews: [
      { rating: 5, body: "Problem-solving porn with a beating emotional core." },
      { rating: 5, body: "Rocky is one of the best sci-fi characters in years." },
      { rating: 5, body: "Couldn't put it down. Read it in two sittings." },
    ],
  },
  {
    id: "5",
    title: "Outlander",
    author: "Diana Gabaldon",
    genres: ["romance", "historical", "adventure"],
    description:
      "A WWII nurse is mysteriously transported to 18th-century Scotland.",
    rating: 4.4,
    reviews: [
      { rating: 5, body: "Sweeping romance grounded in vivid historical detail." },
      { rating: 4, body: "Claire is a refreshingly capable heroine." },
      { rating: 4, body: "Long, but the immersion is worth every page." },
    ],
  },
  {
    id: "6",
    title: "The Way of Kings",
    author: "Brandon Sanderson",
    genres: ["fantasy", "adventure"],
    description:
      "An epic tale of war, magic, and ancient powers awakening on the shattered plains of Roshar.",
    rating: 4.7,
    reviews: [
      { rating: 5, body: "Worldbuilding on a scale that genuinely feels alien." },
      { rating: 5, body: "Kaladin's arc is one of the best in modern fantasy." },
      { rating: 4, body: "Dense start, but the climax is unforgettable." },
    ],
  },
  {
    id: "7",
    title: "Me Before You",
    author: "Jojo Moyes",
    genres: ["romance", "contemporary"],
    description:
      "An unlikely bond forms between a small-town woman and the man she's been hired to care for.",
    rating: 4.3,
    reviews: [
      { rating: 5, body: "Heartbreaking in the best, most honest way." },
      { rating: 4, body: "Lou's voice is funny, warm, and completely her own." },
      { rating: 4, body: "Cried on a plane. Worth it." },
    ],
  },
  {
    id: "8",
    title: "Eragon",
    author: "Christopher Paolini",
    genres: ["fantasy", "dragons and trolls", "adventure"],
    description:
      "A farm boy discovers a dragon egg and is drawn into an ancient battle for his world.",
    rating: 4.1,
    reviews: [
      { rating: 4, body: "Classic chosen-one fantasy done with real heart." },
      { rating: 4, body: "Saphira is one of the most loveable dragons in the genre." },
      { rating: 3, body: "Familiar beats, but executed with confidence." },
    ],
  },
  {
    id: "9",
    title: "The Seven Husbands of Evelyn Hugo",
    author: "Taylor Jenkins Reid",
    genres: ["romance", "historical", "contemporary"],
    description:
      "An aging Hollywood icon finally tells the truth about her glamorous and scandalous life.",
    rating: 4.6,
    reviews: [
      { rating: 5, body: "Evelyn is unforgettable — sharp, flawed, and magnetic." },
      { rating: 5, body: "A love story that completely blindsided me." },
      { rating: 4, body: "Gorgeous prose and a structure that pays off perfectly." },
    ],
  },
  {
    id: "10",
    title: "Dune",
    author: "Frank Herbert",
    genres: ["sci-fi", "adventure", "classic"],
    description:
      "On the desert planet Arrakis, a young heir becomes the prophet of a galactic upheaval.",
    rating: 4.5,
    reviews: [
      { rating: 5, body: "Politics, ecology, religion — all woven into a thrilling story." },
      { rating: 4, body: "Dense but rewarding. The world stays with you." },
      { rating: 5, body: "The blueprint for nearly every space epic that followed." },
    ],
  },
  {
    id: "11",
    title: "The Silent Patient",
    author: "Alex Michaelides",
    genres: ["mystery", "thriller", "contemporary"],
    description:
      "A woman shoots her husband and never speaks again. A therapist becomes obsessed with knowing why.",
    rating: 4.2,
    reviews: [
      { rating: 5, body: "The twist genuinely floored me." },
      { rating: 4, body: "Tight, atmospheric, hard to put down." },
      { rating: 4, body: "A clever puzzle box of a thriller." },
    ],
  },
  {
    id: "12",
    title: "Where the Crawdads Sing",
    author: "Delia Owens",
    genres: ["mystery", "contemporary", "romance"],
    description:
      "A girl raised alone in the marshes of North Carolina becomes the prime suspect in a murder.",
    rating: 4.5,
    reviews: [
      { rating: 5, body: "The marsh itself feels like a character." },
      { rating: 4, body: "Lyrical, lonely, and quietly devastating." },
      { rating: 5, body: "A mystery wrapped inside a love letter to nature." },
    ],
  },
  {
    id: "13",
    title: "The Martian",
    author: "Andy Weir",
    genres: ["sci-fi", "adventure"],
    description:
      "Stranded on Mars, an astronaut uses science and stubbornness to stay alive.",
    rating: 4.6,
    reviews: [
      { rating: 5, body: "Funny, tense, and ridiculously smart." },
      { rating: 5, body: "Survival fiction at its absolute peak." },
      { rating: 4, body: "Mark Watney is the friend you didn't know you needed." },
    ],
  },
  {
    id: "14",
    title: "Mistborn: The Final Empire",
    author: "Brandon Sanderson",
    genres: ["fantasy", "adventure"],
    description:
      "In a world of ash and tyranny, a street thief discovers she has a rare and powerful magic.",
    rating: 4.7,
    reviews: [
      { rating: 5, body: "The heist plot is so satisfying it should be illegal." },
      { rating: 5, body: "Allomancy might be the coolest magic system ever written." },
      { rating: 4, body: "Vin's growth from urchin to legend is incredible." },
    ],
  },
  {
    id: "15",
    title: "The Night Circus",
    author: "Erin Morgenstern",
    genres: ["fantasy", "romance", "historical"],
    description:
      "Two young magicians are bound to a mysterious competition staged inside a black-and-white circus.",
    rating: 4.4,
    reviews: [
      { rating: 5, body: "Reads like a dream you don't want to wake from." },
      { rating: 4, body: "The atmosphere alone is worth the price of admission." },
      { rating: 4, body: "Quietly romantic and visually unforgettable." },
    ],
  },
  {
    id: "16",
    title: "Gone Girl",
    author: "Gillian Flynn",
    genres: ["mystery", "thriller", "contemporary"],
    description:
      "On their fifth anniversary, Nick's wife disappears — and the truth is far worse than anyone imagines.",
    rating: 4.3,
    reviews: [
      { rating: 5, body: "Vicious, brilliant, and impossible to predict." },
      { rating: 4, body: "Two of the most unreliable narrators ever written." },
      { rating: 5, body: "The mid-book reveal is a knockout." },
    ],
  },
  {
    id: "17",
    title: "Educated",
    author: "Tara Westover",
    genres: ["memoir", "contemporary"],
    description:
      "A woman raised off-grid in rural Idaho fights her way into Cambridge and reclaims her own mind.",
    rating: 4.7,
    reviews: [
      { rating: 5, body: "Stunning, painful, and ultimately hopeful." },
      { rating: 5, body: "Reads like fiction, hits like truth." },
      { rating: 4, body: "An education in what education can mean." },
    ],
  },
  {
    id: "18",
    title: "A Court of Thorns and Roses",
    author: "Sarah J. Maas",
    genres: ["fantasy", "romance", "adventure"],
    description:
      "A mortal huntress is dragged into the dangerous, beautiful world of the fae.",
    rating: 4.4,
    reviews: [
      { rating: 5, body: "Addictive romance with real fantasy stakes." },
      { rating: 4, body: "The second half completely changes the game." },
      { rating: 4, body: "Feyre is fierce and the world is gorgeous." },
    ],
  },
  {
    id: "19",
    title: "The Pillars of the Earth",
    author: "Ken Follett",
    genres: ["historical", "adventure"],
    description:
      "The building of a great cathedral becomes the backdrop for a sweeping medieval saga.",
    rating: 4.5,
    reviews: [
      { rating: 5, body: "Epic in every sense — characters, scope, and ambition." },
      { rating: 4, body: "Surprisingly hard to put down for a 1000-page book." },
      { rating: 5, body: "Makes medieval architecture genuinely thrilling." },
    ],
  },
  {
    id: "20",
    title: "Recursion",
    author: "Blake Crouch",
    genres: ["sci-fi", "thriller"],
    description:
      "A neuroscientist's memory technology unravels reality itself.",
    rating: 4.4,
    reviews: [
      { rating: 5, body: "A high-concept thriller that actually delivers." },
      { rating: 4, body: "Twists that escalate beautifully." },
      { rating: 5, body: "Made me question every memory I have." },
    ],
  },
];

const TOP_REVIEW = (b: Book) =>
  [...b.reviews].sort((a, c) => c.rating - a.rating)[0]?.body ?? "";

export type Recommendation = {
  book: Book;
  why: string;
};

export function recommend(
  query: string,
  readEntries: ReadEntry[]
): Recommendation[] {
  const q = query.trim().toLowerCase();
  const tokens = q.split(/\s+/).filter(Boolean);
  const readIds = new Set(readEntries.map((e) => e.bookId));

  // Genres the user liked, weighted by sentiment
  const genreWeights = new Map<string, number>();
  for (const entry of readEntries) {
    const book = ALL_BOOKS.find((b) => b.id === entry.bookId);
    if (!book) continue;
    const w = entry.sentiment === "liked" ? 1 : entry.sentiment === "disliked" ? -1 : 0;
    if (w === 0) continue;
    for (const g of book.genres) {
      genreWeights.set(g, (genreWeights.get(g) ?? 0) + w);
    }
  }

  const scored = ALL_BOOKS.filter((b) => !readIds.has(b.id)).map((b) => {
    const haystack = [
      b.title,
      b.author,
      ...b.genres,
      b.description,
      ...b.reviews.map((r) => r.body),
    ]
      .join(" ")
      .toLowerCase();

    const queryScore = tokens.reduce(
      (s, t) => s + (haystack.includes(t) ? 1 : 0),
      0
    );

    let genreScore = 0;
    const overlaps: string[] = [];
    for (const g of b.genres) {
      const w = genreWeights.get(g) ?? 0;
      if (w > 0) overlaps.push(g);
      genreScore += w;
    }

    const total = queryScore * 2 + genreScore * 0.5 + b.rating * 0.1;

    const topOverlap = overlaps[0];
    const why = topOverlap
      ? `Matches your taste in ${topOverlap}. "${TOP_REVIEW(b)}"`
      : `"${TOP_REVIEW(b)}"`;

    return { book: b, score: total, queryScore, why };
  });

  return scored
    .filter((r) => (q ? r.queryScore > 0 : true))
    .sort((a, b) => b.score - a.score || b.book.rating - a.book.rating)
    .slice(0, 5)
    .map(({ book, why }) => ({ book, why }));
}
