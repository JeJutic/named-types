package namedtypes.tagged

import org.scalatest.funsuite.AnyFunSuite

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

  test("map conversions reject untagged arguments") {
    import TaggedTypesModel._

    assertTypeError("""enrol(convertStrict(1L))""")
    assertTypeError("""enrol(converter.convertStrict(1L))""")
    assertTypeError("""enrol(convertStrict(another))""")
    assertTypeError("""enrol(combine(1L, studentId))""")
    assertTypeError("""enrol(combine(another, 1L))""")
    assertTypeError("""enrol(convertWithImplicit(1L))""")
    assertTypeError("""enrol(convertWithImplicit(studentId)(1L))""")
    assertTypeError("""enrol(convertWithImplicit(studentId)(another))""")
    assertTypeError("""enrol(studentId.map(identity))""")
  }

  test("tagged output with @@ conversions type-checks") {
    import pl.iterators.kebs.tagged.{AndTaggingExtensions => _, _}
    import TaggedTypesModel._

    assertCompiles("""
      import cats.syntax.coflatMap._
      import cats.syntax.functor._

      type StudentIdF[A] = A @@ "studentId"
      val taggedStudentId: StudentIdF[Long] = studentId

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
      tupleParam((1.@@["p"], 2.@@["p"]))
      defaulted(1.@@["a"])
      somebody combine (2.@@["other"])
      enrol(taggedStudentId.coflatMap[String](convertStrict(_)))
      enrol(taggedStudentId.coflatMap[String](converter.convertStrict(_)))
      enrol(taggedStudentId.coflatMap[String](namedtypes.tagged.TaggedTypesModel.convertStrict(_)))
      enrol(taggedStudentId.coflatMap[String](combine(another, _)))
      enrol(taggedStudentId.coflatMap[String](convertWithImplicit(_)))
      enrol(taggedStudentId.coflatMap[String](convertWithImplicit(_)(offset)))
      enrol(taggedStudentId.map[String](convert(_)))
      enrol(taggedStudentId.map[String](converter.convert(_)))
      enrol(taggedStudentId.map[String](namedtypes.tagged.TaggedTypesModel.convert(_)))
      new java.util.ArrayList[Int](4)
      "abc".substring(1)
      println("hello")
    """)
  }
}
