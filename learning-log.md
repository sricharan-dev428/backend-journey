Day 14: 10/22–11/07/2026
Phase 0 (Maven) — migrated java-practice to Maven layout (src/main/java, target/,
target/ in .gitignore); classpath = where java searches, -cp target/classes to run;
convention over configuration; ~/.m2 shared cache; coordinates; transitive deps
(1 declared → 9 jars); test scope = which classpath, not whether downloaded — proved
by importing JUnit into main code → compile error. Patched JDK (eMudhra CVE).
Weak: predicted jars in project folder and didn't flag mismatch vs output; reported
JDK updated when output still said 21.0.11; commit msg said JUnit 5, pom says 6.1.3.
Same root: intent over what's written. Session dragged 16 days — no closure between sittings.
Next: first JUnit test — new Config(url, -1) throws IllegalArgumentException.

Day 13: 10/13-14/2026
Phase 1 (Core Java) — finished readConfig end to end; exceptions closed.
Retrieval: the two checked/unchecked axes came back cold after being deferred
twice. Config is now an immutable value object — final fields, no setters,
validation in the constructor (null/blank, URI.create + isAbsolute, port range),
throwing IllegalArgumentException because passing -1 IS a caller bug. Learned
constructor throws = no object created, so no half-built Config exists; that is
what "protecting the invariant" means, not "make fields private". readConfig
re-checks the port range anyway — the constructor says "out of range" but never
says WHICH key, and the operator needs that. Convert/validate at the boundary.
Worked out independently that three sequential new Config() calls would stop at
the first throw and silently skip the rest — rebuilt as a loop with try/catch
per case, which is what JUnit does. 4 test maps, 4/4 predictions exact.
Added toString() with @Override; recorded the decision that credentials never
go in toString() because that output reaches logs.
Weak: swapped same-typed constructor args twice (url passed as key) — compiles
clean, message lies. Also changed an error MESSAGE to claim a guarantee the
CHECK didn't enforce. Same root cause as always: intent over what's written.
Next: Maven.

Day 12: 10/05/2026
Phase 1 (Core Java) — bad day, ~25 min, one task. Returned after 15 days.
Designed Config + ConfigReader separation: Config holds values (String url,
int port, both final), ConfigReader holds the parse/validate logic. Decided
the String->int conversion happens ONCE inside readConfig so every downstream
caller receives a validated port and can't fail again. Signature settled:
Config readConfig(Map<String,String>) throws InvalidConfigValueException,
MissingConfigKeyException. Noticed the old Day 9 readConfig(String) overload
is dead code doing an unrelated job under the same name — deleting it, Git has
it at 888310f.
Weak: still outstanding from Sept 20 — the two axes for checked vs unchecked,
untested. Also: stated int, wrote String, in the same message.
Next: constructor + getters on Config so the final fields can be set.

Day 11: 09/17/2026
Phase 1 (Core Java) — custom exceptions. Returned after a 10-day break (family
incident); both retrieval items came back cold and correct — return-parking and
hashCode-picks-bucket/equals-picks-entry. Learned: catch dispatches on TYPE
only, so a shared exception type forces callers to string-match the message.
Checked-vs-unchecked needs a second axis beyond "is it external" — how far the
throw site is from any caller that can act (why Spring unchecks SQLException).
Chose checked here: startup read, main is the direct handler. Exceptions are
objects — carry structured fields (getKey()), not prose. Chaining: catching one
and throwing another DESTROYS the original unless passed as cause; a String
can't hold the stack trace inside URI.create(). Wrote both exception classes,
compiled, predicted all four outputs exactly.
Weak: spoken explanation collapses into buzzwords under "interview" framing
even when the written version is concrete — fixed with 4 anchors, 5 reps aloud.
Also: parse vs "pass", threw vs "through".
Next: readConfig() throwing both types, caught separately — show what the
caller actually does differently in each branch.

Day 10: 09/06/2026
Phase 1 (Core Java) — finally. Guarantees cleanup on EVERY exit path: normal
completion, caught exception, uncaught exception unwinding through, return,
break, continue. "Code after the try/catch" fails two ways: (1) a return/break
inside the try skips it entirely, (2) an exception the catch doesn't match
unwinds straight past it.
Two distinct mechanisms, got these confused: exception unwinding = run finally,
THEN discard frame, continue unwinding. Normal return = evaluate return value,
PARK it, run finally, then exit.
Proved the park with weirder()/weirdest(): return in a finally discards the
parked value silently; return in a finally during unwinding DESTROYS the
exception — no trace, no exit code, failure erased. Rule: finally is cleanup
only, never return/break/continue/throw.
try-with-resources (Java 7+) = the modern form; compiles to try/finally, can't
be forgotten, and preserves the original exception if close() also throws.
Works with any AutoCloseable — files, streams, JDBC Connections in Phase 3.
Weak: explained a normal return via the unwinding mechanism (no exception was
involved); said "it returned already" when the whole point is it hadn't yet.
Next: custom exceptions — extending RuntimeException vs Exception.

Day 09: 09/03/2026
Phase 1 (Core Java) — checked vs unchecked exceptions. Unchecked
(RuntimeException) = a BUG in calling code, preventable by writing it correctly
(IndexOutOfBounds, NPE) — should crash loudly, the stack trace IS the value.
Checked (IOException, SQLException) = external conditions no correct code
prevents — compiler forces catch-or-declare. Know the criticism: empty catch
blocks satisfy the compiler and destroy the failure; throws leaks upward through
every caller; no language after Java copied them; Spring wraps SQLException as
unchecked.
Judgement rule: catch ONLY when there's something real to do (default, retry,
fallback). No meaningful fallback -> propagate. DB URL missing = propagate;
optional theme setting = default. "throws" on a method that catches internally
is a lying signature.
Wrote ConfigReader.java both ways: pure propagation (stderr trace, exit 1) and
genuine recovery (no throws, stderr message, usable default, exit 0).
Stack trace method: read line 1 (type + message), skip java.base/ frames, find
first frame that's MY code, then read call path bottom-up. Caused by: = LATER.
Mistakes, all one theme — trusting intent over what's actually there: wrote
catch-print-return-null right after arguing against it; read output as expected
rather than actual; ran a stale .class (java before javac).
Next: finally — why it exists vs just putting code after the try/catch.

Day 8: 08/31/2026
Phase 1 (Core Java) — exception mechanism, hands-on with Boom.java.
Learned: stack unwinding — a throw pops frames one at a time searching for a
handler; an unwound frame NEVER resumes (level2/level1 "end" lines never ran),
which is exactly why intermediate methods need no error-handling code. Catching
stops the unwinding at the first matching handler; frames below it are
untouched and main exits with status 0. Catch matching is an instanceof check
against the Throwable hierarchy (Error is a SIBLING of Exception, so
catch(Exception) won't swallow OutOfMemoryError). Catch blocks match top-down,
first match wins — narrowest first, broadest last.
Compile-time vs runtime, twice: statement after an unconditional throw =
unreachable statement error; broad catch before narrow = "already been caught"
error; but a catch that simply never matches at runtime compiles fine.
Thread (NOW depth only): one thread = one call stack; an exception unwinds one
stack — a dying request thread doesn't kill a server.
Predicted before running every time, unprompted — 9 predictions, 7 exact; both
misses were compiler behaviour, not exception behaviour.
Next: checked vs unchecked — why two kinds, and why IndexOutOfBoundsException
is unchecked.

Day 7: 08/29/2026
Phase 1/2 (collections) — ArrayList internals. Derived resizing from scratch:
grow-by-1 = ~499,500 copies for 1,000 adds vs doubling = 1,023. Learned
amortized O(1) (worst case per call still O(n); geometric growth means expensive
calls get rarer at the same rate they get costlier; tradeoff = wasted memory).
Shift vs swap; add(0,x)/remove(0) are O(n). Wrote ListDemo.java: growable int[],
doubling, bounds-checked get() against size (not length), private fields.
Predicted size/capacity/resizes BEFORE running — matched exactly. Test made
able to fail (TEST FAILED branch). Explained amortized O(1) cold, unprompted,
interview-standard.
Retrieval: 6/6 cold — HashMap, equals/hashCode, HashSet, SQL anti-join.
"equals compares hash codes" did NOT resurface — retest ~Sept 5.
Weak: reading own code for intent not what's written (knew get() should throw,
wrote raw array access); predicted capacity but didn't verify it.
Skipped remove() deliberately — mechanism already understood, no new concept.
Next: exceptions — start from the problem they solve, not syntax.

Day 6: 08/28/2026
Phase 1 — Set/HashSet. Wrote SetDemo.java: dedup via HashSet, add() return
value as duplicate check, contains(), unspecified iteration order, Point in a
Set. Deliberately commented out hashCode() and watched size go 1 -> 2:
contract violation observed, not just read.
Learned: HashSet IS a HashMap using only keys with a dummy value; put()
replaces the VALUE, keeps the original KEY (so the second equal object is
discarded); Set vs Map decided by whether you need associated data.
Phase 3 — anti-join written cold and correct on 3rd attempt.
Weak: saying Set stores "keys" (it stores elements); building a test that
couldn't fail (added one Point instead of two).
Next: recap, then choose — more collections (List/ArrayList internals) or
back to SQL.

Day 5: 08/27/2026
Phase 1 — equals() and hashCode(). Wrote PointDemo.java: watched two
value-identical objects fail as HashMap keys (different identity hashes,
size grew to 2), then overrode both methods on Point and saw put/get behave
correctly (size stayed 1). Hash written by hand as x*31+y.
Learned: Object.equals() IS ==; identity vs equality; both methods must be
driven by the SAME fields; mutating a key in-place makes the entry
unreachable while size() still counts it.
Weak: "equals compares hash codes" resurfaced (it compares KEYS);
reading own code for intent instead of what's written (SQL alias bug).
Next: recap + start Set / HashSet, or SQL joins practice.

Day 4: 08/26/2026
Phase 1 — HashMap in code. Wrote UserRegistry.java: put/get/containsKey/
getOrDefault, duplicate-key overwrite, keySet/values/entrySet iteration.
Compiled with javac, ran with java — saw .class bytecode produced.
Phase 0 — added .gitignore for *.class; learned .gitignore only affects
UNTRACKED files (git rm --cached for already-tracked), and that committed
secrets must be rotated, not deleted.
Weak: skipping predictions before running; "equals compares hash codes"
(it compares the keys); saying iteration order is "random" (it's unspecified).
Next: equals() and hashCode() contract — write a class used as a HashMap key.



Day 3: 08/24/2026
Phase 1 (Core Java) — HashMap, concept only, no code yet.
Derived from scratch: hashing, modulo compression, buckets, collisions
(pigeonhole), separate chaining, hashCode() picks the bucket / equals() picks
the entry, degeneration to O(n), mutable-key trap.
Weak: saying "calculate a key" instead of "hash the key"; explaining the
mutable-key problem out loud (fix: narrate put -> mutate -> lookup).
Next: write HashMap code — put, get, containsKey, iterate.
Implemented HashMap code


Day 2: 08/22/2026
Phase 0 (Git). Completed full local->remote loop: init, add, commit, remote add,
push. Debugged a rejected push (unrelated histories) and fixed it with pull
--allow-unrelated-histories --no-rebase. SSH auth already working.
Weak: repository (local, .git) vs remote (GitHub) — commit != push. Rebase unclear.
Next: HashMap.


Day 1: 08/18/2026
Phase 3 (SQL) — joins. Learned: a join returns one row per matching PAIR, not
one per user; INNER drops unmatched rows, LEFT keeps them with NULLs; NULL means
"no value" (use IS NULL, not = NULL); LEFT JOIN + IS NULL = anti-join.
Weak: pausing to reason from the DB's perspective before answering.
Next: predict LEFT JOIN result by hand, then verify. HashMap after that.

