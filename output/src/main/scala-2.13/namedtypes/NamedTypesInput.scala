package namedtypes

import org.scalatest.funsuite.AnyFunSuite

class NamedTypesInput extends AnyFunSuite {
  import NamedTypesModel._

  test("enrol(studentId, course)") {
    enrol(studentId, course)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(studentId, course)
    }""")
  }

  test("enrol(1L, course)") {
    enrol(studentId = 1L, course = course)
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(1L, course)
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(tag["studentId"](1L), tag["course"](course))
    }""")
  }

  test("enrol(course = course, studentId = 9L)") {
    enrol(course = course, studentId = 9L)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(tag["studentId"](9L), tag["course"](course))
    }""")
  }

  test("enrol(2L, course)") {
    enrol(studentId = 2L, course = course)
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(2L, course)
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(tag["studentId"](2L), tag["course"](course))
    }""")
  }

  test("new Student(studentId, course)") {
    new Student(studentId, course)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      new Student(studentId, course)
    }""")
  }

  test("new Student(3L, course)") {
    new Student(studentId = 3L, course = course)
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      new Student(3L, course)
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      new Student(tag["studentId"](3L), tag["course"](course))
    }""")
  }

  test("Student.apply(studentId, course)") {
    Student.apply(studentId, course)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      Student.apply(studentId, course)
    }""")
  }

  test("Student.apply(4L, course)") {
    Student.apply(studentId = 4L, course = course)
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      Student.apply(4L, course)
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      Student.apply(tag["studentId"](4L), tag["course"](course))
    }""")
  }

  test("Student(studentId, course)") {
    Student(studentId, course)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      Student(studentId, course)
    }""")
  }

  test("Student(5L, course)") {
    Student(studentId = 5L, course = course)
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      Student(5L, course)
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      Student(tag["studentId"](5L), tag["course"](course))
    }""")
  }

  test("person.copy(6L, \"y\")") {
    person.copy(studentId = 6L, course = "y")
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      person.copy(6L, "y")
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      person.copy(tag["studentId"](6L), tag["course"]("y"))
    }""")
  }

  test("person.copy(course = \"z\")") {
    person.copy(course = "z")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      person.copy(person.studentId, tag["course"]("z"))
    }""")
  }

  test("field(somebody.age)") {
    field(somebody.age)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      field(somebody.age)
    }""")
  }

  test("field(42)") {
    field(age = 42)
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      field(42)
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      field(tag["age"](42))
    }""")
  }

  test("withValue(7)") {
    withValue(7)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      withValue(7)
    }""")
  }

  test("applyTo(x => x + 1)") {
    applyTo(x => x + 1)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      applyTo(x => x + 1)
    }""")
  }

  test("applyTo { x => x + 1 }") {
    applyTo { x => x + 1 }
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      applyTo { x => x + 1 }
    }""")
  }

  test("combine((x: Int) => x + 1, 2)") {
    combine(f = (x: Int) => x + 1, n = 2)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      combine(tag["f"]((x: Int) => x + 1), tag["n"](2))
    }""")
  }

  test("sum(1, 2, 3)") {
    sum(1, 2, 3)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      sum(1, 2, 3)
    }""")
  }

  test("sum(xs)") {
    sum(xs)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      sum(xs)
    }""")
  }

  test("curried(studentId)(course)") {
    curried(studentId)(course)
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      curried(studentId)(course)
    }""")
  }

  test("curried(8L)(course)") {
    curried(studentId = 8L)(course)
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      curried(8L)(course)
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      curried(tag["studentId"](8L))(course)
    }""")
  }

  test("outer(inner(1))") {
    outer(count = inner(count = 1))
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      outer(inner(1))
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      outer(tag["count"](inner(tag["count"](1))))
    }""")
  }

  test("tupleParam((1, 2))") {
    tupleParam(p = (1, 2))
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      tupleParam((1, 2))
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      tupleParam(tag["p"]((1, 2)))
    }""")
  }

  test("defaulted(1)") {
    defaulted(a = 1)
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      defaulted(1)
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      defaulted(tag["a"](1))
    }""")
  }

  test("somebody combine 2") {
    somebody combine 2
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      somebody combine 2
    }""")
  }

  test("enrol(convert(studentId))") {
    enrol(convert(studentId))
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(convert(studentId))
    }""")
    assertCompiles("""{
      import shapeless.tag.@@
      import TaggedTypesModel._
      import cats.syntax.functor._
      type StudentIdF[A] = A @@ "studentId"
      val taggedStudentId: StudentIdF[Long] = studentId
      enrol(taggedStudentId.map[String](convert(_)))
    }""")
    assertCompiles("""{
      import shapeless.tag.@@
      import TaggedTypesModel._
      import cats.syntax.coflatMap._
      type StudentIdF[A] = A @@ "studentId"
      val taggedStudentId: StudentIdF[Long] = studentId
      enrol(taggedStudentId.coflatMap[String](convertStrict(_)))
    }""")
  }

  test("enrol(converter.convert(studentId))") {
    enrol(converter.convert(studentId))
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(converter.convert(studentId))
    }""")
    assertCompiles("""{
      import shapeless.tag.@@
      import TaggedTypesModel._
      import cats.syntax.functor._
      type StudentIdF[A] = A @@ "studentId"
      val taggedStudentId: StudentIdF[Long] = studentId
      enrol(taggedStudentId.map[String](converter.convert(_)))
    }""")
    assertCompiles("""{
      import shapeless.tag.@@
      import TaggedTypesModel._
      import cats.syntax.coflatMap._
      type StudentIdF[A] = A @@ "studentId"
      val taggedStudentId: StudentIdF[Long] = studentId
      enrol(taggedStudentId.coflatMap[String](converter.convertStrict(_)))
    }""")
  }

  test("enrol(namedtypes.NamedTypesModel.convert(studentId))") {
    enrol(namedtypes.NamedTypesModel.convert(studentId))
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(namedtypes.TaggedTypesModel.convert(studentId))
    }""")
    assertCompiles("""{
      import shapeless.tag.@@
      import TaggedTypesModel._
      import cats.syntax.functor._
      type StudentIdF[A] = A @@ "studentId"
      val taggedStudentId: StudentIdF[Long] = studentId
      enrol(taggedStudentId.map[String](namedtypes.TaggedTypesModel.convert(_)))
    }""")
    assertCompiles("""{
      import shapeless.tag.@@
      import TaggedTypesModel._
      import cats.syntax.coflatMap._
      type StudentIdF[A] = A @@ "studentId"
      val taggedStudentId: StudentIdF[Long] = studentId
      enrol(taggedStudentId.coflatMap[String](namedtypes.TaggedTypesModel.convertStrict(_)))
    }""")
  }

  test("enrol(combine(another, studentId))") {
    enrol(studentId = combine(another, studentId))
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(combine(another, studentId))
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(tag["studentId"](combine(another, studentId)))
    }""")
  }

  test("enrol(convertWithImplicit(studentId))") {
    enrol(convertWithImplicit(studentId))
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(convertWithImplicit(studentId))
    }""")
    assertCompiles("""{
      import shapeless.tag.@@
      import TaggedTypesModel._
      import cats.syntax.coflatMap._
      type StudentIdF[A] = A @@ "studentId"
      val taggedStudentId: StudentIdF[Long] = studentId
      enrol(taggedStudentId.coflatMap[String](convertWithImplicit(_)))
    }""")
  }

  test("enrol(convertWithImplicit(studentId)(offset))") {
    enrol(studentId = convertWithImplicit(studentId)(offset))
    assertTypeError("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(convertWithImplicit(studentId)(offset))
    }""")
    assertCompiles("""{
      import shapeless.tag
      import TaggedTypesModel._
      enrol(tag["studentId"](convertWithImplicit(studentId)(offset)))
    }""")
  }

  test("val plus = 1 + 2") {
    val plus = 1 + 2
  }

  test("val plusDot = 1.+(2)") {
    val plusDot = 1.+(2)
  }

  test("new java.util.ArrayList[Int](4)") {
    new java.util.ArrayList[Int](4)
  }

  test("\"abc\".substring(1)") {
    "abc".substring(1)
  }

  test("val some = Some(1)") {
    val some = Some(1)
  }

  test("val list = List(1, 2, 3)") {
    val list = List(1, 2, 3)
  }

  test("println(\"hello\")") {
    println("hello")
  }

}
