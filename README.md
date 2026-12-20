# NamedTypes

You do not actually need tagged-types / newtypes if you use named arguments properly. Scalafix rule here to prove.

## Motivation

When using newtypes, do you find it repetitive that you have to name case class fields the same as their types?

```scala
@newtype case class StudentId(value: Long)
@newtype case class StudentName(value: String)
@newtype case class Course(value: Long)

case class Student(
    studentId: StudentId,
    studentName: StudentName,
    course: Course
)
```

Sure, it can save us from argument mismatch:

```scala
def enrol(studentId: StudentId, course: Course): Unit

val bob: Student = ???
enrol(bob.studentId, bob.course)
// enrol(bob.course, bob.studentId) // looks ok in PR, but does not compile
```

But we could obtain the same level of safety using Scala 2's standard mechanism for named arguments.

```scala
case class Student(
    studentId: Long,
    studentName: String,
    course: Long
)

def enrol(studentId: Long, course: Long): Unit

val bob: Student = ???
enrol(bob.studentId, bob.course)
// enrol(bob.course, bob.studentId) would be transformed by NamedTypes rule into
enrol(studentId = bob.course, course = bob.studentId) // compiles, but easy to detect in PR
```

When coding with named arguments, you decouple the _data_ type from its domain meaning.
Field `studentId` can be persisted as `Long` and as `BigInt` and it will still compose with a method expecting `studentId`.

`NamedPatternMatching` rule also reports if a field name in pattern-matching does not correspond to the actual name, and `NamedUnderscore` rule adds a comment
for `/*skipped*/ _` fields.

## Soundness

Variable and field names can be represented as tags (`@@ "variableName"`) on types, and a named argument `argument =` would be a tag annotation (`@@ "argument"`).
Note that you can `map` a tagged type while preserving its tag, and you can do the same with `NamedTypes` when the transformation is single-argument.
Inspect the correspondence in [TaggedTypesModel](tests/src/test/scala-2.13/namedtypes/tagged/TaggedTypesModel.scala) and [TaggedTypesCompileSuite](tests/src/test/scala-2.13/namedtypes/tagged/TaggedTypesCompileSuite.scala).

## Configuration

```hocon
// .scalafix.conf
rules = [NamedTypes, NamedPatternMatching, NamedUnderscore]

NamedTypes {
  # deny | simple-name-only | allow
  map = simple-name-only

  ignored.packages = ["scala"]
  ignored.argumentNames = ["value"]
}

NamedPatternMatching {
  # prefix | suffix | exact
  mode = prefix
  ignored = ["value"]
}
```

## AI usage report

Code written with [opencode](https://github.com/anomalyco/opencode)
