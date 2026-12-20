package namedtypes

import org.scalatest.Assertions._

object NamedTypesInput {
  import NamedTypesModel._

  def main(args: Array[String]): Unit = {
    enrol(studentId, course)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(studentId, course)
    }""")

    enrol(studentId = 1L, course = course)
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(1L, course)
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(1L.@@["studentId"], course.@@["course"])
    }""")

    enrol(course = course, studentId = 9L)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(9L.@@["studentId"], course.@@["course"])
    }""")

    enrol(studentId = 2L, course = course)
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(2L, course)
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(2L.@@["studentId"], course.@@["course"])
    }""")

    new Student(studentId, course)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      new Student(studentId, course)
    }""")

    new Student(studentId = 3L, course = course)
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      new Student(3L, course)
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      new Student(3L.@@["studentId"], course.@@["course"])
    }""")

    Student.apply(studentId, course)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      Student.apply(studentId, course)
    }""")

    Student.apply(studentId = 4L, course = course)
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      Student.apply(4L, course)
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      Student.apply(4L.@@["studentId"], course.@@["course"])
    }""")

    Student(studentId, course)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      Student(studentId, course)
    }""")

    Student(studentId = 5L, course = course)
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      Student(5L, course)
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      Student(5L.@@["studentId"], course.@@["course"])
    }""")

    person.copy(studentId = 6L, course = "y")
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      person.copy(6L, "y")
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      person.copy(6L.@@["studentId"], "y".@@["course"])
    }""")

    person.copy(course = "z")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      person.copy(person.studentId, "z".@@["course"])
    }""")

    field(somebody.age)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      field(somebody.age)
    }""")

    field(age = 42)
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      field(42)
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      field(42.@@["age"])
    }""")

    withValue(7)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      withValue(7)
    }""")

    applyTo(x => x + 1)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      applyTo(x => x + 1)
    }""")

    applyTo { x => x + 1 }
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      applyTo { x => x + 1 }
    }""")

    combine(f = (x: Int) => x + 1, n = 2)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      combine(((x: Int) => x + 1).@@["f"], 2.@@["n"])
    }""")

    sum(1, 2, 3)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      sum(1, 2, 3)
    }""")

    sum(xs)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      sum(xs)
    }""")

    curried(studentId)(course)
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      curried(studentId)(course)
    }""")

    curried(studentId = 8L)(course)
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      curried(8L)(course)
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      curried(8L.@@["studentId"])(course)
    }""")

    outer(count = inner(count = 1))
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      outer(inner(1))
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      outer(inner(1.@@["count"]).@@["count"])
    }""")

    tupleParam(p = (1, 2))
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      tupleParam((1, 2))
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      tupleParam((1, 2).@@["p"])
    }""")

    defaulted(a = 1)
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      defaulted(1)
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      defaulted(1.@@["a"])
    }""")

    somebody combine 2
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      somebody combine 2
    }""")

    enrol(convert(studentId))
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(convert(studentId))
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, TaggingExtensions}
      import TaggedTypesModel._
      import cats.syntax.functor._
      type StudentIdF[A] = A @@ "studentId"
      val taggedStudentId: StudentIdF[Long] = studentId
      enrol(taggedStudentId.map[String](convert(_)))
    }""")

    enrol(studentId = converter.convert(studentId))
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(converter.convert(studentId))
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(converter.convert(studentId).@@["studentId"])
    }""")

    enrol(studentId = namedtypes.NamedTypesModel.convert(studentId))
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(namedtypes.TaggedTypesModel.convert(studentId))
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(namedtypes.TaggedTypesModel.convert(studentId).@@["studentId"])
    }""")

    enrol(studentId = combine(another, studentId))
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(combine(another, studentId))
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(combine(another, studentId).@@["studentId"])
    }""")

    enrol(convertWithImplicit(studentId))
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(convertWithImplicit(studentId))
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, TaggingExtensions}
      import TaggedTypesModel._
      import cats.syntax.coflatMap._
      type StudentIdF[A] = A @@ "studentId"
      val taggedStudentId: StudentIdF[Long] = studentId
      enrol(taggedStudentId.coflatMap[String](convertWithImplicit(_)))
    }""")

    enrol(studentId = convertWithImplicit(studentId)(offset))
    assertTypeError("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(convertWithImplicit(studentId)(offset))
    }""")
    assertCompiles("""{
      import pl.iterators.kebs.tagged.{@@, AndTaggingExtensions, TaggingExtensions}
      import TaggedTypesModel._
      enrol(convertWithImplicit(studentId)(offset).@@["studentId"])
    }""")

    val plus = 1 + 2

    val plusDot = 1.+(2)

    new java.util.ArrayList[Int](4)

    "abc".substring(1)

    val some = Some(1)

    val list = List(1, 2, 3)

    println("hello")
  }
}
