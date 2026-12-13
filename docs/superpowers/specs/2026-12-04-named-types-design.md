# NamedTypes Scalafix Rule Design

## Intent

Enforce readable, order-safe call sites without forbidding the ergonomic case:
a positional argument is acceptable only when the expression already carries
the name of the slot it lands in. Everything else is rewritten to a named
argument.

```scala
enrol(studentId, course)   // kept: names match
enrol(1L, course)          // becomes enrol(studentId = 1L, course = course)
new Student(2L, course)    // becomes new Student(studentId = 2L, course = course)

type Person = (name: String, age: Int)
val p: Person = ("Ada", 36)      // becomes (name = "Ada", age = 36)
register(("Bob", 1))             // becomes register(person = (name = "Bob", age = 1))
```

## Goals

- One rule, `NamedTypes`, compiled for Scala 2.12/2.13 and able to analyze
  Scala 2 and Scala 3 sources (including Scala 3.7 named tuples).
- A semantic rewrite: produce compilable, idempotent Scala.
- Cover methods, constructors (`new`, universal apply, companion `apply`,
  `copy`, extension methods), and named-tuple literals.
- Configurable exclusions: callee packages and slot names.

## Non-goals

- Rewriting Java calls, symbolic/infix calls, function values, or vararg
  slots.
- A separate lint-only mode or diagnostics.
- Enforcing named arguments for unnamed parameter types (not expressible).

## Constraints

- Rule code runs on Scala 2; `scalafix-core` has no Scala 3 artifact.
- SemanticDB is required for parameter names and named-tuple labels.
- Scala 2 (and Scala 3.7) reject positional arguments after named ones, so
  once an argument in a clause is named, all following positional arguments
  must be named too.
- Named-tuple literals cannot mix named and unnamed elements, so labelling one
  element labels all of them.
- A repeated (vararg) parameter cannot be named per element; those clauses are
  skipped.

## Decisions

- **Expression-name matching.** A positional argument is allowed when it is a
  bare identifier, a field selection whose terminal name matches, or an
  already-labelled tuple element. Type-based matching of named-tuple labels
  was rejected as a separate mechanism.
- **Whole named-tuple values** follow the parameter-name rule, like any other
  argument; their internal labels do not exempt them.
- **Configuration defaults:** `ignoredPackages = ["scala"]`,
  `ignoredArgumentNames = ["value"]`. Packages are matched against the
  callee's defining package with segment-prefix semantics.
- **Conservative skips:** unresolved symbols, Java, symbolic/infix, arity
  mismatches, and varargs are left untouched rather than risking a bad
  rewrite.

## Implementation notes

- Parameter lists come from `SymbolInformation.signature`.
- Named arguments map to parameters by name; positional arguments fill the
  remaining parameters in order.
- Named-tuple labels are read from `NamedTuple[(labels), (values)]`,
  resolving aliases through `TypeSignature` bounds.
- Rewrites are `Patch.addLeft` edits, deduplicated by source offset.

## Pattern rules

`NamedPatternMatching` (linter) and `NamedUnderscore` (rewrite) share a pattern
walker and the semantic helpers above. They have independent configuration
sections; there is no shared `NamedPatterns` section and no package exclusion.
Only `NamedPatternMatching` has settings.

Only **positional** slots of case-class and named-tuple patterns are checked.
Named patterns (`field = pat`) are explicit renames and are skipped, while
nested patterns inside their value are still traversed.

- `NamedPatternMatching.mode`: `prefix` (default), `exact`, or `suffix`.
  Prefix requires a camel boundary (`id`, `idValue`, `id2`, `id_value`), so
  `identifier` does not match `id`. Suffix accepts both `...studentId` and
  `...StudentId`.
- `NamedPatternMatching.ignored`: field names that are never reported
  (default `["value"]`).
- Infix extractors (`h :: t`) have no positional field names and are not
  reported; their operands are still traversed for nested patterns.
- `@` bindings name the whole value, not a field, and are ignored.
- Custom `unapply` extractors are skipped; only case-class companions with a
  case-class `apply` and named tuples provide field names.
- `NamedUnderscore` only annotates wildcards that are not already preceded by
  a comment, so the rewrite is idempotent.
