package namedtypes.tagged

import org.scalatest.funsuite.AnyFunSuite

/** The tagged declarations in [[TaggedTypesModel]] type-check, but positional
  * calls that pass untagged literals do not. Each failing call is asserted on
  * its own; the output test contains the same calls with the missing `@@`
  * conversions added.
  */
class TaggedTypesCompileSuite extends AnyFunSuite {
  test("enrol rejects an untagged student id") {
    import TaggedTypesModel._

    assertTypeError("""enrol(1L, course)""")
  }

  test("enrol rejects an untagged 9L student id") {
    import TaggedTypesModel._

    assertTypeError("""enrol(9L, course)""")
  }

  test("enrol rejects an untagged 2L student id") {
    import TaggedTypesModel._

    assertTypeError("""enrol(2L, course)""")
  }

  test("the Student constructor rejects an untagged student id") {
    import TaggedTypesModel._

    assertTypeError("""new Student(3L, course)""")
  }

  test("Student.apply rejects an untagged student id") {
    import TaggedTypesModel._

    assertTypeError("""Student.apply(4L, course)""")
  }

  test("the Student.apply shorthand rejects an untagged student id") {
    import TaggedTypesModel._

    assertTypeError("""Student(5L, course)""")
  }

  test("copy rejects untagged studentId and course") {
    import TaggedTypesModel._

    assertTypeError("""person.copy(6L, "y")""")
  }

  test("copy rejects an untagged course") {
    import TaggedTypesModel._

    assertTypeError("""person.copy(person.studentId, "z")""")
  }

  test("field rejects an untagged age") {
    import TaggedTypesModel._

    assertTypeError("""field(42)""")
  }

  test("curried rejects an untagged student id") {
    import TaggedTypesModel._

    assertTypeError("""curried(8L)(course)""")
  }

  test("a nested call rejects an untagged count") {
    import TaggedTypesModel._

    assertTypeError("""outer(inner(1))""")
  }

  test("tupleParam rejects untagged counts") {
    import TaggedTypesModel._

    assertTypeError("""tupleParam((1, 2))""")
  }

  test("defaulted rejects an untagged count") {
    import TaggedTypesModel._

    assertTypeError("""defaulted(1)""")
  }

  test("an infix call rejects an untagged count") {
    import TaggedTypesModel._

    assertTypeError("""somebody combine 2""")
  }

  test("tagged output with @@ conversions type-checks") {
    import pl.iterators.kebs.tagged._
    import TaggedTypesModel._

    assertCompiles("""
      enrol(studentId, course)
      enrol(1L.@@["studentId"], course)
      enrol(9L.@@["studentId"], course)
      enrol(2L.@@["studentId"], course)
      new Student(studentId, course)
      new Student(3L.@@["studentId"], course)
      Student.apply(studentId, course)
      Student.apply(4L.@@["studentId"], course)
      Student(studentId, course)
      Student(5L.@@["studentId"], course)
      person.copy(6L.@@["studentId"], "y".@@["course"])
      person.copy(person.studentId, course)
      person.copy(person.studentId, "z".@@["course"])
      field(somebody.age)
      field(42.@@["age"])
      withValue(7)
      sum(1, 2, 3)
      sum(xs)
      curried(studentId)(course)
      curried(8L.@@["studentId"])(course)
      outer(inner(1.@@["count"]))
      tupleParam((1.@@["p"], 2.@@["p"]))
      defaulted(1.@@["a"])
      somebody combine (2.@@["other"])
      new java.util.ArrayList[Int](4)
      "abc".substring(1)
      println("hello")
    """)
  }
}
