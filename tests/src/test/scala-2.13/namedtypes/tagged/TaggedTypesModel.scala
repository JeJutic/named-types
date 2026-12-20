package namedtypes.tagged

import pl.iterators.kebs.tagged._

object TaggedTypesModel {
  def enrol(
      studentId: Long @@ "studentId",
      course: String @@ "course"
  ): Unit = ()

  def enrol(studentId: String @@ "studentId"): Unit = ()

  def convertStrict(
      studentId: Long @@ "studentId"
  ): String = studentId.toString

  def convert(studentId: Long): String = studentId.toString

  def convertWithImplicit(
      studentId: Long @@ "studentId"
  )(implicit offset: Long @@ "offset"): String = studentId.toString

  def combine(
      another: Long @@ "another",
      studentId: Long @@ "studentId"
  ): String = studentId.toString

  object converter {
    def convertStrict(
        studentId: Long @@ "studentId"
    ): String = studentId.toString

    def convert(studentId: Long): String = studentId.toString
  }

  def withValue(value: Int): Unit = ()

  def field(age: Int @@ "age"): Unit = ()

  def outer(count: Int @@ "count"): Unit = ()

  def inner(count: Int @@ "count"): Int = count

  def sum(xs: Int*): Int = xs.sum

  def curried(
      studentId: Long @@ "studentId"
  )(course: String @@ "course"): Unit = ()

  def tupleParam(
      p: (Int @@ "p", Int @@ "p"),
      n: Int @@ "n" = 0.@@["n"]
  ): Int = p._1

  def defaulted(
      a: Int @@ "a",
      b: Int @@ "b" = 0.@@["b"]
  ): Int = a

  final case class Student(
      studentId: Long @@ "studentId",
      course: String @@ "course"
  )

  final case class Person(age: Int @@ "age") {
    def combine(other: Int @@ "other"): Int =
      age + other
  }

  val studentId: Long @@ "studentId" = 1L.@@["studentId"]
  val another: Long @@ "another" = 2L.@@["another"]
  implicit val offset: Long @@ "offset" = 0L.@@["offset"]
  val course: String @@ "course" = "CS101".@@["course"]
  val xs: Int @@ "xs" = 1.@@["xs"]
  val somebody: Person @@ "somebody" =
    Person(age = 30.@@["age"]).@@["somebody"]
  val person: Student @@ "person" =
    Student(studentId = 1L.@@["studentId"], course = "x".@@["course"]).@@["person"]
  val some: Option[Int] @@ "some" = Some(1).@@["some"]
  val list: List[Int] @@ "list" = List(1, 2, 3).@@["list"]
  val plus: Int @@ "plus" = (1 + 2).@@["plus"]
  val plusDot: Int @@ "plusDot" = 1.+(2).@@["plusDot"]
}
