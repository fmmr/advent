#!/bin/bash
#
# setup_day.sh - set up one Advent of Code day in one go:
#   1. download the puzzle input            (src/test/resources/<year>/input_<dd>.txt)
#   2. fetch the puzzle text and pick an example
#                                           (src/test/resources/<year>/input_<dd>_test.txt)
#   3. create Day<dd>.kt and Day<dd>Test.kt from the standard stubs
#   4. commit those files locally (only those - never `commit -a`)
#
# usage: setup_day.sh [-p part] [-e N] [-t "text"] [-n] [day]
#   day     day of month (default: today)
#   -p N    take the example from part N's text (default 1; part 2 is only visible once part 1 is solved)
#   -e N    use code block number N from the printed list instead of the automatic pick
#   -t TXT  use TXT as the example (for examples that are inline in the prose, not in a code block)
#   -n      do not commit
#
# The automatic pick: among the code blocks in the puzzle text, ignore the ones that look like
# answers/annotations (lines like "label: value", "^" markers, trailing "..."), then prefer the ones
# that only use characters the real puzzle input uses (digits and letters count as one kind each, so
# diagrams with |, +, arrows etc. lose to a real example), then take the largest (most characters),
# first one on ties. The candidates are always listed, so re-run with -e / -t if it picked the wrong
# one. Existing Day/Test files are never overwritten.
#
# needs auth.txt next to this script (AOC_SESSION_COOKIE=...). The cookie is never printed.

# no `set -e`: every step that can fail checks itself and stops with a message via die()
die() { echo "ERROR: $*" >&2; exit 1; }

PART=1
PICK=auto
TEXT=""
COMMIT=1
while getopts "p:e:t:nh" opt; do
    case $opt in
        p) PART=$OPTARG ;;
        e) PICK=$OPTARG ;;
        t) TEXT=$OPTARG ;;
        n) COMMIT=0 ;;
        *) sed -n '2,27p' "$0"; exit 1 ;;
    esac
done
shift $((OPTIND - 1))

MYDIR="$(dirname "$(realpath "$0")")"
AOC_DIR="${AOC_DIR:-$(realpath "$MYDIR/../../..")}"
YEAR="${YEAR:-$(date '+%Y')}"
if [ -n "${1:-}" ]; then
    DAY="$(printf '%02d' "$((10#$1))")"
else
    DAY="$(date '+%d')"
fi
DAY_NO_ZEROS=$((10#$DAY))

# shellcheck disable=SC1091
. "$MYDIR/auth.txt" || die "cannot read $MYDIR/auth.txt"
[ -n "${AOC_SESSION_COOKIE:-}" ] || die "AOC_SESSION_COOKIE not set by auth.txt"

REL_MAIN="src/main/kotlin/no/rodland/advent_${YEAR}/Day${DAY}.kt"
REL_TEST="src/test/kotlin/no/rodland/advent_${YEAR}/Day${DAY}Test.kt"
REL_INPUT="src/test/resources/${YEAR}/input_${DAY}.txt"
REL_EXAMPLE="src/test/resources/${YEAR}/input_${DAY}_test.txt"

cd "$AOC_DIR" || die "cannot cd to $AOC_DIR"
[ ! -e "$REL_MAIN" ] || die "$REL_MAIN already exists - not overwriting"
[ ! -e "$REL_TEST" ] || die "$REL_TEST already exists - not overwriting"

TMP="$(mktemp -d)" || die "mktemp failed"
trap 'rm -rf "$TMP"' EXIT
# the cookie goes in a header file so it does not show up in the process list
printf 'cookie: session=%s\n' "$AOC_SESSION_COOKIE" > "$TMP/hdr" || die "cannot write $TMP/hdr"
chmod 600 "$TMP/hdr" || die "chmod failed on $TMP/hdr"

fetch() { # url outfile - aborts unless HTTP 200
    local code
    code=$(curl -sS -A "aoc-helper" -H @"$TMP/hdr" -w '%{http_code}' -o "$2" "$1") || die "curl failed for $1"
    [ "$code" = "200" ] || die "HTTP $code for $1 (not unlocked yet, or the session cookie has expired?)"
}

mkdir -p "src/test/resources/${YEAR}" "$(dirname "$REL_MAIN")" "$(dirname "$REL_TEST")" || die "mkdir failed"

# ---- 1. input -------------------------------------------------------------------------------
if [ -s "$REL_INPUT" ]; then
    echo "input:   $REL_INPUT exists - not downloading again"
else
    fetch "https://adventofcode.com/${YEAR}/day/${DAY_NO_ZEROS}/input" "$TMP/input.txt"
    [ -s "$TMP/input.txt" ] || die "downloaded input is empty"
    mv "$TMP/input.txt" "$REL_INPUT" || die "cannot move the input to $REL_INPUT"
    echo "input:   downloaded $REL_INPUT ($(wc -l < "$REL_INPUT" | tr -d ' ') lines)"
fi

# ---- 2. example from the puzzle text --------------------------------------------------------
EXAMPLE_FOUND=0
if [ -n "$TEXT" ]; then
    printf '%s' "$TEXT" > "$TMP/example.txt"
    EXAMPLE_FOUND=1
    echo "example: using the text given with -t"
else
    fetch "https://adventofcode.com/${YEAR}/day/${DAY_NO_ZEROS}" "$TMP/page.html"
    PY=$(cat <<'PYEOF'
import re, html, sys
page, part, pick, out, input_path = sys.argv[1:6]
s = open(page, encoding="utf-8").read()
arts = re.findall(r'<article class="day-desc">(.*?)</article>', s, re.S)
idx = int(part) - 1
if idx >= len(arts):
    print(f"part {part} text is not available (only {len(arts)} part(s) visible)")
    sys.exit(3)
blocks = []
for m in re.finditer(r'<pre><code>(.*?)</code></pre>', arts[idx], re.S):
    blocks.append(html.unescape(re.sub(r'<[^>]+>', '', m.group(1))).rstrip("\n"))

def nonempty(t):
    return [l for l in t.split("\n") if l.strip()]

def annotated(t):  # walkthroughs with ^ markers, or truncated samples like "roygbv..."
    # (the "..." must follow a letter/digit, so grids ending in ground dots are not mistaken for it)
    return any(re.match(r'^\s*\^', l) for l in t.split("\n")) or bool(re.search(r'[A-Za-z0-9]\.\.\.$', t.rstrip()))

def labelled(t):   # answer listings: "0: (no buttons pushed)", "11: [9][oct]"
    ls = nonempty(t)
    return bool(ls) and sum(1 for l in ls if re.match(r'^\S+: ', l)) * 2 >= len(ls)

def alphabet(t):   # the kinds of characters used: digits -> "0", letters -> "a", everything else as it is
    return {"0" if c.isdigit() else "a" if c.isalpha() else c for c in t if c != "\n"}

# an example input can only use characters that the real puzzle input uses too - diagrams that illustrate
# the idea (|, +, arrows, ...) and answer listings typically do not. (needs the real input for reference)
input_alphabet = alphabet(open(input_path, encoding="utf-8", errors="replace").read())

def like_input(t):
    return alphabet(t) <= input_alphabet

strict = [i for i, t in enumerate(blocks) if nonempty(t) and not annotated(t) and not labelled(t)]
relaxed = [i for i, t in enumerate(blocks) if nonempty(t) and not annotated(t)]
base = strict or relaxed
candidates = [i for i in base if like_input(blocks[i])] or base   # fall back if none looks like the input

chosen = None
if pick != "auto":
    chosen = int(pick)
    if not 0 <= chosen < len(blocks):
        print(f"block {chosen} does not exist (0..{len(blocks) - 1})")
        sys.exit(4)
elif candidates:
    chosen = max(candidates, key=lambda i: (len(blocks[i]), -i))

print(f"code blocks in part {part} text: {len(blocks)}")
for i, t in enumerate(blocks):
    first = nonempty(t)[0][:45] if nonempty(t) else ""
    if i in candidates:
        note = ""
    elif i in base:
        note = "  (skipped: uses characters the puzzle input never uses)"
    else:
        note = "  (skipped: looks like output/annotation)"
    mark = "->" if i == chosen else "  "
    print(f" {mark} [{i}] lines={len(t.split(chr(10))):<3} chars={len(t):<4} {first!r}{note}")
if chosen is None:
    sys.exit(2)
open(out, "w", encoding="utf-8").write(blocks[chosen])
PYEOF
)
    python3 -I -c "$PY" "$TMP/page.html" "$PART" "$PICK" "$TMP/example.txt" "$REL_INPUT"
    rc=$?
    case $rc in
        0) EXAMPLE_FOUND=1 ;;
        2) echo "example: no usable code block found - leaving the example file empty (use -t / -e)" ;;
        *) echo "example: could not be extracted (exit $rc) - leaving the example file empty" ;;
    esac
fi
if [ "$EXAMPLE_FOUND" = 1 ]; then
    cp "$TMP/example.txt" "$REL_EXAMPLE" || die "cannot write $REL_EXAMPLE"   # no trailing newline, like the other test files
else
    : > "$REL_EXAMPLE" || die "cannot create $REL_EXAMPLE"
fi

# ---- 3. code files from the stubs -------------------------------------------------------------
DATE_STR="$(date '+%d/%m/%Y')"
fill() { sed -e "s/__DAY__/${DAY}/g" -e "s/__YEAR__/${YEAR}/g" -e "s|__DATE__|${DATE_STR}|g"; }

fill > "$REL_MAIN" <<'KTEOF'
package no.rodland.advent___YEAR__

import no.rodland.advent.Day

// template generated: __DATE__
// Fredrik Rødland __YEAR__

class Day__DAY__(val input: List<String>) : Day<Long, Long, List<String>> {

    private val parsed = input.parse()

    override fun partOne(): Long {
        return 0L
    }

    override fun partTwo(): Long {
        return 0L
    }

    override fun List<String>.parse(): List<String> {
        return this
    }

    override val day = "__DAY__".toInt()
}
KTEOF

fill > "$REL_TEST" <<'KTEOF'
package no.rodland.advent___YEAR__

import no.rodland.advent.*
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import readFile

//
//  run: download_aoc_input.sh to download input
//

@Suppress("ClassName")
@DisableSlow
internal class Day__DAY__Test {
    private val data__DAY__ = "__YEAR__/input___DAY__.txt".readFile()
    private val test__DAY__ = "__YEAR__/input___DAY___test.txt".readFile()

    private val resultTestOne = 0L
    private val resultTestTwo = 0L
    private val resultOne = 0L
    private val resultTwo = 0L

    val test = defaultTestSuiteParseOnInit(
        Day__DAY__(data__DAY__),
        Day__DAY__(test__DAY__),
        resultTestOne,
        resultOne,
        resultTestTwo,
        resultTwo,
        { Day__DAY__(data__DAY__) },
        { Day__DAY__(test__DAY__) },
    )

    @Nested
    inner class Init {
        @Test
        fun `__DAY__,-,example,1`() {
            report(AOCTest({ "123".toInt() }, Unit, 123, 5, "__DAY__".toInt(), Part.TWO, false, "example"))
        }

        @Test
        fun `__DAY__,-,example,2`() {
            report(test.initTest.copy())
        }

        @Test
        fun `__DAY__,-,test,init`() {
            report(test.initTest)
        }

        @Test
        fun `__DAY__,-,live,init`() {
            report(test.initLive)
        }
    }

    @Nested
    inner class `Part 1` {
        @Test
        fun `__DAY__,1,test`() {
            report(test.testPart1)
        }

        @Test
        fun `__DAY__,1,live,1`() {
            report(test.livePart1)
        }
    }

    @Nested
    inner class `Part 2` {
        @Test
        fun `__DAY__,2,test`() {
            report(test.testPart2)
        }

        @Test
        fun `__DAY__,2,live,1`() {
            report(test.livePart2)
        }
    }
}
KTEOF
[ -s "$REL_MAIN" ] || die "failed to write $REL_MAIN"
[ -s "$REL_TEST" ] || die "failed to write $REL_TEST"
echo "created: $REL_MAIN"
echo "created: $REL_TEST"

# ---- 4. commit (only our own paths) ------------------------------------------------------------
PATHS=("$REL_INPUT" "$REL_MAIN" "$REL_TEST")
if [ "$EXAMPLE_FOUND" = 1 ]; then
    PATHS+=("$REL_EXAMPLE")
fi
git add -- "${PATHS[@]}" "$REL_EXAMPLE" || die "git add failed"   # an empty example file is staged but, as before, not committed yet
if [ "$COMMIT" = 1 ]; then
    git commit -q -m "${YEAR} - Day ${DAY} - input/init" -- "${PATHS[@]}" || die "git commit failed (files are created and staged)"
    echo "commit:  $(git log -1 --format='%h %s')"
else
    echo "commit:  skipped (-n); files are staged"
fi

echo
echo "INPUT HEAD:"
head -3 "$REL_INPUT" | cut -c1-100
if [ "$EXAMPLE_FOUND" = 1 ]; then
    echo
    echo "EXAMPLE ($REL_EXAMPLE):"
    cat "$REL_EXAMPLE"
    echo
fi
