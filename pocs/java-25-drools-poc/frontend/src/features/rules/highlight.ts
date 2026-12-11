export type TokenKind = "keyword" | "annotation" | "string" | "number" | "comment" | "variable" | "type" | "operator" | "plain";

export type Token = { readonly kind: TokenKind; readonly text: string };

const KEYWORDS: ReadonlySet<string> = new Set([
  "rule", "when", "then", "end", "package", "import", "global", "function", "query", "declare",
  "not", "exists", "and", "or", "in", "from", "eval", "forall", "accumulate", "collect",
  "salience", "modify", "insert", "update", "retract", "delete", "true", "false", "null", "new",
]);

const PATTERN = /(\/\/.*$)|("(?:[^"\\]|\\.)*")|(@[A-Za-z]\w*)|(\$[A-Za-z_]\w*)|(\d+(?:\.\d+)?)|([A-Za-z_]\w*)|(==|!=|>=|<=|\|\||&&|[<>:+=])|(\s+|.)/gy;

function identifierKind(word: string): TokenKind {
  if (KEYWORDS.has(word)) return "keyword";
  const first = word.charAt(0);
  return first === first.toUpperCase() ? "type" : "plain";
}

export function tokenizeLine(line: string): readonly Token[] {
  const tokens: Token[] = [];
  PATTERN.lastIndex = 0;
  for (let m = PATTERN.exec(line); m !== null && m[0] !== ""; m = PATTERN.exec(line)) {
    const [text, comment, str, annotation, variable, num, word, operator] = m;
    const kind: TokenKind = comment
      ? "comment"
      : str
        ? "string"
        : annotation
          ? "annotation"
          : variable
            ? "variable"
            : num
              ? "number"
              : word
                ? identifierKind(word)
                : operator
                  ? "operator"
                  : "plain";
    tokens.push({ kind, text });
  }
  return tokens;
}
