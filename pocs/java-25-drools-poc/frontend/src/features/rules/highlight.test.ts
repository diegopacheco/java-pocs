import { describe, expect, test } from "bun:test";
import { tokenizeLine, type Token } from "./highlight";

function kindOf(tokens: readonly Token[], text: string): string | undefined {
  return tokens.find((t) => t.text === text)?.kind;
}

describe("DRL highlighter", () => {
  test("tokens put back together give the exact line, so no code is lost or changed", () => {
    const line = '    $p : Patient( oxygenSaturation < 90, complaint == Complaint.CHEST_PAIN ) // check';
    expect(tokenizeLine(line).map((t) => t.text).join("")).toBe(line);
  });

  test("rule keywords, bound variables, fact types and numbers get their own colours", () => {
    const tokens = tokenizeLine("    $p : Patient( oxygenSaturation < 90 )");
    expect(kindOf(tokens, "$p")).toBe("variable");
    expect(kindOf(tokens, "Patient")).toBe("type");
    expect(kindOf(tokens, "oxygenSaturation")).toBe("plain");
    expect(kindOf(tokens, "90")).toBe("number");
    expect(kindOf(tokenizeLine("rule \"Shock\""), "rule")).toBe("keyword");
  });

  test("a keyword inside a string stays a string", () => {
    const tokens = tokenizeLine('    assessment.escalate(Priority.RED, "end of rule when then");');
    expect(kindOf(tokens, '"end of rule when then"')).toBe("string");
    expect(tokens.filter((t) => t.kind === "keyword")).toHaveLength(0);
  });

  test("annotations and comments are recognised", () => {
    expect(tokenizeLine('    @description("x")')[1]?.kind).toBe("annotation");
    expect(tokenizeLine("// note")[0]?.kind).toBe("comment");
  });

  test("an empty line gives no tokens", () => {
    expect(tokenizeLine("")).toHaveLength(0);
  });
});
