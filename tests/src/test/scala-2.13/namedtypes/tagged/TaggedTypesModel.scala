package namedtypes.tagged

import pl.iterators.kebs.tagged._

object TaggedTypesModel {
  def enrol(
      studentId: Long @@ "studentId",
      course: String @@ "course"
  ): Unit = ()

  def withValue(value: Int): Unit = ()

  def field(age: Int @@ "age"): Unit = ()

  def outer(count: Int @@ "count"): Unit = ()

  def inner(count: Int @@ "count"): Int @@ "count" = count

  def sum(xs: Int*): Int = xs.sum

  def curried(
      studentId: Long @@ "studentId"
  )(course: String @@ "course"): Unit = ()

  def tupleParam(
      p: (Int @@ "count", Int @@ "count"),
      n: Int @@ "count" = 0.@@["count"]
  ): Int = p._1

  def defaulted(
      a: Int @@ "count",
      b: Int @@ "count" = 0.@@["count"]
  ): Int @@ "count" = a

  final case class Student(
      studentId: Long @@ "studentId",
      course: String @@ "course"
  )

  final case class Person(age: Int @@ "age") {
    def combine(other: Int @@ "count"): Int @@ "age" = age
  }

  val studentId: Long @@ "studentId" = 1L.@@["studentId"]
  val course: String @@ "course" = "CS101".@@["course"]
  val xs: Int @@ "xs" = 1.@@["xs"]
  val somebody: Person @@ "somebody" =
    Person(30.@@["age"]).@@["somebody"]
  val person: Student @@ "person" =
    Student(studentId, course).@@["person"]
  val some: Option[Int] @@ "some" = Some(1).@@["some"]
  val list: List[Int] @@ "list" = List(1, 2, 3).@@["list"]
  val plus: Int @@ "plus" = (1 + 2).@@["plus"]
  val plusDot: Int @@ "plusDot" = 1.+(2).@@["plusDot"]
}
