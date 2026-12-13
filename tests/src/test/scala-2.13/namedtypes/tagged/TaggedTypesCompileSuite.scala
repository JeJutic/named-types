package namedtypes.tagged

import org.scalatest.funsuite.AnyFunSuite

class TaggedTypesCompileSuite extends AnyFunSuite {
  test("tagged input without conversions does not type-check") {
    assertTypeError("""
      import pl.iterators.kebs.tagged._
      import TaggedTypesModel._

      enrol(studentId, course)
      enrol(1L, course)
      new Student(studentId, course)
      new Student(3L, course)
      Student.apply(studentId, course)
      Student.apply(4L, course)
      Student(studentId, course)
      Student(5L, course)
      person.copy(6L, "y")
      person.copy(person.studentId, course)
      field(somebody.age)
      field(42)
      withValue(7)
      sum(1, 2, 3)
      sum(xs)
      curried(studentId)(course)
      curried(8L)(course)
      outer(inner(1))
      tupleParam((1, 2))
      defaulted(1)
      somebody combine 2
      new java.util.ArrayList[Int](4)
      "abc".substring(1)
    """)
  }

  test("tagged output with @@ conversions type-checks") {
    assertCompiles("""
      import pl.iterators.kebs.tagged._
      import TaggedTypesModel._

      enrol(studentId, course)
      enrol(1L.@@["studentId"], course)
      new Student(studentId, course)
      new Student(3L.@@["studentId"], course)
      Student.apply(studentId, course)
      Student.apply(4L.@@["studentId"], course)
      Student(studentId, course)
      Student(5L.@@["studentId"], course)
      person.copy(6L.@@["studentId"], "y".@@["course"])
      person.copy(person.studentId, course)
      field(somebody.age)
      field(42.@@["age"])
      withValue(7)
      sum(1, 2, 3)
      sum(xs)
      curried(studentId)(course)
      curried(8L.@@["studentId"])(course)
      outer(inner(1.@@["count"]))
      tupleParam((1.@@["count"], 2.@@["count"]))
      defaulted(1.@@["count"])
      somebody combine (2.@@["count"])
      new java.util.ArrayList[Int](4)
      "abc".substring(1)
    """)
  }
}
