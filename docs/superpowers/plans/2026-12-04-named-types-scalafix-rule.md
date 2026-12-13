# NamedTypes Scalafix Rule Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** A semantic Scalafix rewrite rule `NamedTypes` that adds `name =` to positional arguments whose expression name does not match the parameter (or named-tuple field) name, for Scala 2 and Scala 3.

**Architecture:** One Scala 2.13 rule module cross-built for 2.12 against `scalafix-core` 0.14.10 (scalameta 4.17.4). Two testkit suites: Scala 2.13 fixtures and Scala 3.7.4 fixtures using the Scala 3 testkit artifact. The rule resolves parameter names and named-tuple labels through SemanticDB, with configurable `ignoredPackages` and `ignoredArgumentNames`.

**Tech Stack:** Scala 2.13.18 / 2.12.21, Scala 3.7.4, sbt 1.10.7, sbt-scalafix 0.14.10, scalafix-testkit.

**Spec:** `docs/superpowers/specs/2026-12-04-named-types-design.md` (approved in conversation; summary below).

## Global Constraints

- Rule name is exactly `NamedTypes`; config section is `NamedTypes`.
- Default `ignoredPackages = ["scala"]`, default `ignoredArgumentNames = ["value"]`.
- Package matching is segment-prefix on the callee's defining package.
- Java methods, symbolic/infix calls, unresolved symbols, and arity mismatches are never rewritten.
- Tuple literals may not mix named and unnamed elements: label all elements when any needs it.
- Varargs: only the first argument slot maps to the repeated parameter.
- The rewrite must be idempotent.

## Review Focus

- A positional argument whose expression is a literal/apply with no name must still be rewritten.
- A named-tuple value passed whole is rewritten with the *parameter* name, not exempted.
- Stdlib calls (`Some(1)`, `List(1, 2)`, `println(x)`) stay untouched by default.
- An alias (`type Person = (name: String, age: Int)`) must resolve to its labels.
- Re-running the rule over rewritten output produces no diff.

---

### Task 1: Build and testkit harness

**Files:**
- Create: `build.sbt`, `project/build.properties`, `project/plugins.sbt`
- Create: `rules/src/main/scala/namedtypes/NamedTypes.scala` (stub returning `Patch.empty`)
- Create: `rules/src/main/resources/META-INF/services/scalafix.v1.Rule`
- Create: `tests2/input/src/main/scala/...`, `tests2/output/src/main/scala/...`, `tests2/tests/src/test/scala/...`

- [x] **Step 1: Write the build and an empty-rule test fixture that expects a rewrite.** Run `sbt tests2/test`; expect a diff.
- [x] **Step 2: Confirm the testkit harness compiles input sources with SemanticDB and loads `NamedTypes`.** Expected failure is a content diff, not a missing-rule error.

### Task 2: Core argument naming (Scala 2)

**Files:**
- Modify: `rules/src/main/scala/namedtypes/NamedTypes.scala`
- Test: `tests2/input/src/main/scala/namedtypes/NamedTypesInput.scala` + matching output

- [x] **Step 1: Add failing fixtures** for identifier match, literal mismatch, constructors, `apply`, `copy`, field selection, curried calls, varargs, and already-named arguments.
- [x] **Step 2: Implement** `Term.Apply` chain flattening, `Term.New`/`Term.Init`, parameter-list mapping, variable/field name extraction, and `Patch.addLeft`.
- [x] **Step 3: Run `sbt tests2/test`; expect PASS.**

### Task 3: Configuration

**Files:**
- Modify: `rules/src/main/scala/namedtypes/NamedTypes.scala`
- Test: `tests2/input/src/main/scala/namedtypes/config/*.scala`

- [x] **Step 1: Add failing fixtures** for `ignoredPackages` override, default stdlib exclusion, and `ignoredArgumentNames` override.
- [x] **Step 2: Implement** `withConfiguration`, callee package extraction, segment-prefix matching, and ignored slot names.
- [x] **Step 3: Run `sbt tests2/test`; expect PASS.**

### Task 4: Named tuples (Scala 3.7)

**Files:**
- Create: `tests3/input/src/main/scala/...`, `tests3/output/src/main/scala/...`, `tests3/tests/src/test/scala/...`
- Modify: `rules/src/main/scala/namedtypes/NamedTypes.scala`

- [x] **Step 1: Add a Scala 3.7 testkit project and failing fixtures** for alias and direct named-tuple types, whole-value arguments, tuple literals in calls, typed vals/defs/ascriptions, and nested tuples.
- [x] **Step 2: Implement** `SemanticType` named-tuple extraction (`NamedTuple[...]`, alias `TypeSignature` bounds) and tuple element labelling.
- [x] **Step 3: Run `sbt tests3/test`; expect PASS.**

### Task 5: Documentation

**Files:**
- Create: `README.md`

- [x] **Step 1: Document installation, `.scalafix.conf`, behavior, and skipped cases.**
- [x] **Step 2: Run `sbt test` (all suites) and confirm PASS.**
